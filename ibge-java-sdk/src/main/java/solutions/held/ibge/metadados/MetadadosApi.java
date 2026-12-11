package solutions.held.ibge.metadados;

import java.time.Year;
import java.time.YearMonth;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;
import solutions.held.ibge.internal.HttpTransport;
import solutions.held.ibge.model.metadados.Metadado;
import solutions.held.ibge.model.metadados.PeriodoMetadado;
import solutions.held.ibge.model.metadados.PesquisaMetadado;

/**
 * Sub-API de Metadados do IBGE: a base de metadados das pesquisas (operações estatísticas).
 *
 * <p>
 *     Cobre {@code /api/v2/metadados}: o catálogo de pesquisas com metadados associados
 *     ({@link #listarPesquisas()}), os períodos pesquisados de uma pesquisa ({@link #listarPeriodos(String)})
 *     e os metadados completos de uma pesquisa num período ({@link #buscarMetadados(String, int)} e as
 *     sobrecargas com mês e ordem, inclusive as que recebem {@link Year} e {@link YearMonth}). Nesta API,
 *     "pesquisa" e "operação estatística" são intercambiáveis.
 * </p>
 *
 * <p>Peculiaridades que a SDK trata ou expõe:</p>
 * <ul>
 *     <li>A pesquisa é identificada por um <strong>código alfabético</strong> (por exemplo, {@code "AC"}),
 *         não numérico; a SDK valida que é alfanumérico antes de montar o caminho, barrando injeção.</li>
 *     <li>O mês ({@code MM}) só se aplica às pesquisas conjunturais (periodicidade de publicação inferior a
 *         um ano); nas estruturais (anuais ou maiores) é {@code 0}. A ordem desempata mais de uma
 *         publicação no mesmo período ({@code 0} é a primeira/mais recente).</li>
 *     <li>O endpoint de detalhe devolve um <strong>objeto único</strong> (não uma lista); muitos campos vêm
 *         vazios ou nulos conforme o preenchimento de cada pesquisa, e quase todo texto tem um par em
 *         inglês, frequentemente nulo.</li>
 * </ul>
 *
 * <p>É imutável, sem estado e segura para uso concorrente. Obtenha-a por
 * {@link solutions.held.ibge.IbgeClient#metadados()}.</p>
 *
 * @author Guilherme A. Held
 * @since 11/12/2026
 */
public final class MetadadosApi {

    private static final String CAMINHO = "/api/v2/metadados";
    private static final Pattern ALFANUMERICO = Pattern.compile("[A-Za-z0-9]+");

    private final HttpTransport transporte;
    private final String urlBase;

    /**
     * Cria a sub-API de Metadados.
     *
     * @param transporte transporte HTTP compartilhado pela SDK
     * @param urlBase endereço base do serviço do IBGE (sem barra final)
     * @since 11/12/2026
     */
    public MetadadosApi(HttpTransport transporte, String urlBase) {
        this.transporte = transporte;
        this.urlBase = urlBase;
    }

    /**
     * Lista as pesquisas (operações estatísticas) que têm metadados associados.
     *
     * @return a lista imutável de pesquisas do catálogo de metadados
     * @since 11/12/2026
     */
    public List<PesquisaMetadado> listarPesquisas() {
        return this.transporte.obterLista(this.urlBase + CAMINHO + "/pesquisas", PesquisaMetadado.class);
    }

    /**
     * Lista os períodos pesquisados com metadados associados de uma pesquisa.
     *
     * @param pesquisa código da pesquisa na base de metadados (por exemplo, {@code "AC"})
     * @return a lista imutável de períodos
     * @throws NullPointerException quando {@code pesquisa} é nula
     * @throws IllegalArgumentException quando {@code pesquisa} é em branco ou não é alfanumérica
     * @since 11/12/2026
     */
    public List<PeriodoMetadado> listarPeriodos(String pesquisa) {
        return this.transporte.obterLista(
                this.urlBase + CAMINHO + "/pesquisas/" + exigirCodigo(pesquisa) + "/periodos", PeriodoMetadado.class);
    }

    /**
     * Busca os metadados de uma pesquisa em um ano, na primeira ocorrência do período (mês e ordem
     * {@code 0}). Adequado às pesquisas estruturais (anuais); para as conjunturais, informe o mês pela
     * sobrecarga {@link #buscarMetadados(String, int, int, int)}.
     *
     * @param pesquisa código da pesquisa na base de metadados (por exemplo, {@code "AC"})
     * @param ano ano pesquisado (por exemplo, {@code 2003})
     * @return os metadados da pesquisa no período; {@link Optional} vazio só para um corpo de resposta vazio
     * @throws NullPointerException quando {@code pesquisa} é nula
     * @throws IllegalArgumentException quando {@code pesquisa} é em branco ou não é alfanumérica, ou
     *     {@code ano} não é positivo
     * @since 11/12/2026
     */
    public Optional<Metadado> buscarMetadados(String pesquisa, int ano) {
        exigirAno(ano);
        return this.transporte.obterObjeto(
                this.urlBase + CAMINHO + "/" + exigirCodigo(pesquisa) + "/" + ano, Metadado.class);
    }

    /**
     * Busca os metadados de uma pesquisa em um período preciso (ano, mês e ordem de publicação).
     *
     * @param pesquisa código da pesquisa na base de metadados (por exemplo, {@code "AC"})
     * @param ano ano pesquisado (por exemplo, {@code 2003})
     * @param mes mês do período (1 a 12) nas pesquisas conjunturais; {@code 0} nas estruturais
     * @param ordem ordem de publicação no período ({@code 0} é a primeira)
     * @return os metadados da pesquisa no período; {@link Optional} vazio só para um corpo de resposta vazio
     * @throws NullPointerException quando {@code pesquisa} é nula
     * @throws IllegalArgumentException quando {@code pesquisa} é em branco ou não é alfanumérica,
     *     {@code ano} não é positivo, ou {@code mes}/{@code ordem} é negativo
     * @since 11/12/2026
     */
    public Optional<Metadado> buscarMetadados(String pesquisa, int ano, int mes, int ordem) {
        exigirAno(ano);
        exigirNaoNegativo(mes, "mes");
        exigirNaoNegativo(ordem, "ordem");
        return this.transporte.obterObjeto(
                this.urlBase + CAMINHO + "/" + exigirCodigo(pesquisa) + "/" + ano + "/" + mes + "/" + ordem,
                Metadado.class);
    }

    /**
     * Busca os metadados de uma pesquisa em um período preciso, informando ano e mês juntos como um
     * {@link YearMonth} — conveniente para as pesquisas conjunturais, cujo período inclui o mês.
     *
     * <p>Encaminha para {@link #buscarMetadados(String, int, int, int)} com o ano e o mês da competência.</p>
     *
     * @param pesquisa código da pesquisa na base de metadados (por exemplo, {@code "AC"})
     * @param competencia ano e mês do período pesquisado (por exemplo, {@code YearMonth.of(2003, 1)})
     * @param ordem ordem de publicação no período ({@code 0} é a primeira)
     * @return os metadados da pesquisa no período; {@link Optional} vazio só para um corpo de resposta vazio
     * @throws NullPointerException quando {@code pesquisa} ou {@code competencia} é nulo
     * @throws IllegalArgumentException quando {@code pesquisa} é em branco ou não é alfanumérica,
     *     {@code ordem} é negativa, ou o ano de {@code competencia} não é positivo
     * @since 11/12/2026
     */
    public Optional<Metadado> buscarMetadados(String pesquisa, YearMonth competencia, int ordem) {
        return buscarMetadados(pesquisa, competencia.getYear(), competencia.getMonthValue(), ordem);
    }

    /**
     * Busca os metadados de uma pesquisa em um ano informado como um {@link Year} — conveniente para as
     * pesquisas estruturais (anuais). Usa a primeira ocorrência do período (mês e ordem {@code 0}).
     *
     * <p>Encaminha para {@link #buscarMetadados(String, int)} com o valor do ano.</p>
     *
     * @param pesquisa código da pesquisa na base de metadados (por exemplo, {@code "AC"})
     * @param ano ano do período pesquisado (por exemplo, {@code Year.of(2003)})
     * @return os metadados da pesquisa no período; {@link Optional} vazio só para um corpo de resposta vazio
     * @throws NullPointerException quando {@code pesquisa} ou {@code ano} é nulo
     * @throws IllegalArgumentException quando {@code pesquisa} é em branco ou não é alfanumérica, ou o valor
     *     de {@code ano} não é positivo
     * @since 11/12/2026
     */
    public Optional<Metadado> buscarMetadados(String pesquisa, Year ano) {
        return buscarMetadados(pesquisa, ano.getValue());
    }

    private static String exigirCodigo(String pesquisa) {
        Objects.requireNonNull(pesquisa, "pesquisa não pode ser nula.");
        String limpo = pesquisa.strip();
        if (limpo.isEmpty()) {
            throw new IllegalArgumentException("pesquisa não pode ser em branco.");
        }
        if (!ALFANUMERICO.matcher(limpo).matches()) {
            throw new IllegalArgumentException(
                    "pesquisa deve conter apenas letras e dígitos; recebido: " + pesquisa + ".");
        }
        return limpo;
    }

    private static void exigirAno(int ano) {
        if (ano <= 0) {
            throw new IllegalArgumentException("ano deve ser positivo; recebido: " + ano + ".");
        }
    }

    private static void exigirNaoNegativo(int valor, String nome) {
        if (valor < 0) {
            throw new IllegalArgumentException(nome + " não pode ser negativo; recebido: " + valor + ".");
        }
    }
}
