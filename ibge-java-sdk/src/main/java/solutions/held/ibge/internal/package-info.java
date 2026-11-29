/**
 * Infraestrutura interna da SDK do IBGE.
 *
 * <p>Reúne o transporte HTTP resiliente ({@link solutions.held.ibge.internal.HttpTransport}), o
 * limitador de vazão ({@link solutions.held.ibge.internal.Throttler}) e o construtor de query string
 * ({@link solutions.held.ibge.internal.QueryParams}). Estes tipos são detalhe de implementação e
 * <strong>não</strong> fazem parte do contrato público: podem mudar entre versões sem aviso.</p>
 *
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
package solutions.held.ibge.internal;
