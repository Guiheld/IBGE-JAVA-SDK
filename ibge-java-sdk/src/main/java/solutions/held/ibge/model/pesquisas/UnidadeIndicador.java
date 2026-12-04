package solutions.held.ibge.model.pesquisas;

/**
 * Unidade de medida de um {@link Indicador} (também presente num {@link RankingPesquisa}).
 *
 * <p>Presente nos indicadores que carregam valores numéricos (em muitas pesquisas, a maioria das folhas).
 * É indispensável para interpretar o número: um valor cru deve ser lido na unidade {@link #id()} (por
 * exemplo, {@code "pessoas"} ou {@code "%"}) e multiplicado por {@link #multiplicador()} (por exemplo,
 * {@code 1000}). A {@link #classe()} distingue a natureza da unidade: {@code "N"} (número), {@code "$"}
 * (moeda), {@code "P"} (proporção) ou {@code "G"} (genérica).</p>
 *
 * <p>Nas unidades proporcionais (classe {@code "P"}), o valor é lido como "{@link #id()} por
 * {@link #proporcao()} {@link #sufixo()}" — por exemplo, "50 nascimentos por 100000 habitantes";
 * {@link #proporcao()} e {@link #sufixo()} só são preenchidos nesse caso.</p>
 *
 * @param id rótulo da unidade (por exemplo, {@code "pessoas"}, {@code "%"})
 * @param classe classe da unidade ({@code "N"}, {@code "$"}, {@code "P"} ou {@code "G"})
 * @param multiplicador fator pelo qual multiplicar o valor cru (por exemplo, {@code 1000}); usado nas
 *     classes {@code "$"}, {@code "N"} e {@code "P"}
 * @param proporcao base da proporção (por exemplo, {@code 100000}); usada apenas na classe {@code "P"};
 *     pode ser nula
 * @param sufixo sufixo da unidade proporcional (por exemplo, {@code "habitantes"}); usado apenas na classe
 *     {@code "P"}; pode ser nulo
 * @author Guilherme A. Held
 * @since 04/12/2026
 */
public record UnidadeIndicador(String id, String classe, int multiplicador, Integer proporcao, String sufixo) {}
