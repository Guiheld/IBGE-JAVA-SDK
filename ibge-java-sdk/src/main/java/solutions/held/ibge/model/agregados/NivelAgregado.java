package solutions.held.ibge.model.agregados;

/**
 * Nível territorial de uma localidade de agregado (por exemplo, {@code N1} / Brasil, {@code N3} / Unidade
 * da Federação, {@code N6} / Município).
 *
 * @param id código do nível (por exemplo, {@code "N6"})
 * @param nome nome do nível (por exemplo, {@code "Município"})
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public record NivelAgregado(String id, String nome) {}
