package solutions.held.ibge.agregados;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Filtro opcional do catálogo de agregados ({@link AgregadosApi#listarAgregados(FiltroAgregados)}).
 *
 * <p>
 *     A rota {@code /api/v3/agregados} permite restringir o catálogo por período, assunto, classificação,
 *     periodicidade e nível geográfico. Este objeto reúne esses filtros — todos opcionais — de forma
 *     imutável e encadeável a partir de {@link #criar()}; cada método devolve uma nova instância:
 * </p>
 *
 * <pre>{@code
 * // agregados de periodicidade mensal (P5) que publicam resultados para municípios (N6)
 * ibge.agregados().listarAgregados(FiltroAgregados.criar().periodicidade("P5").nivel("N6"));
 * }</pre>
 *
 * <p>
 *     Os valores vão como parâmetros de query (codificados); um filtro vazio equivale a
 *     {@link AgregadosApi#listarAgregados()} (catálogo completo). Consulte os identificadores de assunto,
 *     classificação, periodicidade, nível e período na Base de identificadores do IBGE.
 * </p>
 *
 * @author Guilherme A. Held
 * @since 04/12/2026
 */
public final class FiltroAgregados {

    private static final Pattern ALFANUMERICO = Pattern.compile("[A-Za-z0-9]+");

    private final String periodo;
    private final Integer assunto;
    private final Integer classificacao;
    private final String periodicidade;
    private final String nivel;

    private FiltroAgregados(
            String periodo, Integer assunto, Integer classificacao, String periodicidade, String nivel) {
        this.periodo = periodo;
        this.assunto = assunto;
        this.classificacao = classificacao;
        this.periodicidade = periodicidade;
        this.nivel = nivel;
    }

    /**
     * Cria um filtro vazio (sem restrições).
     *
     * @return um novo filtro vazio
     * @since 04/12/2026
     */
    public static FiltroAgregados criar() {
        return new FiltroAgregados(null, null, null, null, null);
    }

    /**
     * Restringe aos agregados que disponibilizam resultados para o período informado, qualificado pela
     * periodicidade (por exemplo, {@code "P5[202001]"} para o mês de janeiro de 2020).
     *
     * @param periodo período qualificado pela periodicidade (por exemplo, {@code "P5[202001]"})
     * @return um novo filtro com o período definido
     * @throws NullPointerException quando {@code periodo} é nulo
     * @throws IllegalArgumentException quando {@code periodo} é em branco
     * @since 04/12/2026
     */
    public FiltroAgregados periodo(String periodo) {
        Objects.requireNonNull(periodo, "periodo não pode ser nulo.");
        String limpo = periodo.strip();
        if (limpo.isEmpty()) {
            throw new IllegalArgumentException("periodo não pode ser em branco.");
        }
        return new FiltroAgregados(limpo, this.assunto, this.classificacao, this.periodicidade, this.nivel);
    }

    /**
     * Restringe aos agregados que contêm o assunto informado.
     *
     * @param assunto código do assunto (por exemplo, {@code 70}); deve ser positivo
     * @return um novo filtro com o assunto definido
     * @throws IllegalArgumentException quando {@code assunto} não é positivo
     * @since 04/12/2026
     */
    public FiltroAgregados assunto(int assunto) {
        exigirPositivo(assunto, "assunto");
        return new FiltroAgregados(this.periodo, assunto, this.classificacao, this.periodicidade, this.nivel);
    }

    /**
     * Restringe aos agregados que contêm a classificação informada.
     *
     * @param classificacao código da classificação (por exemplo, {@code 12896}); deve ser positivo
     * @return um novo filtro com a classificação definida
     * @throws IllegalArgumentException quando {@code classificacao} não é positivo
     * @since 04/12/2026
     */
    public FiltroAgregados classificacao(int classificacao) {
        exigirPositivo(classificacao, "classificação");
        return new FiltroAgregados(this.periodo, this.assunto, classificacao, this.periodicidade, this.nivel);
    }

    /**
     * Restringe aos agregados com a periodicidade de divulgação informada (por exemplo, {@code "P5"} para
     * mensal).
     *
     * @param periodicidade código da periodicidade (por exemplo, {@code "P5"}); apenas letras e dígitos
     * @return um novo filtro com a periodicidade definida
     * @throws NullPointerException quando {@code periodicidade} é nula
     * @throws IllegalArgumentException quando {@code periodicidade} é em branco ou não alfanumérica
     * @since 04/12/2026
     */
    public FiltroAgregados periodicidade(String periodicidade) {
        String limpo = exigirAlfanumerico(periodicidade, "periodicidade");
        return new FiltroAgregados(this.periodo, this.assunto, this.classificacao, limpo, this.nivel);
    }

    /**
     * Restringe aos agregados que disponibilizam resultados para o nível geográfico informado (por
     * exemplo, {@code "N6"} para municípios).
     *
     * @param nivel código do nível geográfico (por exemplo, {@code "N6"}); apenas letras e dígitos
     * @return um novo filtro com o nível definido
     * @throws NullPointerException quando {@code nivel} é nulo
     * @throws IllegalArgumentException quando {@code nivel} é em branco ou não alfanumérico
     * @since 04/12/2026
     */
    public FiltroAgregados nivel(String nivel) {
        String limpo = exigirAlfanumerico(nivel, "nivel");
        return new FiltroAgregados(this.periodo, this.assunto, this.classificacao, this.periodicidade, limpo);
    }

    String periodo() {
        return this.periodo;
    }

    Integer assunto() {
        return this.assunto;
    }

    Integer classificacao() {
        return this.classificacao;
    }

    String periodicidade() {
        return this.periodicidade;
    }

    String nivel() {
        return this.nivel;
    }

    private static void exigirPositivo(int valor, String nome) {
        if (valor <= 0) {
            throw new IllegalArgumentException("O código de " + nome + " deve ser positivo; recebido: " + valor + ".");
        }
    }

    private static String exigirAlfanumerico(String valor, String nome) {
        Objects.requireNonNull(valor, nome + " não pode ser nulo.");
        String limpo = valor.strip();
        if (!ALFANUMERICO.matcher(limpo).matches()) {
            throw new IllegalArgumentException(nome + " deve conter apenas letras e dígitos; recebido: " + valor + ".");
        }
        return limpo;
    }
}
