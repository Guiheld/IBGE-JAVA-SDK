/**
 * Modelos da API de Agregados (SIDRA) do IBGE.
 *
 * <p>Reúne os <em>records</em> que ecoam a estrutura dos agregados estatísticos: o catálogo
 * ({@link solutions.held.ibge.model.agregados.PesquisaAgregados} /
 * {@link solutions.held.ibge.model.agregados.AgregadoResumo}), os metadados de um agregado
 * ({@link solutions.held.ibge.model.agregados.MetadadosAgregado} com periodicidade, níveis
 * territoriais, variáveis e classificações), os períodos
 * ({@link solutions.held.ibge.model.agregados.PeriodoAgregado}) e as localidades por nível
 * ({@link solutions.held.ibge.model.agregados.LocalidadeAgregado}).</p>
 *
 * <p>Reúne também os modelos da série de dados: a observação achatada
 * ({@link solutions.held.ibge.model.agregados.Observacao}), o valor interpretado com o seu estado
 * ({@link solutions.held.ibge.model.agregados.Valor} / {@link solutions.held.ibge.model.agregados.EstadoValor}
 * — o sentinela {@code "-"} é zero absoluto, não ausência) e a categoria que situa a observação
 * ({@link solutions.held.ibge.model.agregados.CategoriaSelecionada}).</p>
 *
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
package solutions.held.ibge.model.agregados;
