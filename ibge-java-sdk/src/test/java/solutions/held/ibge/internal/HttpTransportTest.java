package solutions.held.ibge.internal;

import com.fasterxml.jackson.databind.JsonNode;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import solutions.held.ibge.IbgeClientConfig;
import solutions.held.ibge.exception.IbgeClientException;
import solutions.held.ibge.exception.IbgeException;
import solutions.held.ibge.exception.IbgeRateLimitException;
import solutions.held.ibge.exception.IbgeSerializationException;
import solutions.held.ibge.exception.IbgeServerException;

/**
 * Testes offline da resiliência do {@link HttpTransport}, com um servidor HTTP local determinístico
 * (sem rede externa). A espera do backoff é substituída por um {@link Pausador} que apenas registra as
 * durações, de modo que os testes rodam sem esperas reais.
 *
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
class HttpTransportTest {

    private HttpServer servidor;

    @AfterEach
    void encerrar() {
        if (this.servidor != null) {
            this.servidor.stop(0);
            this.servidor = null;
        }
    }

    @Test
    @DisplayName("Desserializa um array JSON em lista imutável")
    void desserializaLista() {
        String base = this.iniciar(responder(200, "application/json", "[{\"id\":1},{\"id\":2}]"));
        PausadorGravador pausa = new PausadorGravador();
        HttpTransport transporte = new HttpTransport(configPara(base), pausa);

        List<JsonNode> itens = transporte.obterLista(base + "/x", JsonNode.class);

        Assertions.assertEquals(2, itens.size());
        Assertions.assertEquals(1, itens.get(0).get("id").asInt());
        Assertions.assertThrows(UnsupportedOperationException.class, () -> itens.add(null));
        Assertions.assertTrue(pausa.esperas.isEmpty(), "não deveria haver backoff em sucesso");
    }

    @Test
    @DisplayName("Desserializa um objeto JSON")
    void desserializaObjeto() {
        String base = this.iniciar(responder(200, "application/json", "{\"id\":42,\"nome\":\"ok\"}"));
        HttpTransport transporte = new HttpTransport(configPara(base), new PausadorGravador());

        Optional<JsonNode> objeto = transporte.obterObjeto(base + "/x", JsonNode.class);

        Assertions.assertTrue(objeto.isPresent());
        Assertions.assertEquals(42, objeto.get().get("id").asInt());
    }

    @Test
    @DisplayName("204 vira Optional vazio e lista vazia, sem backoff")
    void semConteudo() {
        String base = this.iniciar(responder(204, null, null));
        HttpTransport transporte = new HttpTransport(configPara(base), new PausadorGravador());

        Assertions.assertTrue(
                transporte.obterObjeto(base + "/x", JsonNode.class).isEmpty());
        Assertions.assertTrue(transporte.obterLista(base + "/x", JsonNode.class).isEmpty());
    }

    @Test
    @DisplayName("Demais 4xx não são repetidos e viram IbgeClientException")
    void erroDeCliente() {
        AtomicInteger acessos = new AtomicInteger();
        String base = this.iniciar(contar(acessos, responder(404, "application/json", "{\"statusCode\":404}")));
        PausadorGravador pausa = new PausadorGravador();
        HttpTransport transporte = new HttpTransport(configPara(base), pausa);

        IbgeClientException erro = Assertions.assertThrows(
                IbgeClientException.class, () -> transporte.obterLista(base + "/x", JsonNode.class));

        Assertions.assertEquals(404, erro.codigoStatus());
        Assertions.assertEquals(1, acessos.get(), "4xx não deve ser repetido");
        Assertions.assertTrue(pausa.esperas.isEmpty());
    }

    @Test
    @DisplayName("5xx é repetido até o limite e vira IbgeServerException")
    void erroDeServidorRepetido() {
        AtomicInteger acessos = new AtomicInteger();
        String base = this.iniciar(contar(acessos, responder(500, "application/json", "{\"message\":\"boom\"}")));
        PausadorGravador pausa = new PausadorGravador();
        HttpTransport transporte = new HttpTransport(configPara(base), pausa);

        IbgeServerException erro = Assertions.assertThrows(
                IbgeServerException.class, () -> transporte.obterObjeto(base + "/x", JsonNode.class));

        Assertions.assertEquals(500, erro.codigoStatus());
        Assertions.assertEquals(3, acessos.get(), "deve tentar maxTentativas vezes");
        Assertions.assertEquals(2, pausa.esperas.size(), "deve esperar entre as tentativas");
    }

    @Test
    @DisplayName("429 respeita o Retry-After e vira IbgeRateLimitException ao esgotar")
    void limiteDeRequisicoes() {
        AtomicInteger acessos = new AtomicInteger();
        String base = this.iniciar(contar(acessos, exchange -> {
            exchange.getResponseHeaders().add("Retry-After", "1");
            byte[] corpo = "rate".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(429, corpo.length);
            try (OutputStream saida = exchange.getResponseBody()) {
                saida.write(corpo);
            }
        }));
        PausadorGravador pausa = new PausadorGravador();
        HttpTransport transporte = new HttpTransport(configPara(base), pausa);

        IbgeRateLimitException erro = Assertions.assertThrows(
                IbgeRateLimitException.class, () -> transporte.obterLista(base + "/x", JsonNode.class));

        Assertions.assertEquals(429, erro.codigoStatus());
        Assertions.assertEquals(Optional.of(Duration.ofSeconds(1)), erro.tempoEsperaSugerido());
        Assertions.assertEquals(3, acessos.get());
        Assertions.assertEquals(2, pausa.esperas.size());
        Assertions.assertTrue(
                pausa.esperas.stream().allMatch(d -> d.equals(Duration.ofSeconds(1))),
                "o backoff deve usar o Retry-After informado");
    }

    @Test
    @DisplayName("Resposta 2xx não-JSON (página de bloqueio) vira IbgeSerializationException")
    void respostaNaoJson() {
        String base = this.iniciar(responder(200, "text/html", "<html><body>bloqueado</body></html>"));
        HttpTransport transporte = new HttpTransport(configPara(base), new PausadorGravador());

        Assertions.assertThrows(
                IbgeSerializationException.class, () -> transporte.obterLista(base + "/x", JsonNode.class));
    }

    @Test
    @DisplayName("Falha de conexão é repetida e vira IbgeException")
    void falhaDeConexao() {
        String base = "http://localhost:" + portaLivre();
        PausadorGravador pausa = new PausadorGravador();
        HttpTransport transporte = new HttpTransport(configPara(base), pausa);

        IbgeException erro =
                Assertions.assertThrows(IbgeException.class, () -> transporte.obterLista(base + "/x", JsonNode.class));

        Assertions.assertFalse(erro instanceof solutions.held.ibge.exception.IbgeApiException);
        Assertions.assertEquals(2, pausa.esperas.size());
    }

    @Test
    @DisplayName("Usa o HttpClient fornecido (não segue o redirecionamento que o cliente padrão seguiria)")
    void usaHttpClientFornecido() {
        AtomicInteger acessos = new AtomicInteger();
        String base = this.iniciar(exchange -> {
            acessos.incrementAndGet();
            if (exchange.getRequestURI().getPath().endsWith("/destino")) {
                escrever(exchange, 200, "application/json", "[{\"id\":7}]");
            } else {
                exchange.getResponseHeaders().add("Location", "/destino");
                exchange.sendResponseHeaders(302, -1);
                exchange.close();
            }
        });

        // Cliente fornecido que NÃO segue redirecionamentos: o transporte vê o 302 como erro de cliente.
        HttpClient semRedirect = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();
        HttpTransport comFornecido = new HttpTransport(
                IbgeClientConfig.builder()
                        .urlBase(base)
                        .vazaoPorSegundo(0.0)
                        .httpClient(semRedirect)
                        .build(),
                new PausadorGravador());
        IbgeClientException erro = Assertions.assertThrows(
                IbgeClientException.class, () -> comFornecido.obterLista(base + "/redir", JsonNode.class));
        Assertions.assertEquals(302, erro.codigoStatus());

        // Sem cliente fornecido, o cliente padrão (segue redirecionamento) alcança o destino 200.
        HttpTransport comPadrao = new HttpTransport(configPara(base), new PausadorGravador());
        List<JsonNode> itens = comPadrao.obterLista(base + "/redir", JsonNode.class);
        Assertions.assertEquals(7, itens.get(0).get("id").asInt());
    }

    @Test
    @DisplayName("Envia o cabeçalho User-Agent configurado")
    void enviaUserAgent() {
        List<String> capturado = new ArrayList<>();
        String base = this.iniciar(exchange -> {
            capturado.add(exchange.getRequestHeaders().getFirst("User-Agent"));
            escrever(exchange, 200, "application/json", "[]");
        });
        IbgeClientConfig config = configPara(base);
        HttpTransport transporte = new HttpTransport(config, new PausadorGravador());

        transporte.obterLista(base + "/x", JsonNode.class);

        Assertions.assertEquals(1, capturado.size());
        Assertions.assertEquals(config.userAgent(), capturado.get(0));
        Assertions.assertTrue(capturado.get(0).startsWith("IBGE-JAVA-SDK/"));
    }

    // ----- infraestrutura de teste -----

    private static IbgeClientConfig configPara(String urlBase) {
        return IbgeClientConfig.builder()
                .urlBase(urlBase)
                .vazaoPorSegundo(0.0)
                .maxTentativas(3)
                .backoffInicial(Duration.ofMillis(1))
                .backoffMaximo(Duration.ofMillis(2))
                .build();
    }

    private String iniciar(HttpHandler handler) {
        try {
            this.servidor = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
            this.servidor.createContext("/", handler);
            this.servidor.start();
            return "http://localhost:" + this.servidor.getAddress().getPort();
        } catch (IOException e) {
            throw new IllegalStateException("Não foi possível iniciar o servidor de teste.", e);
        }
    }

    private static HttpHandler responder(int status, String contentType, String corpo) {
        return exchange -> escrever(exchange, status, contentType, corpo);
    }

    private static HttpHandler contar(AtomicInteger acessos, HttpHandler delegado) {
        return exchange -> {
            acessos.incrementAndGet();
            delegado.handle(exchange);
        };
    }

    private static void escrever(HttpExchange exchange, int status, String contentType, String corpo)
            throws IOException {
        if (contentType != null) {
            exchange.getResponseHeaders().add("Content-Type", contentType);
        }
        if (corpo == null) {
            exchange.sendResponseHeaders(status, -1);
            exchange.close();
            return;
        }
        byte[] bytes = corpo.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream saida = exchange.getResponseBody()) {
            saida.write(bytes);
        }
    }

    private static int portaLivre() {
        try (ServerSocket soquete = new ServerSocket(0)) {
            return soquete.getLocalPort();
        } catch (IOException e) {
            throw new IllegalStateException("Não foi possível reservar uma porta livre.", e);
        }
    }

    private static final class PausadorGravador implements Pausador {
        private final List<Duration> esperas = new ArrayList<>();

        @Override
        public void dormir(Duration duracao) {
            this.esperas.add(duracao);
        }
    }
}
