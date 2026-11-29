/**
 * Hierarquia de exceções da SDK do IBGE.
 *
 * <p>Todas descendem de {@link solutions.held.ibge.exception.IbgeException}: as de resposta de erro da
 * API ({@link solutions.held.ibge.exception.IbgeApiException} e suas subclasses de cliente, servidor e
 * limite de requisições) carregam status HTTP e corpo; a de interpretação
 * ({@link solutions.held.ibge.exception.IbgeSerializationException}) sinaliza respostas fora do formato
 * esperado.</p>
 *
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
package solutions.held.ibge.exception;
