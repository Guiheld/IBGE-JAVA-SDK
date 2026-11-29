/**
 * Suporte de testes: anotações e condições que materializam os diferenciais de teste da SDK.
 *
 * <p>Reúne o teste contra o endpoint real ({@link solutions.held.ibge.suporte.RequerIbge}) com
 * <em>health-check</em> tolerante a indisponibilidade
 * ({@link solutions.held.ibge.suporte.IbgeDisponivelCondition}) e o catálogo de cobertura de rotas
 * ({@link solutions.held.ibge.suporte.RotaIbge} e {@link solutions.held.ibge.suporte.CobreRota}).</p>
 *
 * @author Guilherme A. Held
 * @since 28/11/2026
 */
package solutions.held.ibge.suporte;
