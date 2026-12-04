package solutions.held.ibge.pesquisas;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import solutions.held.ibge.internal.HttpTransport;
import solutions.held.ibge.model.pesquisas.Indicador;
import solutions.held.ibge.model.pesquisas.PeriodoPesquisa;
import solutions.held.ibge.model.pesquisas.Pesquisa;
import solutions.held.ibge.model.pesquisas.RankingPesquisa;
import solutions.held.ibge.model.pesquisas.ResultadoLocalidade;

/**
 * Sub-API de Pesquisas do IBGE: o catálogo de pesquisas, seus períodos, a árvore de indicadores e os
 * resultados por localidade.
 *
 * <p>
 *     Cobre {@code /api/v1/pesquisas}: o catálogo ({@link #listarPesquisas()}), uma pesquisa
 *     ({@link #buscarPesquisa(int)}), seus períodos de referência ({@link #listarPeriodos(int)}), a árvore
 *     de indicadores de um período ({@link #listarIndicadores(int, String)}), os valores de um indicador
 *     por localidade ({@link #consultarResultados(int, String, int, String, int...)}) e o ranking das
 *     localidades por um indicador ({@link #consultarRanking(int, String, int)}).
 * </p>
 *
 * <p>
 *     Peculiaridades da API: os indicadores (e os resultados) variam por <strong>período</strong> — pedir
 *     indicadores sem um período, ou misturando períodos de versões diferentes, resulta em
 *     {@code HTTP 400}; por isso estes métodos sempre exigem um período. Uma pesquisa inexistente
 *     <strong>não</strong> devolve vazio: o IBGE responde {@code HTTP 500}, propagado como
 *     {@link solutions.held.ibge.exception.IbgeServerException}; daí a validação local de que o código da
 *     pesquisa é positivo.
 * </p>
 *
 * <p>É imutável, sem estado e segura para uso concorrente. Obtenha-a por
 * {@link solutions.held.ibge.IbgeClient#pesquisas()}.</p>
 *
 * @author Guilherme A. Held
 * @since 04/12/2026
 */
public final class PesquisasApi {

    private static final String CAMINHO = "/api/v1/pesquisas";
    private static final Pattern ALFANUMERICO = Pattern.compile("[A-Za-z0-9]+");
    // Períodos podem ser intervalos com hífen ("2017-2018", "20200503-20200509") — ou um lone "-".
    private static final Pattern PERIODO = Pattern.compile("[A-Za-z0-9-]+");

    private final HttpTransport transporte;
    private final String urlBase;

    /**
     * Cria a sub-API de Pesquisas.
     *
     * @param transporte transporte HTTP compartilhado pela SDK
     * @param urlBase endereço base do serviço do IBGE (sem barra final)
     * @since 04/12/2026
     */
    public PesquisasApi(HttpTransport transporte, String urlBase) {
        this.transporte = transporte;
        this.urlBase = urlBase;
    }

    /**
     * Lista o catálogo de pesquisas.
     *
     * @return a lista imutável de pesquisas
     * @since 04/12/2026
     */
    public List<Pesquisa> listarPesquisas() {
        return this.transporte.obterLista(this.urlBase + CAMINHO, Pesquisa.class);
    }

    /**
     * Busca uma pesquisa pelo código.
     *
     * <p>Uma pesquisa inexistente não devolve vazio: o IBGE responde {@code HTTP 500}, propagado como
     * {@link solutions.held.ibge.exception.IbgeServerException}. O {@link Optional} vazio só ocorreria para
     * um corpo de resposta vazio.</p>
     *
     * @param pesquisa código numérico da pesquisa (por exemplo, {@code 1})
     * @return a pesquisa
     * @throws IllegalArgumentException quando {@code pesquisa} não é positivo
     * @since 04/12/2026
     */
    public Optional<Pesquisa> buscarPesquisa(int pesquisa) {
        exigirPositivo(pesquisa, "pesquisa");
        return this.transporte.obterObjeto(this.urlBase + CAMINHO + "/" + pesquisa, Pesquisa.class);
    }

    /**
     * Lista os períodos de referência de uma pesquisa.
     *
     * @param pesquisa código numérico da pesquisa
     * @return a lista imutável de períodos
     * @throws IllegalArgumentException quando {@code pesquisa} não é positivo
     * @since 04/12/2026
     */
    public List<PeriodoPesquisa> listarPeriodos(int pesquisa) {
        exigirPositivo(pesquisa, "pesquisa");
        return this.transporte.obterLista(this.urlBase + CAMINHO + "/" + pesquisa + "/periodos", PeriodoPesquisa.class);
    }

    /**
     * Lista a árvore de indicadores de uma pesquisa em um período.
     *
     * <p>A resposta é a raiz da árvore — cada {@link Indicador} pode ter filhos. É obrigatório informar um
     * período, pois os indicadores variam por período.</p>
     *
     * @param pesquisa código numérico da pesquisa
     * @param periodo código do período (por exemplo, {@code "2017"})
     * @return a lista imutável de indicadores de topo (cada um com a sua subárvore)
     * @throws NullPointerException quando {@code periodo} é nulo
     * @throws IllegalArgumentException quando {@code pesquisa} não é positivo ou {@code periodo} é em branco
     *     ou não é alfanumérico
     * @since 04/12/2026
     */
    public List<Indicador> listarIndicadores(int pesquisa, String periodo) {
        exigirPositivo(pesquisa, "pesquisa");
        return this.transporte.obterLista(
                this.urlBase + CAMINHO + "/" + pesquisa + "/periodos/" + exigirPeriodo(periodo) + "/indicadores",
                Indicador.class);
    }

    /**
     * Consulta os valores de um indicador de uma pesquisa, por localidade, em um período.
     *
     * @param pesquisa código numérico da pesquisa
     * @param periodo código do período (por exemplo, {@code "2017"})
     * @param indicador código numérico do indicador (de {@link #listarIndicadores(int, String)})
     * @param nivel código do nível territorial (por exemplo, {@code "N6"} para municípios)
     * @param codigos códigos de localidade do nível; vazio = todas as localidades do nível
     * @return a lista imutável de resultados por localidade, vazia quando não há dados
     * @throws NullPointerException quando {@code periodo} ou {@code nivel} é nulo
     * @throws IllegalArgumentException quando {@code pesquisa} ou {@code indicador} não é positivo,
     *     {@code periodo}/{@code nivel} é em branco ou não é alfanumérico, ou algum código não é positivo
     * @since 04/12/2026
     */
    public List<ResultadoLocalidade> consultarResultados(
            int pesquisa, String periodo, int indicador, String nivel, int... codigos) {
        exigirPositivo(pesquisa, "pesquisa");
        exigirPositivo(indicador, "indicador");
        String periodoValido = exigirPeriodo(periodo);
        String nivelValido = exigirAlfanumerico(nivel, "nivel");
        String url = this.urlBase + CAMINHO + "/" + pesquisa + "/periodos/" + periodoValido + "/indicadores/"
                + indicador + "/resultados/" + segmentoLocalidades(nivelValido, codigos);
        return this.transporte.obterLista(url, ResultadoIndicadorWire.class).stream()
                .flatMap(wire -> wire.resultados().stream())
                .collect(Collectors.toUnmodifiableList());
    }

    /**
     * Consulta o ranking das localidades por um indicador de uma pesquisa, em um período.
     *
     * <p>As localidades vêm ordenadas pelo valor do indicador (o IBGE ordena de forma decrescente por
     * padrão), cada uma com a sua {@link solutions.held.ibge.model.pesquisas.ColocacaoRanking posição e
     * ranking} — localidades de mesmo valor compartilham o ranking.</p>
     *
     * <p>O ranking só faz sentido para indicadores numéricos ou monetários (classes {@code N} ou
     * {@code $}): pedi-lo para um indicador categórico ou agrupador resulta em {@code HTTP 500}, propagado
     * como {@link solutions.held.ibge.exception.IbgeServerException}. O período é obrigatório — como nos
     * demais métodos, os indicadores variam por período.</p>
     *
     * @param pesquisa código numérico da pesquisa
     * @param periodo código do período (por exemplo, {@code "2017"})
     * @param indicador código numérico do indicador (de {@link #listarIndicadores(int, String)})
     * @return o ranking; {@link Optional} vazio só ocorreria para um corpo de resposta vazio
     * @throws NullPointerException quando {@code periodo} é nulo
     * @throws IllegalArgumentException quando {@code pesquisa} ou {@code indicador} não é positivo, ou
     *     {@code periodo} é em branco ou não é alfanumérico
     * @since 04/12/2026
     */
    public Optional<RankingPesquisa> consultarRanking(int pesquisa, String periodo, int indicador) {
        exigirPositivo(pesquisa, "pesquisa");
        exigirPositivo(indicador, "indicador");
        String url = this.urlBase + CAMINHO + "/" + pesquisa + "/periodos/" + exigirPeriodo(periodo) + "/indicadores/"
                + indicador + "/ranking";
        return this.transporte.obterUnico(url, RankingPesquisa.class);
    }

    private static String segmentoLocalidades(String nivel, int... codigos) {
        if (codigos.length == 0) {
            return nivel;
        }
        StringBuilder lista = new StringBuilder();
        for (int codigo : codigos) {
            exigirPositivo(codigo, "código de localidade");
            if (lista.length() > 0) {
                // vírgula percent-codificada: o segmento vai no caminho da URI.
                lista.append("%2C");
            }
            lista.append(codigo);
        }
        // colchetes percent-codificados (ilegais crus no caminho de URI).
        return nivel + "%5B" + lista + "%5D";
    }

    private static void exigirPositivo(int valor, String nome) {
        if (valor <= 0) {
            throw new IllegalArgumentException("O código de " + nome + " deve ser positivo; recebido: " + valor + ".");
        }
    }

    private static String exigirPeriodo(String periodo) {
        return exigirCasando(periodo, "periodo", PERIODO, "alfanumérico (hífen permitido em intervalos)");
    }

    private static String exigirAlfanumerico(String valor, String nome) {
        return exigirCasando(valor, nome, ALFANUMERICO, "alfanumérico");
    }

    private static String exigirCasando(String valor, String nome, Pattern padrao, String descricao) {
        Objects.requireNonNull(valor, nome + " não pode ser nulo.");
        String limpo = valor.strip();
        if (limpo.isEmpty()) {
            throw new IllegalArgumentException(nome + " não pode ser em branco.");
        }
        if (!padrao.matcher(limpo).matches()) {
            throw new IllegalArgumentException(nome + " deve ser " + descricao + "; recebido: " + valor + ".");
        }
        return limpo;
    }
}
