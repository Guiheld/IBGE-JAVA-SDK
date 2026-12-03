/**
 * Sub-API de Agregados (SIDRA) do IBGE.
 *
 * <p>Expõe a {@link solutions.held.ibge.agregados.AgregadosApi}, grupo de consultas aos agregados
 * estatísticos do IBGE: a estrutura (catálogo, metadados, períodos e localidades por nível) e a própria
 * série de dados — as observações canônicas ({@link solutions.held.ibge.model.agregados.Observacao} /
 * {@link solutions.held.ibge.model.agregados.Valor}) montadas pela DSL
 * {@link solutions.held.ibge.agregados.ConsultaDados}. Obtida por meio da fachada
 * {@link solutions.held.ibge.IbgeClient}.</p>
 *
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
package solutions.held.ibge.agregados;
