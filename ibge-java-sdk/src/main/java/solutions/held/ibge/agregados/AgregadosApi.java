package solutions.held.ibge.agregados;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import solutions.held.ibge.internal.HttpTransport;
import solutions.held.ibge.internal.QueryParams;
import solutions.held.ibge.model.agregados.CategoriaSelecionada;
import solutions.held.ibge.model.agregados.LocalidadeAgregado;
import solutions.held.ibge.model.agregados.MetadadosAgregado;
import solutions.held.ibge.model.agregados.Observacao;
import solutions.held.ibge.model.agregados.PeriodoAgregado;
import solutions.held.ibge.model.agregados.PesquisaAgregados;
import solutions.held.ibge.model.agregados.Valor;

/**
 * Sub-API de Agregados (SIDRA) do IBGE: a estrutura dos agregados estatísticos.
 *
 * <p>
 *     Cobre a camada estrutural dos agregados do IBGE ({@code /api/v3/agregados}): o catálogo de
 *     agregados agrupados por pesquisa ({@link #listarAgregados()}), os metadados de um agregado
 *     ({@link #buscarMetadados(int)} — variáveis, classificações, periodicidade e níveis territoriais),
 *     os períodos de referência ({@link #listarPeriodos(int)}) e as localidades disponíveis por nível
 *     territorial ({@link #listarLocalidades(int, String)}). A consulta dos próprios dados (a série de
 *     valores) vem por {@link #listarObservacoes(ConsultaDados)} (retorno canônico, achatado e
 *     interpretado) e {@link #obterDadosFlat(ConsultaDados)} (visão tabular crua), com a consulta montada
 *     pela DSL {@link ConsultaDados}.
 * </p>
 *
 * <p>
 *     Peculiaridade da API de Agregados: um agregado inexistente <strong>não</strong> devolve vazio como
 *     em Localidades — o IBGE responde {@code HTTP 500} (um 500 determinístico para consultas inválidas),
 *     que a SDK propaga como {@link solutions.held.ibge.exception.IbgeServerException} após esgotar as tentativas
 *     limitadas de GET (um 500 também pode ser transitório, daí a repetição). Por isso os
 *     métodos validam localmente que o código do agregado é positivo (lançando
 *     {@link IllegalArgumentException} antes da chamada), evitando esse 500. Já um nível territorial
 *     inexistente em {@link #listarLocalidades(int, String)} devolve lista vazia, sem erro.
 * </p>
 *
 * <p>
 *     Limite de volume: a consulta de dados ({@link #listarObservacoes(ConsultaDados)} e
 *     {@link #obterDadosFlat(ConsultaDados)}) é limitada pelo IBGE a <strong>100.000 valores</strong> por
 *     requisição. Acima disso o SIDRA responde o mesmo {@code HTTP 500} genérico (propagado como
 *     {@link solutions.held.ibge.exception.IbgeServerException}), sem mensagem específica; reduza o recorte
 *     (menos localidades, períodos, variáveis ou categorias) para voltar ao limite.
 * </p>
 *
 * <p>É imutável, sem estado e segura para uso concorrente. Obtenha-a por {@link
 * solutions.held.ibge.IbgeClient#agregados()}.</p>
 *
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public final class AgregadosApi {

    private static final String CAMINHO = "/api/v3/agregados";

    private final HttpTransport transporte;
    private final String urlBase;

    /**
     * Cria a sub-API de Agregados.
     *
     * @param transporte transporte HTTP compartilhado pela SDK
     * @param urlBase endereço base do serviço do IBGE (sem barra final)
     * @since 29/11/2026
     */
    public AgregadosApi(HttpTransport transporte, String urlBase) {
        this.transporte = transporte;
        this.urlBase = urlBase;
    }

    /**
     * Lista o catálogo completo de agregados, agrupados por pesquisa.
     *
     * @return a lista imutável de pesquisas, cada uma com seus agregados
     * @since 29/11/2026
     */
    public List<PesquisaAgregados> listarAgregados() {
        return this.listarAgregados(FiltroAgregados.criar());
    }

    /**
     * Lista o catálogo de agregados restrito pelo {@link FiltroAgregados filtro} informado (período,
     * assunto, classificação, periodicidade e/ou nível geográfico).
     *
     * <p>Os filtros são aplicados pelo IBGE como parâmetros de query de {@code /agregados}; um filtro vazio
     * ({@link FiltroAgregados#criar()}) devolve o catálogo completo, como {@link #listarAgregados()}.</p>
     *
     * @param filtro filtro do catálogo (nunca nulo; use {@link FiltroAgregados#criar()} para não filtrar)
     * @return a lista imutável de pesquisas do recorte, cada uma com seus agregados
     * @throws NullPointerException quando {@code filtro} é nulo
     * @since 04/12/2026
     */
    public List<PesquisaAgregados> listarAgregados(FiltroAgregados filtro) {
        Objects.requireNonNull(filtro, "filtro não pode ser nulo.");
        QueryParams parametros = new QueryParams()
                .adicionar("periodo", filtro.periodo())
                .adicionar("assunto", filtro.assunto())
                .adicionar("classificacao", filtro.classificacao())
                .adicionar("periodicidade", filtro.periodicidade())
                .adicionar("nivel", filtro.nivel());
        StringBuilder url = new StringBuilder(this.urlBase).append(CAMINHO);
        if (!parametros.vazio()) {
            url.append('?').append(parametros.paraQueryString());
        }
        return this.transporte.obterLista(url.toString(), PesquisaAgregados.class);
    }

    /**
     * Busca os metadados de um agregado: variáveis, classificações, periodicidade e níveis territoriais.
     *
     * <p>Diferentemente dos recursos de Localidades, um agregado inexistente não devolve vazio: o IBGE
     * responde {@code HTTP 500}, propagado como {@link solutions.held.ibge.exception.IbgeServerException}.
     * O {@link Optional} vazio só ocorreria para um corpo de resposta vazio.</p>
     *
     * @param agregado código numérico do agregado (por exemplo, {@code 1419})
     * @return os metadados do agregado
     * @throws IllegalArgumentException quando {@code agregado} não é positivo
     * @since 29/11/2026
     */
    public Optional<MetadadosAgregado> buscarMetadados(int agregado) {
        this.exigirAgregadoPositivo(agregado);
        return this.transporte.obterObjeto(
                this.urlBase + CAMINHO + "/" + agregado + "/metadados", MetadadosAgregado.class);
    }

    /**
     * Lista os períodos de referência disponíveis para um agregado.
     *
     * @param agregado código numérico do agregado
     * @return a lista imutável de períodos, na ordem devolvida pelo IBGE (tipicamente crescente)
     * @throws IllegalArgumentException quando {@code agregado} não é positivo
     * @since 29/11/2026
     */
    public List<PeriodoAgregado> listarPeriodos(int agregado) {
        this.exigirAgregadoPositivo(agregado);
        return this.transporte.obterLista(this.urlBase + CAMINHO + "/" + agregado + "/periodos", PeriodoAgregado.class);
    }

    /**
     * Lista as localidades disponíveis para um agregado em um dado nível territorial.
     *
     * <p>Os códigos de nível válidos para o agregado vêm de
     * {@link MetadadosAgregado#nivelTerritorial()} (por exemplo, {@code "N1"} para o Brasil, {@code "N3"}
     * para as UFs, {@code "N6"} para os municípios). Um nível inexistente devolve lista vazia, sem erro.</p>
     *
     * @param agregado código numérico do agregado
     * @param nivel código do nível territorial (por exemplo, {@code "N3"}); apenas letras e dígitos
     * @return a lista imutável de localidades do nível, vazia quando o nível não se aplica
     * @throws IllegalArgumentException quando {@code agregado} não é positivo ou {@code nivel} é em branco
     *     ou contém caracteres fora de letras e dígitos
     * @throws NullPointerException quando {@code nivel} é nulo
     * @since 29/11/2026
     */
    public List<LocalidadeAgregado> listarLocalidades(int agregado, String nivel) {
        this.exigirAgregadoPositivo(agregado);
        return this.transporte.obterLista(
                this.urlBase + CAMINHO + "/" + agregado + "/localidades/" + exigirNivelLocalidade(nivel),
                LocalidadeAgregado.class);
    }

    /**
     * Lista as localidades disponíveis para um agregado em <strong>vários</strong> níveis territoriais de
     * uma só vez — por exemplo, regiões metropolitanas e municípios:
     * {@code listarLocalidades(1705, "N7", "N6")}. Os níveis vão juntos no caminho, separados por
     * {@code |} (o IBGE devolve as localidades de todos eles).
     *
     * @param agregado código numérico do agregado
     * @param nivel o primeiro nível territorial (por exemplo, {@code "N7"}); apenas letras e dígitos
     * @param maisNiveis os demais níveis (por exemplo, {@code "N6"}); cada um apenas letras e dígitos
     * @return a lista imutável de localidades dos níveis, vazia quando nenhum se aplica
     * @throws IllegalArgumentException quando {@code agregado} não é positivo ou algum nível é em branco ou
     *     contém caracteres fora de letras e dígitos
     * @throws NullPointerException quando algum nível é nulo
     * @since 04/12/2026
     */
    public List<LocalidadeAgregado> listarLocalidades(int agregado, String nivel, String... maisNiveis) {
        this.exigirAgregadoPositivo(agregado);
        List<String> niveis = new ArrayList<>();
        niveis.add(exigirNivelLocalidade(nivel));
        for (String outro : maisNiveis) {
            niveis.add(exigirNivelLocalidade(outro));
        }
        return this.transporte.obterLista(
                this.urlBase + CAMINHO + "/" + agregado + "/localidades/" + String.join("%7C", niveis),
                LocalidadeAgregado.class);
    }

    /**
     * Consulta a série de dados de um agregado e devolve as observações já achatadas e interpretadas.
     *
     * <p>Retorno canônico do endpoint de dados: a estrutura aninhada do SIDRA (variável &rarr; resultados
     * &rarr; séries &rarr; mapa período&rarr;valor) vira uma lista plana de {@link Observacao}, uma por
     * célula, com o {@link Valor} já interpretado (número ou ausência; o sentinela {@code "-"} vira zero
     * absoluto). A consulta (variáveis, períodos, localidades e classificações) é montada com
     * {@link ConsultaDados}.</p>
     *
     * @param consulta a consulta de dados (ao menos uma localidade)
     * @return a lista imutável de observações, vazia quando não há dados
     * @throws NullPointerException quando {@code consulta} é nula
     * @throws IllegalArgumentException quando nenhuma localidade foi informada
     * @throws solutions.held.ibge.exception.IbgeServerException quando a consulta é inválida para o
     *     agregado ou excede o limite de 100.000 valores (o SIDRA responde {@code HTTP 500}, por exemplo
     *     para um nível que o agregado não publica)
     * @since 30/11/2026
     */
    public List<Observacao> listarObservacoes(ConsultaDados consulta) {
        return achatar(this.transporte.obterLista(this.montarUrlDados(consulta, null), VariavelDadosWire.class));
    }

    /**
     * Consulta a série de dados na visão tabular {@code flat} do SIDRA (escape hatch cru).
     *
     * <p>Devolve a lista de linhas tal como o IBGE as serializa: o <strong>primeiro</strong> elemento é o
     * cabeçalho (código da coluna &rarr; rótulo) e os demais são as linhas de dados (código da coluna
     * &rarr; valor, incluindo {@code "V"} para o valor). É útil para exportação tabular direta; para uso
     * tipado, prefira {@link #listarObservacoes(ConsultaDados)}.</p>
     *
     * <p>A visão {@code OLAP} do SIDRA não é exposta à parte: ela carrega a mesma informação da visão
     * padrão com as chaves renomeadas, e {@link #listarObservacoes(ConsultaDados)} já a entrega tipada.</p>
     *
     * @param consulta a consulta de dados (ao menos uma localidade)
     * @return a lista externa imutável (cabeçalho seguido das linhas), vazia quando não há dados; cada
     *     linha é um mapa mutável, por ser um escape hatch cru
     * @throws NullPointerException quando {@code consulta} é nula
     * @throws IllegalArgumentException quando nenhuma localidade foi informada
     * @since 30/11/2026
     */
    public List<Map<String, Object>> obterDadosFlat(ConsultaDados consulta) {
        return this.transporte.obterListaDeMapas(this.montarUrlDados(consulta, "flat"));
    }

    private String montarUrlDados(ConsultaDados consulta, String view) {
        Objects.requireNonNull(consulta, "consulta não pode ser nula.");
        String localidades = consulta.localidadesParam();
        if (localidades == null) {
            throw new IllegalArgumentException(
                    "informe ao menos uma localidade (nivel/localidades) — o SIDRA exige o parâmetro localidades.");
        }
        StringBuilder url = new StringBuilder(this.urlBase)
                .append(CAMINHO)
                .append('/')
                .append(consulta.agregado())
                .append(consulta.caminhoSuffix());
        QueryParams parametros = new QueryParams()
                .adicionar("localidades", localidades)
                .adicionar("classificacao", consulta.classificacaoParam())
                .adicionar("view", view);
        if (!parametros.vazio()) {
            url.append('?').append(parametros.paraQueryString());
        }
        return url.toString();
    }

    private static List<Observacao> achatar(List<VariavelDadosWire> variaveis) {
        List<Observacao> observacoes = new ArrayList<>();
        for (VariavelDadosWire variavel : variaveis) {
            for (VariavelDadosWire.ResultadoWire resultado : nvl(variavel.resultados())) {
                List<CategoriaSelecionada> categorias = categoriasDe(resultado);
                for (VariavelDadosWire.SerieWire serie : nvl(resultado.series())) {
                    for (Map.Entry<String, String> ponto : nvl(serie.serie()).entrySet()) {
                        observacoes.add(new Observacao(
                                variavel.id(),
                                variavel.variavel(),
                                variavel.unidade(),
                                categorias,
                                serie.localidade(),
                                ponto.getKey(),
                                valorDe(ponto.getValue())));
                    }
                }
            }
        }
        return List.copyOf(observacoes);
    }

    private static List<CategoriaSelecionada> categoriasDe(VariavelDadosWire.ResultadoWire resultado) {
        List<CategoriaSelecionada> categorias = new ArrayList<>();
        for (VariavelDadosWire.ClassificacaoWire classificacao : nvl(resultado.classificacoes())) {
            for (Map.Entry<String, String> categoria :
                    nvl(classificacao.categoria()).entrySet()) {
                categorias.add(new CategoriaSelecionada(
                        classificacao.id(),
                        classificacao.nome(),
                        interpretarCodigo(categoria.getKey()),
                        categoria.getValue()));
            }
        }
        return categorias;
    }

    private static Valor valorDe(String bruto) {
        // Uma célula com valor JSON null (anomalia — o SIDRA usa sentinelas de texto) degrada para uma
        // ausência (DESCONHECIDO), em vez de derrubar o achatamento inteiro.
        return Valor.de(bruto == null ? "" : bruto);
    }

    private static int interpretarCodigo(String codigo) {
        try {
            return Integer.parseInt(codigo.strip());
        } catch (NumberFormatException e) {
            // Os códigos de categoria do SIDRA são numéricos; um não-numérico é inesperado, mas não deve
            // derrubar a consulta inteira.
            return 0;
        }
    }

    private static <T> List<T> nvl(List<T> lista) {
        return lista == null ? List.of() : lista;
    }

    private static <K, V> Map<K, V> nvl(Map<K, V> mapa) {
        return mapa == null ? Map.of() : mapa;
    }

    private static String exigirNivelLocalidade(String nivel) {
        Objects.requireNonNull(nivel, "nivel não pode ser nulo.");
        String normalizado = nivel.strip();
        if (normalizado.isEmpty()) {
            throw new IllegalArgumentException("nivel não pode ser em branco.");
        }
        // Os códigos de nível são alfanuméricos ("N1", "N6"…); rejeitar o resto evita que uma barra ou
        // "../" no valor redirecione a requisição para outra rota.
        if (!normalizado.matches("[A-Za-z0-9]+")) {
            throw new IllegalArgumentException("nivel deve conter apenas letras e dígitos; recebido: " + nivel + ".");
        }
        return normalizado;
    }

    private void exigirAgregadoPositivo(int agregado) {
        if (agregado <= 0) {
            throw new IllegalArgumentException("O código do agregado deve ser positivo; recebido: " + agregado + ".");
        }
    }
}
