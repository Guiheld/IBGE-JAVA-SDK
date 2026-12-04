package solutions.held.ibge.agregados;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Consulta tipada à série de dados de um agregado do SIDRA (a DSL do endpoint de dados).
 *
 * <p>
 *     Monta, de forma imutável e validada, a requisição de dados: o agregado (obrigatório), as variáveis,
 *     os períodos, as localidades (por nível, com ou sem recorte) e as classificações. É construída por
 *     encadeamento a partir de {@link #doAgregado(int)}, e cada método devolve uma nova instância:
 * </p>
 *
 * <pre>{@code
 * ConsultaDados consulta = ConsultaDados.doAgregado(1419)
 *         .variavel(63)                 // vazio = todas (all); variaveisPadrao() = allxp
 *         .periodos("201201", "201202") // ou intervaloDePeriodos(...) / ultimosPeriodos(6)
 *         .localidades("N6", 3550308)   // municípios; ou nivel("N1") para o Brasil inteiro
 *         .classificacao(315, 7169);    // classificação 315, categoria 7169
 * List<Observacao> dados = ibge.agregados().listarObservacoes(consulta);
 * }</pre>
 *
 * <p>
 *     Há três modos de recortar os períodos, mutuamente exclusivos (a última chamada vence):
 *     {@link #periodos(String...)} (lista), {@link #intervaloDePeriodos(String, String)} (intervalo) e
 *     {@link #ultimosPeriodos(int)} (os <em>n</em> mais recentes, o {@code /periodos/-n} do SIDRA). Sem
 *     nenhum deles, a API devolve os períodos mais recentes por padrão.
 * </p>
 *
 * <p>
 *     As defesas locais evitam o {@code HTTP 500} determinístico do SIDRA para consultas malformadas:
 *     agregado, variáveis, códigos de localidade e de categoria positivos; nível e período em formato
 *     válido; e <strong>ao menos uma localidade</strong> é exigida na hora da consulta (o SIDRA responde
 *     500 sem {@code localidades}). Combinações que só os metadados conhecem (um nível que o agregado não
 *     publica, por exemplo) ainda podem resultar em {@code 500}, propagado como
 *     {@link solutions.held.ibge.exception.IbgeServerException}.
 * </p>
 *
 * @author Guilherme A. Held
 * @since 30/11/2026
 */
public final class ConsultaDados {

    private static final Pattern PERIODO = Pattern.compile("\\d{4,6}");
    private static final Pattern NIVEL = Pattern.compile("[A-Za-z0-9]+");
    private static final String SEPARADOR_CAMINHO = "%7C";

    private final int agregado;
    private final List<Integer> variaveis;
    private final List<String> periodos;
    private final String intervaloDe;
    private final String intervaloAte;
    private final Integer ultimosN;
    private final boolean variaveisPadrao;
    private final List<String> localidades;
    private final List<String> classificacoes;

    private ConsultaDados(
            int agregado,
            List<Integer> variaveis,
            List<String> periodos,
            String intervaloDe,
            String intervaloAte,
            Integer ultimosN,
            boolean variaveisPadrao,
            List<String> localidades,
            List<String> classificacoes) {
        this.agregado = agregado;
        this.variaveis = variaveis;
        this.periodos = periodos;
        this.intervaloDe = intervaloDe;
        this.intervaloAte = intervaloAte;
        this.ultimosN = ultimosN;
        this.variaveisPadrao = variaveisPadrao;
        this.localidades = localidades;
        this.classificacoes = classificacoes;
    }

    /**
     * Inicia uma consulta ao agregado informado.
     *
     * @param agregado código numérico do agregado (por exemplo, {@code 1419})
     * @return uma nova consulta
     * @throws IllegalArgumentException quando {@code agregado} não é positivo
     * @since 30/11/2026
     */
    public static ConsultaDados doAgregado(int agregado) {
        exigirPositivo(agregado, "agregado");
        return new ConsultaDados(agregado, List.of(), List.of(), null, null, null, false, List.of(), List.of());
    }

    /**
     * Acrescenta uma ou mais variáveis ao recorte. Sem nenhuma variável, a consulta traz todas
     * ({@code all}); veja {@link #variaveisPadrao()} para apenas as variáveis padrão ({@code allxp}).
     *
     * @param ids códigos das variáveis (por exemplo, {@code 63})
     * @return uma nova consulta com as variáveis acrescentadas
     * @throws IllegalArgumentException quando algum código não é positivo
     * @since 30/11/2026
     */
    public ConsultaDados variavel(int... ids) {
        List<Integer> novas = new ArrayList<>(this.variaveis);
        for (int id : ids) {
            exigirPositivo(id, "variável");
            novas.add(id);
        }
        return new ConsultaDados(
                this.agregado,
                List.copyOf(novas),
                this.periodos,
                this.intervaloDe,
                this.intervaloAte,
                this.ultimosN,
                this.variaveisPadrao,
                this.localidades,
                this.classificacoes);
    }

    /**
     * Restringe a consulta às <strong>variáveis padrão</strong> do agregado, sem as variáveis percentuais
     * geradas automaticamente pela API — o {@code allxp} do SIDRA.
     *
     * <p>Só tem efeito quando nenhuma variável específica é informada: por padrão (sem esta chamada e sem
     * {@link #variavel(int...)}), a consulta usa {@code all}, que <em>inclui</em> as percentuais
     * auto-geradas; com esta chamada, usa {@code allxp}, que as exclui. Variáveis específicas informadas
     * por {@link #variavel(int...)} prevalecem sobre ambos.</p>
     *
     * @return uma nova consulta restrita às variáveis padrão (sem as percentuais auto-geradas)
     * @since 04/12/2026
     */
    public ConsultaDados variaveisPadrao() {
        return new ConsultaDados(
                this.agregado,
                this.variaveis,
                this.periodos,
                this.intervaloDe,
                this.intervaloAte,
                this.ultimosN,
                true,
                this.localidades,
                this.classificacoes);
    }

    /**
     * Define os períodos pela lista (substitui um intervalo ou os últimos N definidos antes). Sem
     * períodos, a consulta usa o padrão do IBGE (os períodos mais recentes).
     *
     * @param periodos códigos de período (por exemplo, {@code "201201"})
     * @return uma nova consulta com os períodos definidos
     * @throws IllegalArgumentException quando algum período não tem o formato esperado (4 a 6 dígitos)
     * @since 30/11/2026
     */
    public ConsultaDados periodos(String... periodos) {
        List<String> lista = new ArrayList<>();
        for (String periodo : periodos) {
            exigirPeriodo(periodo);
            lista.add(periodo.strip());
        }
        return new ConsultaDados(
                this.agregado,
                this.variaveis,
                List.copyOf(lista),
                null,
                null,
                null,
                this.variaveisPadrao,
                this.localidades,
                this.classificacoes);
    }

    /**
     * Define um intervalo de períodos (substitui uma lista de períodos ou os últimos N definidos antes).
     *
     * @param de período inicial (por exemplo, {@code "201201"})
     * @param ate período final (por exemplo, {@code "201212"})
     * @return uma nova consulta com o intervalo definido
     * @throws IllegalArgumentException quando algum extremo não tem o formato esperado (4 a 6 dígitos)
     * @since 30/11/2026
     */
    public ConsultaDados intervaloDePeriodos(String de, String ate) {
        exigirPeriodo(de);
        exigirPeriodo(ate);
        return new ConsultaDados(
                this.agregado,
                this.variaveis,
                List.of(),
                de.strip(),
                ate.strip(),
                null,
                this.variaveisPadrao,
                this.localidades,
                this.classificacoes);
    }

    /**
     * Consulta os {@code n} períodos mais recentes publicados — o {@code /periodos/-n} do SIDRA, em que um
     * valor negativo pede os últimos resultados.
     *
     * <p>Substitui uma lista de períodos ou um intervalo definidos antes (e é substituído por eles): os
     * três modos de recorte de período são mutuamente exclusivos, e a última chamada vence.</p>
     *
     * @param n quantidade de períodos mais recentes (deve ser positivo; por exemplo, {@code 6})
     * @return uma nova consulta com os últimos {@code n} períodos
     * @throws IllegalArgumentException quando {@code n} não é positivo
     * @since 04/12/2026
     */
    public ConsultaDados ultimosPeriodos(int n) {
        if (n <= 0) {
            throw new IllegalArgumentException("n deve ser positivo; recebido: " + n + ".");
        }
        return new ConsultaDados(
                this.agregado,
                this.variaveis,
                List.of(),
                null,
                null,
                n,
                this.variaveisPadrao,
                this.localidades,
                this.classificacoes);
    }

    /**
     * Acrescenta um nível territorial inteiro (todas as localidades do nível, por exemplo {@code "N1"}
     * para o Brasil ou {@code "N3"} para as UFs).
     *
     * @param nivel código do nível (por exemplo, {@code "N1"})
     * @return uma nova consulta com o nível acrescentado
     * @throws IllegalArgumentException quando {@code nivel} não é alfanumérico
     * @since 30/11/2026
     */
    public ConsultaDados nivel(String nivel) {
        exigirNivel(nivel);
        return comLocalidade(nivel.strip());
    }

    /**
     * Acrescenta localidades específicas de um nível (por exemplo, {@code localidades("N6", 3550308)}).
     *
     * @param nivel código do nível (por exemplo, {@code "N6"})
     * @param codigos códigos das localidades do nível (ao menos um)
     * @return uma nova consulta com as localidades acrescentadas
     * @throws IllegalArgumentException quando {@code nivel} não é alfanumérico, {@code codigos} é vazio ou
     *     algum código não é positivo
     * @since 30/11/2026
     */
    public ConsultaDados localidades(String nivel, int... codigos) {
        exigirNivel(nivel);
        if (codigos.length == 0) {
            throw new IllegalArgumentException("informe ao menos um código de localidade (ou use nivel()).");
        }
        List<String> lista = new ArrayList<>();
        for (int codigo : codigos) {
            exigirPositivo(codigo, "código de localidade");
            lista.add(String.valueOf(codigo));
        }
        return comLocalidade(nivel.strip() + "[" + String.join(",", lista) + "]");
    }

    /**
     * Acrescenta localidades de um nível recortadas pelo <strong>contexto</strong> de um nível superior — por
     * exemplo, {@code localidadesNoContexto("N6", "N3", 35)} traz os municípios (N6) do estado de São Paulo
     * (N3 35), e {@code localidadesNoContexto("N6", "N3", 33, 35)} os de mais de uma UF.
     *
     * <p>Corresponde à sintaxe {@code N6[N3[33,35]]} do SIDRA. Para combinar contextos de níveis diferentes —
     * por exemplo, municípios de uma UF <em>e</em> de uma grande região — encadeie a chamada: a SDK junta os
     * recortes com {@code |}, que o IBGE trata como união, equivalente à forma {@code N6[N3[35],N2[1]]}.</p>
     *
     * @param nivelAlvo nível das localidades desejadas (por exemplo, {@code "N6"} para municípios)
     * @param nivelContexto nível superior que delimita o contexto (por exemplo, {@code "N3"} para UF)
     * @param codigosContexto códigos das localidades do nível de contexto (ao menos um; por exemplo,
     *     {@code 35})
     * @return uma nova consulta com o recorte contextual acrescentado
     * @throws IllegalArgumentException quando algum nível não é alfanumérico, {@code codigosContexto} é vazio
     *     ou algum código não é positivo
     * @since 04/12/2026
     */
    public ConsultaDados localidadesNoContexto(String nivelAlvo, String nivelContexto, int... codigosContexto) {
        exigirNivel(nivelAlvo);
        exigirNivel(nivelContexto);
        if (codigosContexto.length == 0) {
            throw new IllegalArgumentException(
                    "informe ao menos um código do nível de contexto (" + nivelContexto + ").");
        }
        List<String> lista = new ArrayList<>();
        for (int codigo : codigosContexto) {
            exigirPositivo(codigo, "código de localidade");
            lista.add(String.valueOf(codigo));
        }
        return comLocalidade(nivelAlvo.strip() + "[" + nivelContexto.strip() + "[" + String.join(",", lista) + "]]");
    }

    /**
     * Acrescenta um recorte por classificação. Sem categorias, usa todas ({@code [all]}).
     *
     * @param classificacao código da classificação (por exemplo, {@code 315})
     * @param categorias códigos das categorias (por exemplo, {@code 7169}); vazio = todas
     * @return uma nova consulta com a classificação acrescentada
     * @throws IllegalArgumentException quando {@code classificacao} ou alguma categoria não é positiva
     * @since 30/11/2026
     */
    public ConsultaDados classificacao(int classificacao, int... categorias) {
        exigirPositivo(classificacao, "classificação");
        String selecao;
        if (categorias.length == 0) {
            selecao = "all";
        } else {
            List<String> lista = new ArrayList<>();
            for (int categoria : categorias) {
                exigirPositivo(categoria, "categoria");
                lista.add(String.valueOf(categoria));
            }
            selecao = String.join(",", lista);
        }
        List<String> novas = new ArrayList<>(this.classificacoes);
        novas.add(classificacao + "[" + selecao + "]");
        return new ConsultaDados(
                this.agregado,
                this.variaveis,
                this.periodos,
                this.intervaloDe,
                this.intervaloAte,
                this.ultimosN,
                this.variaveisPadrao,
                this.localidades,
                List.copyOf(novas));
    }

    private ConsultaDados comLocalidade(String localidade) {
        List<String> novas = new ArrayList<>(this.localidades);
        novas.add(localidade);
        return new ConsultaDados(
                this.agregado,
                this.variaveis,
                this.periodos,
                this.intervaloDe,
                this.intervaloAte,
                this.ultimosN,
                this.variaveisPadrao,
                List.copyOf(novas),
                this.classificacoes);
    }

    int agregado() {
        return this.agregado;
    }

    /**
     * Monta o sufixo de caminho após o agregado: {@code /periodos/.../variaveis/...} (ou só
     * {@code /variaveis/...} quando não há períodos). Os separadores de lista vão percent-codificados,
     * pois o pipe cru é ilegal em caminho de URI.
     */
    String caminhoSuffix() {
        StringBuilder sufixo = new StringBuilder();
        if (this.ultimosN != null) {
            sufixo.append("/periodos/-").append(this.ultimosN);
        } else if (this.intervaloDe != null) {
            sufixo.append("/periodos/").append(this.intervaloDe).append('-').append(this.intervaloAte);
        } else if (!this.periodos.isEmpty()) {
            sufixo.append("/periodos/").append(String.join(SEPARADOR_CAMINHO, this.periodos));
        }
        sufixo.append("/variaveis/");
        if (!this.variaveis.isEmpty()) {
            sufixo.append(this.variaveis.stream().map(String::valueOf).collect(Collectors.joining(SEPARADOR_CAMINHO)));
        } else {
            sufixo.append(this.variaveisPadrao ? "allxp" : "all");
        }
        return sufixo.toString();
    }

    /**
     * Valor do parâmetro {@code localidades} (níveis e recortes juntos por {@code |}), ou {@code null}
     * quando nenhum foi informado.
     */
    String localidadesParam() {
        return this.localidades.isEmpty() ? null : String.join("|", this.localidades);
    }

    /**
     * Valor do parâmetro {@code classificacao}, ou {@code null} quando nenhuma foi informada.
     */
    String classificacaoParam() {
        return this.classificacoes.isEmpty() ? null : String.join("|", this.classificacoes);
    }

    private static void exigirPositivo(int valor, String nome) {
        if (valor <= 0) {
            throw new IllegalArgumentException("O código de " + nome + " deve ser positivo; recebido: " + valor + ".");
        }
    }

    private static void exigirPeriodo(String periodo) {
        if (periodo == null || !PERIODO.matcher(periodo.strip()).matches()) {
            throw new IllegalArgumentException("período deve ter de 4 a 6 dígitos; recebido: " + periodo + ".");
        }
    }

    private static void exigirNivel(String nivel) {
        if (nivel == null || !NIVEL.matcher(nivel.strip()).matches()) {
            throw new IllegalArgumentException(
                    "nível deve ser alfanumérico (por exemplo, \"N6\"); recebido: " + nivel + ".");
        }
    }
}
