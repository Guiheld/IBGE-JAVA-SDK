package solutions.held.ibge.model.localidades;

/**
 * Região do mundo (continente) na classificação de países do IBGE — por exemplo, "América", "África",
 * "Ásia".
 *
 * <p>É o nível geográfico mais alto da classificação mundial; aparece aninhada dentro de
 * {@link SubRegiaoPais}. Seu identificador traz apenas o código {@code M49}.</p>
 *
 * @param id identificador (apenas M49)
 * @param nome nome da região do mundo
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public record RegiaoPais(IdentificadorPais id, String nome) {}
