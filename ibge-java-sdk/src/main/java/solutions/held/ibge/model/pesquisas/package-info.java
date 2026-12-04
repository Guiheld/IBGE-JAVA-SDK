/**
 * Modelos da sub-API de Pesquisas do IBGE.
 *
 * <p>Reúne os <em>records</em> imutáveis: a {@link solutions.held.ibge.model.pesquisas.Pesquisa} e os seus
 * {@link solutions.held.ibge.model.pesquisas.PeriodoPesquisa períodos}, a árvore de
 * {@link solutions.held.ibge.model.pesquisas.Indicador indicadores} (recursiva, por período — com a
 * {@link solutions.held.ibge.model.pesquisas.UnidadeIndicador unidade} de medida e, agrupadas por período,
 * as {@link solutions.held.ibge.model.pesquisas.NotaIndicador notas} e
 * {@link solutions.held.ibge.model.pesquisas.FonteIndicador fontes}), o
 * {@link solutions.held.ibge.model.pesquisas.ResultadoLocalidade resultado} de um indicador por localidade
 * e período e o {@link solutions.held.ibge.model.pesquisas.RankingPesquisa ranking} das localidades por um
 * indicador (com as suas {@link solutions.held.ibge.model.pesquisas.ColocacaoRanking colocações}).</p>
 *
 * @author Guilherme A. Held
 * @since 04/12/2026
 */
package solutions.held.ibge.model.pesquisas;
