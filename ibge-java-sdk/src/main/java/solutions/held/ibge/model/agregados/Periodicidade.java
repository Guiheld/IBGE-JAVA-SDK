package solutions.held.ibge.model.agregados;

/**
 * Periodicidade de um agregado: a frequência de divulgação e o intervalo coberto.
 *
 * <p>Os limites {@code inicio} e {@code fim} são codificados como o período (por exemplo, {@code 201201}
 * e {@code 201912} em um agregado mensal; {@code 2010} em um anual).</p>
 *
 * @param frequencia frequência de divulgação (por exemplo, {@code "mensal"}, {@code "anual"})
 * @param inicio primeiro período coberto
 * @param fim último período coberto
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public record Periodicidade(String frequencia, Integer inicio, Integer fim) {}
