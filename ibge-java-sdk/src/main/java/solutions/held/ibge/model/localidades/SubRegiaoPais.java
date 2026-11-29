package solutions.held.ibge.model.localidades;

/**
 * Sub-região do mundo na classificação de países do IBGE — por exemplo, "América Latina e Caribe" ou
 * "Europa meridional (Sul da Europa)".
 *
 * <p>Fica entre a {@link RegiaoPais} (continente) e o país, e aparece aninhada dentro de
 * {@link PaisLocalidade}. Seu identificador traz apenas o código {@code M49}.</p>
 *
 * @param id identificador (apenas M49)
 * @param nome nome da sub-região do mundo
 * @param regiao a região (continente) a que a sub-região pertence
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public record SubRegiaoPais(IdentificadorPais id, String nome, RegiaoPais regiao) {}
