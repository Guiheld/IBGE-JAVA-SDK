package solutions.held.ibge.internal;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import solutions.held.ibge.IbgeClientConfig;
import solutions.held.ibge.exception.ErroIbge;
import solutions.held.ibge.exception.IbgeClientException;
import solutions.held.ibge.exception.IbgeException;
import solutions.held.ibge.exception.IbgeRateLimitException;
import solutions.held.ibge.exception.IbgeSerializationException;
import solutions.held.ibge.exception.IbgeServerException;

/**
 * Transporte HTTP da SDK: monta as requisições GET às APIs do IBGE, aplica limitação de vazão e novas
 * tentativas, traduz os códigos de status em exceções tipadas e desserializa as respostas.
 *
 * <p>
 *     Usa exclusivamente o {@link HttpClient} do JDK, sem dependências externas de rede. É de uso
 *     interno da SDK e seguro para uso concorrente. A função genérica
 *     {@link #executar(HttpRequest, HttpResponse.BodyHandler)} recebe um {@link HttpResponse.BodyHandler}
 *     e devolve a resposta já submetida à política de resiliência — o que permite, além do JSON, obter
 *     respostas binárias (malhas, arquivos) em ciclos futuros. Sobre essa função, os auxiliares
 *     {@link #obterObjeto(String, Class)}, {@link #obterLista(String, Class)} e
 *     {@link #obterUnico(String, Class)} validam o {@code Content-Type} e desserializam o JSON.
 * </p>
 *
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public final class HttpTransport {

    private static final System.Logger LOGGER = System.getLogger(HttpTransport.class.getName());

    private final IbgeClientConfig config;
    private final HttpClient httpClient;
    private final Throttler throttler;
    private final ObjectMapper objectMapper;
    private final Pausador pausador;

    /**
     * Cria o transporte a partir da configuração informada.
     *
     * <p>
     *     Usa o {@link HttpClient} fornecido em {@link IbgeClientConfig#httpClient()} quando presente;
     *     caso contrário, constrói um cliente padrão com o tempo limite de conexão da configuração e
     *     política de redirecionamento {@code NORMAL}.
     * </p>
     *
     * @param config configuração do cliente
     * @since 29/11/2026
     */
    public HttpTransport(IbgeClientConfig config) {
        this(config, Pausador.padrao());
    }

    HttpTransport(IbgeClientConfig config, Pausador pausador) {
        this.config = config;
        this.objectMapper = config.objectMapper();
        this.throttler = new Throttler(config.vazaoPorSegundo());
        this.pausador = pausador;
        this.httpClient = config.httpClient()
                .orElseGet(() -> HttpClient.newBuilder()
                        .connectTimeout(config.timeoutConexao())
                        .followRedirects(HttpClient.Redirect.NORMAL)
                        .build());
    }

    /**
     * Monta uma requisição GET com os cabeçalhos padrão da SDK ({@code Accept: application/json} e o
     * {@code User-Agent} configurado) e o tempo limite de resposta.
     *
     * @param url URL completa do recurso
     * @return a requisição montada
     * @since 29/11/2026
     */
    public HttpRequest montar(String url) {
        return HttpRequest.newBuilder(URI.create(url))
                .timeout(this.config.timeoutResposta())
                .header("Accept", "application/json")
                .header("User-Agent", this.config.userAgent())
                .GET()
                .build();
    }

    /**
     * Executa a requisição aplicando limitação de vazão, novas tentativas (apenas para respostas
     * recuperáveis) e tradução dos códigos de status em exceções tipadas.
     *
     * <p>
     *     Em caso de sucesso (2xx) ou {@code 204 No Content}, devolve a própria resposta com o corpo
     *     produzido pelo {@code handler}. As novas tentativas aplicam-se a {@code 429}, {@code 5xx} e
     *     falhas de {@link IOException}; como esta SDK só emite requisições GET (idempotentes), repetir
     *     é seguro.
     * </p>
     *
     * @param <T> tipo do corpo produzido pelo {@code handler}
     * @param requisicao requisição a executar
     * @param handler manipulador de corpo da resposta
     * @return a resposta HTTP já submetida à política de resiliência
     * @throws IbgeRateLimitException quando o limite de requisições é excedido (HTTP 429)
     * @throws IbgeServerException quando o servidor falha após esgotadas as tentativas (HTTP 5xx)
     * @throws IbgeClientException quando a requisição é rejeitada (demais HTTP 4xx)
     * @throws IbgeException quando a comunicação falha após esgotadas as tentativas
     * @since 29/11/2026
     */
    public <T> HttpResponse<T> executar(HttpRequest requisicao, HttpResponse.BodyHandler<T> handler) {
        int maxTentativas = this.config.maxTentativas();
        IbgeException ultimoErro = null;

        for (int tentativa = 1; tentativa <= maxTentativas; tentativa++) {
            this.throttler.adquirir();
            HttpResponse<T> resposta;

            try {
                resposta = this.httpClient.send(requisicao, handler);
            } catch (IOException e) {
                ultimoErro = new IbgeException("Falha de comunicação com a API do IBGE.", e);
                if (tentativa < maxTentativas) {
                    this.aguardarBackoff(tentativa, null);
                    continue;
                }
                throw ultimoErro;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IbgeException("Consulta à API do IBGE interrompida.", e);
            }

            int status = resposta.statusCode();
            if (status == 204 || (status >= 200 && status < 300)) {
                return resposta;
            }

            // A partir daqui é erro: só então decodifica o corpo (evita decodificar payloads de
            // sucesso, que podem ter vários MB, duas vezes — aqui e depois no Jackson).
            String corpo = textoDoCorpo(resposta.body());
            if (status == 429) {
                Duration tempoEspera = this.lerRetryAfter(resposta).orElse(null);
                if (tentativa < maxTentativas) {
                    this.aguardarBackoff(tentativa, tempoEspera);
                    continue;
                }
                throw new IbgeRateLimitException(
                        "Limite de requisições do IBGE excedido (HTTP 429).", status, corpo, tempoEspera);
            }
            if (status >= 500) {
                if (tentativa < maxTentativas) {
                    this.aguardarBackoff(tentativa, null);
                    continue;
                }
                throw new IbgeServerException(
                        "Erro no servidor do IBGE (HTTP " + status
                                + "). O IBGE também devolve 500 para consultas sem dados ou com parâmetros inválidos.",
                        status,
                        corpo,
                        this.interpretarErro(corpo));
            }
            throw new IbgeClientException(
                    "Requisição rejeitada pelo IBGE (HTTP " + status + ").",
                    status,
                    corpo,
                    this.interpretarErro(corpo));
        }
        throw ultimoErro != null
                ? ultimoErro
                : new IbgeException("Falha ao consultar o IBGE após " + maxTentativas + " tentativa(s).");
    }

    /**
     * Consulta um recurso que devolve um objeto JSON e o desserializa.
     *
     * @param <T> tipo esperado
     * @param url URL completa do recurso
     * @param tipo classe a desserializar
     * @return o objeto desserializado, ou vazio quando a resposta é vazia ({@code 204} ou corpo vazio)
     * @since 29/11/2026
     */
    public <T> Optional<T> obterObjeto(String url, Class<T> tipo) {
        HttpResponse<byte[]> resposta = this.executar(this.montar(url), HttpResponse.BodyHandlers.ofByteArray());
        byte[] corpo = resposta.body();
        if (resposta.statusCode() == 204 || corpo == null || corpo.length == 0) {
            return Optional.empty();
        }
        this.exigirJson(resposta, corpo);
        try {
            return Optional.ofNullable(this.objectMapper.readValue(corpo, tipo));
        } catch (IOException e) {
            throw new IbgeSerializationException("Falha ao desserializar a resposta do IBGE.", e);
        }
    }

    /**
     * Consulta um recurso que devolve um array JSON e o desserializa em uma lista imutável.
     *
     * @param <T> tipo dos itens esperados
     * @param url URL completa do recurso
     * @param tipoItem classe dos itens a desserializar
     * @return a lista imutável desserializada, ou lista vazia quando a resposta é vazia
     * @since 29/11/2026
     */
    public <T> List<T> obterLista(String url, Class<T> tipoItem) {
        HttpResponse<byte[]> resposta = this.executar(this.montar(url), HttpResponse.BodyHandlers.ofByteArray());
        byte[] corpo = resposta.body();
        if (resposta.statusCode() == 204 || corpo == null || corpo.length == 0) {
            return List.of();
        }
        this.exigirJson(resposta, corpo);
        try {
            List<T> itens = this.objectMapper.readValue(
                    corpo, this.objectMapper.getTypeFactory().constructCollectionType(List.class, tipoItem));
            return itens == null ? List.of() : List.copyOf(itens);
        } catch (IOException e) {
            throw new IbgeSerializationException("Falha ao desserializar a lista da resposta do IBGE.", e);
        }
    }

    /**
     * Consulta um recurso que devolve um array JSON de objetos planos (projeção {@code view=nivelado}) e
     * o desserializa em uma lista imutável de mapas.
     *
     * <p>
     *     A visão nivelada do IBGE não tem esquema fixo — cada recurso devolve seu próprio conjunto de
     *     chaves hifenizadas, com valores de tipos variados ({@link String}, {@link Integer},
     *     {@link Long}) e, por vezes, {@code null}. Por isso o retorno é uma lista de mapas
     *     {@code String -> Object}, e não de um tipo de domínio. A lista externa é imutável; os mapas
     *     preservam a ordem das chaves tal como vieram na resposta.
     * </p>
     *
     * @param url URL completa do recurso (já com {@code view=nivelado})
     * @return a lista imutável de mapas, ou lista vazia quando a resposta é vazia
     * @since 29/11/2026
     */
    public List<Map<String, Object>> obterListaDeMapas(String url) {
        HttpResponse<byte[]> resposta = this.executar(this.montar(url), HttpResponse.BodyHandlers.ofByteArray());
        byte[] corpo = resposta.body();
        if (resposta.statusCode() == 204 || corpo == null || corpo.length == 0) {
            return List.of();
        }
        this.exigirJson(resposta, corpo);
        try {
            JavaType tipoMapa = this.objectMapper
                    .getTypeFactory()
                    .constructMapType(LinkedHashMap.class, String.class, Object.class);
            JavaType tipoLista = this.objectMapper.getTypeFactory().constructCollectionType(List.class, tipoMapa);
            List<Map<String, Object>> itens = this.objectMapper.readValue(corpo, tipoLista);
            return itens == null ? List.of() : List.copyOf(itens);
        } catch (IOException e) {
            throw new IbgeSerializationException("Falha ao desserializar a lista nivelada da resposta do IBGE.", e);
        }
    }

    /**
     * Consulta um recurso único do IBGE que ora devolve um objeto, ora um array, no mesmo caminho.
     *
     * <p>
     *     Várias rotas de item do IBGE (por exemplo {@code /localidades/estados/{id}}) devolvem um
     *     <strong>objeto</strong> quando o identificador existe, mas um <strong>array vazio</strong>
     *     ({@code []}) com {@code HTTP 200} quando não existe — nunca {@code 404}. Esta função normaliza
     *     os dois casos: desserializa o objeto quando presente, trata o array vazio (ou {@code 204} /
     *     corpo vazio) como ausência e, se vier um array não vazio, usa o primeiro elemento.
     * </p>
     *
     * @param <T> tipo esperado
     * @param url URL completa do recurso
     * @param tipo classe a desserializar
     * @return o recurso desserializado, ou vazio quando não encontrado
     * @since 29/11/2026
     */
    public <T> Optional<T> obterUnico(String url, Class<T> tipo) {
        HttpResponse<byte[]> resposta = this.executar(this.montar(url), HttpResponse.BodyHandlers.ofByteArray());
        byte[] corpo = resposta.body();
        if (resposta.statusCode() == 204 || corpo == null || corpo.length == 0) {
            return Optional.empty();
        }
        this.exigirJson(resposta, corpo);
        try {
            JsonNode raiz = this.objectMapper.readTree(corpo);
            if (raiz.isArray()) {
                return raiz.isEmpty()
                        ? Optional.empty()
                        : Optional.ofNullable(this.objectMapper.treeToValue(raiz.get(0), tipo));
            }
            if (raiz.isObject()) {
                return Optional.ofNullable(this.objectMapper.treeToValue(raiz, tipo));
            }
            return Optional.empty();
        } catch (IOException e) {
            throw new IbgeSerializationException("Falha ao desserializar o recurso único do IBGE.", e);
        }
    }

    private void exigirJson(HttpResponse<byte[]> resposta, byte[] corpo) {
        String contentType =
                resposta.headers().firstValue("Content-Type").orElse("").toLowerCase(Locale.ROOT);
        if (contentType.contains("json")) {
            return;
        }
        int indice = 0;
        while (indice < corpo.length && Character.isWhitespace(corpo[indice])) {
            indice++;
        }
        if (indice < corpo.length && (corpo[indice] == '{' || corpo[indice] == '[')) {
            return;
        }
        throw new IbgeSerializationException("Resposta do IBGE não é JSON (Content-Type: '" + contentType
                + "'); possível página de bloqueio, erro de proxy ou indisponibilidade do serviço.");
    }

    private void aguardarBackoff(int tentativa, Duration tempoSugerido) {
        Duration espera;
        if (tempoSugerido != null) {
            espera = tempoSugerido;
        } else {
            long millis = Math.min(
                    (long) (this.config.backoffInicial().toMillis()
                            * Math.pow(this.config.multiplicadorBackoff(), tentativa - 1)),
                    this.config.backoffMaximo().toMillis());
            long jitter = ThreadLocalRandom.current().nextLong(0, Math.max(1L, millis / 4 + 1));
            espera = Duration.ofMillis(millis + jitter);
        }
        LOGGER.log(
                System.Logger.Level.DEBUG,
                "Aguardando {0} ms antes de nova tentativa ao IBGE (tentativa {1}).",
                espera.toMillis(),
                tentativa);
        try {
            this.pausador.dormir(espera);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IbgeException("Espera entre tentativas ao IBGE interrompida.", e);
        }
    }

    private Optional<Duration> lerRetryAfter(HttpResponse<?> resposta) {
        return resposta.headers().firstValue("Retry-After").flatMap(HttpTransport::interpretarRetryAfter);
    }

    private static Optional<Duration> interpretarRetryAfter(String valor) {
        try {
            return Optional.of(Duration.ofSeconds(Long.parseLong(valor.trim())));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    private ErroIbge interpretarErro(String corpo) {
        if (corpo == null || corpo.isBlank()) {
            return null;
        }
        String texto = corpo.strip();
        if (texto.startsWith("{")) {
            try {
                return this.objectMapper.readValue(texto, ErroIbge.class);
            } catch (IOException e) {
                LOGGER.log(
                        System.Logger.Level.DEBUG,
                        "Corpo de erro do IBGE não é JSON reconhecido; preservado como texto bruto.");
            }
        }
        return new ErroIbge(null, texto);
    }

    private static String textoDoCorpo(Object corpo) {
        if (corpo == null) {
            return null;
        }
        if (corpo instanceof String texto) {
            return texto;
        }
        if (corpo instanceof byte[] bytes) {
            return new String(bytes, StandardCharsets.UTF_8);
        }
        return String.valueOf(corpo);
    }
}
