package solutions.held.ibge.model.agregados;

/**
 * Categoria de uma classificação de agregado (por exemplo, "Índice geral", "Alimentação e bebidas").
 *
 * @param id código numérico da categoria
 * @param nome nome da categoria
 * @param unidade unidade de medida da categoria; frequentemente nula
 * @param nivel nível hierárquico da categoria dentro da classificação: a raiz é {@code 0} e cresce a cada
 *     nível descendente; {@code -1} indica classificação plana (sem hierarquia)
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public record Categoria(int id, String nome, String unidade, int nivel) {}
