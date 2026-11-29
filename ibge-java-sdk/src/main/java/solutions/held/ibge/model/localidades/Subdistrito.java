package solutions.held.ibge.model.localidades;

/**
 * Subdistrito, conforme a API de Localidades do IBGE.
 *
 * <p>É o eco fiel do recurso {@code /localidades/subdistritos} — o nível mais fino da divisão
 * territorial —, trazendo aninhado o distrito a que pertence (e, por meio dele, o município e a
 * hierarquia regional). O identificador tem onze dígitos, por isso é um {@link Long}.</p>
 *
 * @param id código numérico do subdistrito no IBGE (onze dígitos)
 * @param nome nome do subdistrito
 * @param distrito distrito a que o subdistrito pertence
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public record Subdistrito(Long id, String nome, Distrito distrito) {}
