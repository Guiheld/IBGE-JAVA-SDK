/**
 * Modelos da sub-API de Metadados do IBGE.
 *
 * <p>Reúne os registros imutáveis da base de metadados das pesquisas (operações estatísticas): a pesquisa
 * do catálogo ({@link solutions.held.ibge.model.metadados.PesquisaMetadado}), um período pesquisado
 * ({@link solutions.held.ibge.model.metadados.PeriodoMetadado}) e os metadados completos de uma pesquisa
 * num período ({@link solutions.held.ibge.model.metadados.Metadado}), com a sua classificação temática
 * ({@link solutions.held.ibge.model.metadados.ClassificacaoTematica}) e as suas ocorrências
 * ({@link solutions.held.ibge.model.metadados.OcorrenciaPesquisa}), estas detalhando a metodologia da
 * operação, com itens nomeados bilíngues ({@link solutions.held.ibge.model.metadados.ItemMetadado},
 * {@link solutions.held.ibge.model.metadados.InstrumentoColeta}).</p>
 *
 * @author Guilherme A. Held
 * @since 11/12/2026
 */
package solutions.held.ibge.model.metadados;
