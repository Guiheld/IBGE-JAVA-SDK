package solutions.held.ibge.nomes;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import solutions.held.ibge.internal.HttpTransport;
import solutions.held.ibge.internal.QueryParams;
import solutions.held.ibge.model.nomes.Decada;
import solutions.held.ibge.model.nomes.FrequenciaNome;
import solutions.held.ibge.model.nomes.FrequenciaNomeLocalidade;
import solutions.held.ibge.model.nomes.RankingNome;
import solutions.held.ibge.model.nomes.Sexo;

/**
 * Sub-API de Nomes (Censo) do IBGE: a frequência e o ranking de prenomes no Brasil.
 *
 * <p>
 *     Cobre as consultas de {@code /api/v2/censos/nomes}: a série histórica de frequência de um nome por
 *     década de nascimento ({@link #buscarFrequencia(String)} e {@link #listarFrequencias(List)}), a mesma
 *     frequência agrupada por UF ({@link #listarFrequenciasPorUf(String)}) e o ranking dos nomes mais
 *     frequentes ({@link #listarRanking()}). Os recortes opcionais de sexo e localidade são informados por
 *     um {@link ConsultaNomes}; a década, exclusiva do ranking, é um {@link Decada}.
 * </p>
 *
 * <p>Peculiaridades da API de Nomes que a SDK trata ou expõe:</p>
 * <ul>
 *     <li>A API <strong>normaliza</strong> o nome consultado para maiúsculas e sem acentos
 *         ({@code "josé"} &rarr; {@code "JOSE"}); é essa forma que volta em
 *         {@link FrequenciaNome#nome()}.</li>
 *     <li>Um nome sem registros devolve resultado <strong>vazio</strong> (não erro).</li>
 *     <li>Ao consultar vários nomes de uma vez, a <strong>ordem</strong> da resposta não acompanha a da
 *         consulta — case os resultados por {@link FrequenciaNome#nome()}.</li>
 *     <li>Uma década fora da faixa publicada pode devolver vazio ou {@code HTTP 500}; por isso a década é
 *         o enum {@link Decada}, restrito às décadas válidas.</li>
 *     <li>Um sexo fora do vocabulário é <strong>silenciosamente ignorado</strong> pela API, e o eco de
 *         {@code sexo} na resposta é por vezes nulo mesmo com o filtro ativo — por isso o sexo é o enum
 *         {@link Sexo}, e o recorte é o que você pede, não o que a resposta ecoa.</li>
 * </ul>
 *
 * <p>É imutável, sem estado e segura para uso concorrente. Obtenha-a por
 * {@link solutions.held.ibge.IbgeClient#nomes()}.</p>
 *
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public final class NomesApi {

    private static final String CAMINHO = "/api/v2/censos/nomes";

    /** Um prenome é um único token de letras; o resto é recusado (e barra injeção no caminho). */
    private static final Pattern NOME_VALIDO = Pattern.compile("\\p{L}+");

    /** Separador percent-codificado de nomes na consulta múltipla ({@code |}). */
    private static final String SEPARADOR_NOMES = "%7C";

    private final HttpTransport transporte;
    private final String urlBase;

    /**
     * Cria a sub-API de Nomes.
     *
     * @param transporte transporte HTTP compartilhado pela SDK
     * @param urlBase endereço base do serviço do IBGE (sem barra final)
     * @since 29/11/2026
     */
    public NomesApi(HttpTransport transporte, String urlBase) {
        this.transporte = transporte;
        this.urlBase = urlBase;
    }

    /**
     * Busca a série histórica de frequência de um nome no Brasil.
     *
     * @param nome o prenome a consultar (a API normaliza para maiúsculas e sem acentos)
     * @return a frequência do nome por década, ou vazio quando o nome não tem registros
     * @throws NullPointerException quando {@code nome} é nulo
     * @throws IllegalArgumentException quando {@code nome} é em branco ou contém algo além de letras
     * @since 29/11/2026
     */
    public Optional<FrequenciaNome> buscarFrequencia(String nome) {
        return this.buscarFrequencia(nome, ConsultaNomes.criar());
    }

    /**
     * Busca a série histórica de frequência de um nome, com recorte de sexo e/ou localidade.
     *
     * @param nome o prenome a consultar
     * @param consulta o recorte (sexo e/ou localidade)
     * @return a frequência do nome por década no recorte, ou vazio quando não há registros
     * @throws NullPointerException quando {@code nome} ou {@code consulta} é nulo
     * @throws IllegalArgumentException quando {@code nome} é em branco ou contém algo além de letras
     * @since 29/11/2026
     */
    public Optional<FrequenciaNome> buscarFrequencia(String nome, ConsultaNomes consulta) {
        Objects.requireNonNull(nome, "nome não pode ser nulo.");
        Objects.requireNonNull(consulta, "consulta não pode ser nula.");
        return this.transporte.obterUnico(this.urlFrequencia(List.of(nome), consulta), FrequenciaNome.class);
    }

    /**
     * Lista a série histórica de frequência de vários nomes em uma só consulta, no Brasil.
     *
     * <p>A ordem da resposta não acompanha a da lista; case cada resultado por
     * {@link FrequenciaNome#nome()}. Nomes sem registros simplesmente não aparecem.</p>
     *
     * @param nomes os prenomes a consultar (ao menos um)
     * @return a lista imutável de séries, uma por nome com registros
     * @throws NullPointerException quando {@code nomes} (ou algum elemento) é nulo
     * @throws IllegalArgumentException quando a lista é vazia ou algum nome é em branco ou não é só letras
     * @since 29/11/2026
     */
    public List<FrequenciaNome> listarFrequencias(List<String> nomes) {
        return this.listarFrequencias(nomes, ConsultaNomes.criar());
    }

    /**
     * Lista a série histórica de frequência de vários nomes, com recorte de sexo e/ou localidade.
     *
     * @param nomes os prenomes a consultar (ao menos um)
     * @param consulta o recorte (sexo e/ou localidade)
     * @return a lista imutável de séries, uma por nome com registros no recorte
     * @throws NullPointerException quando {@code nomes} (ou algum elemento) ou {@code consulta} é nulo
     * @throws IllegalArgumentException quando a lista é vazia ou algum nome é em branco ou não é só letras
     * @since 29/11/2026
     */
    public List<FrequenciaNome> listarFrequencias(List<String> nomes, ConsultaNomes consulta) {
        Objects.requireNonNull(consulta, "consulta não pode ser nula.");
        return this.transporte.obterLista(this.urlFrequencia(nomes, consulta), FrequenciaNome.class);
    }

    /**
     * Lista a frequência de um nome agrupada por UF, com a proporção por 100&nbsp;000 habitantes.
     *
     * @param nome o prenome a consultar
     * @return a lista imutável por UF, ordenada pela proporção (decrescente), como a API devolve
     * @throws NullPointerException quando {@code nome} é nulo
     * @throws IllegalArgumentException quando {@code nome} é em branco ou contém algo além de letras
     * @since 29/11/2026
     */
    public List<FrequenciaNomeLocalidade> listarFrequenciasPorUf(String nome) {
        return this.consultarPorUf(nome, null);
    }

    /**
     * Lista a frequência de um nome agrupada por UF, restrita a um sexo.
     *
     * @param nome o prenome a consultar
     * @param sexo o sexo a filtrar
     * @return a lista imutável por UF, ordenada pela proporção (decrescente)
     * @throws NullPointerException quando {@code nome} ou {@code sexo} é nulo
     * @throws IllegalArgumentException quando {@code nome} é em branco ou contém algo além de letras
     * @since 29/11/2026
     */
    public List<FrequenciaNomeLocalidade> listarFrequenciasPorUf(String nome, Sexo sexo) {
        Objects.requireNonNull(sexo, "sexo não pode ser nulo.");
        return this.consultarPorUf(nome, sexo);
    }

    /**
     * Lista o ranking dos 20 nomes mais frequentes no Brasil (série completa).
     *
     * @return a lista imutável dos nomes ranqueados, do mais ao menos frequente
     * @since 29/11/2026
     */
    public List<RankingNome> listarRanking() {
        return this.consultarRanking(null, ConsultaNomes.criar());
    }

    /**
     * Lista o ranking dos 20 nomes mais frequentes, com recorte de sexo e/ou localidade.
     *
     * @param consulta o recorte (sexo e/ou localidade)
     * @return a lista imutável dos nomes ranqueados do recorte
     * @throws NullPointerException quando {@code consulta} é nulo
     * @since 29/11/2026
     */
    public List<RankingNome> listarRanking(ConsultaNomes consulta) {
        Objects.requireNonNull(consulta, "consulta não pode ser nula.");
        return this.consultarRanking(null, consulta);
    }

    /**
     * Lista o ranking dos 20 nomes mais frequentes em uma década de nascimento.
     *
     * @param decada a década de nascimento
     * @return a lista imutável dos nomes ranqueados na década
     * @throws NullPointerException quando {@code decada} é nula
     * @since 29/11/2026
     */
    public List<RankingNome> listarRanking(Decada decada) {
        Objects.requireNonNull(decada, "decada não pode ser nula.");
        return this.consultarRanking(decada, ConsultaNomes.criar());
    }

    /**
     * Lista o ranking dos 20 nomes mais frequentes em uma década, com recorte de sexo e/ou localidade.
     *
     * @param decada a década de nascimento
     * @param consulta o recorte (sexo e/ou localidade)
     * @return a lista imutável dos nomes ranqueados na década e no recorte
     * @throws NullPointerException quando {@code decada} ou {@code consulta} é nulo
     * @since 29/11/2026
     */
    public List<RankingNome> listarRanking(Decada decada, ConsultaNomes consulta) {
        Objects.requireNonNull(decada, "decada não pode ser nula.");
        Objects.requireNonNull(consulta, "consulta não pode ser nula.");
        return this.consultarRanking(decada, consulta);
    }

    private List<FrequenciaNomeLocalidade> consultarPorUf(String nome, Sexo sexo) {
        Objects.requireNonNull(nome, "nome não pode ser nulo.");
        StringBuilder url =
                new StringBuilder(this.urlBase).append(CAMINHO).append('/').append(segmento(List.of(nome)));
        QueryParams parametros =
                new QueryParams().adicionar("groupBy", "UF").adicionar("sexo", sexo == null ? null : sexo.codigo());
        anexar(url, parametros);
        return this.transporte.obterLista(url.toString(), FrequenciaUfWire.class).stream()
                .filter(wire -> wire.detalhes() != null && !wire.detalhes().isEmpty())
                .map(wire -> {
                    FrequenciaUfWire.Detalhe detalhe = wire.detalhes().get(0);
                    return new FrequenciaNomeLocalidade(
                            wire.localidade(), detalhe.populacao(), detalhe.frequencia(), detalhe.proporcao());
                })
                .toList();
    }

    private List<RankingNome> consultarRanking(Decada decada, ConsultaNomes consulta) {
        StringBuilder url = new StringBuilder(this.urlBase).append(CAMINHO).append("/ranking");
        QueryParams parametros = new QueryParams()
                .adicionar("decada", decada == null ? null : decada.anoInicial())
                .adicionar("localidade", consulta.localidade())
                .adicionar(
                        "sexo", consulta.sexo() == null ? null : consulta.sexo().codigo());
        anexar(url, parametros);
        return this.transporte
                .obterUnico(url.toString(), RankingWire.class)
                .map(wire -> wire.nomes() == null ? List.<RankingNome>of() : List.copyOf(wire.nomes()))
                .orElseGet(List::of);
    }

    private String urlFrequencia(List<String> nomes, ConsultaNomes consulta) {
        StringBuilder url =
                new StringBuilder(this.urlBase).append(CAMINHO).append('/').append(segmento(nomes));
        QueryParams parametros = new QueryParams()
                .adicionar("localidade", consulta.localidade())
                .adicionar(
                        "sexo", consulta.sexo() == null ? null : consulta.sexo().codigo());
        anexar(url, parametros);
        return url.toString();
    }

    private static void anexar(StringBuilder url, QueryParams parametros) {
        if (!parametros.vazio()) {
            url.append('?').append(parametros.paraQueryString());
        }
    }

    private static String segmento(List<String> nomes) {
        Objects.requireNonNull(nomes, "nomes não pode ser nulo.");
        if (nomes.isEmpty()) {
            throw new IllegalArgumentException("informe ao menos um nome.");
        }
        return nomes.stream().map(nome -> encodar(exigirNomeValido(nome))).collect(Collectors.joining(SEPARADOR_NOMES));
    }

    private static String exigirNomeValido(String nome) {
        Objects.requireNonNull(nome, "nome não pode ser nulo.");
        String limpo = nome.strip();
        if (limpo.isEmpty()) {
            throw new IllegalArgumentException("nome não pode ser em branco.");
        }
        if (!NOME_VALIDO.matcher(limpo).matches()) {
            throw new IllegalArgumentException("nome deve conter apenas letras; recebido: " + nome + ".");
        }
        return limpo;
    }

    private static String encodar(String nome) {
        return URLEncoder.encode(nome, StandardCharsets.UTF_8);
    }
}
