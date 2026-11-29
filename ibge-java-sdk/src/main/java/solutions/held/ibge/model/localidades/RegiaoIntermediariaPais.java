package solutions.held.ibge.model.localidades;

/**
 * Região intermediária do mundo na classificação de países do IBGE — por exemplo, "América do sul" ou
 * "África central".
 *
 * <p>É um agrupamento opcional (presente em parte dos países) exposto sob a chave
 * {@code regiao-intermediaria} de {@link PaisLocalidade}; quando ausente, o componente correspondente é
 * nulo. Seu identificador traz apenas o código {@code M49}.</p>
 *
 * @param id identificador (apenas M49)
 * @param nome nome da região intermediária do mundo
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public record RegiaoIntermediariaPais(IdentificadorPais id, String nome) {}
