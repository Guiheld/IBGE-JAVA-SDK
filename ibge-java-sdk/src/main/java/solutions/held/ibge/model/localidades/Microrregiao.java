package solutions.held.ibge.model.localidades;

/**
 * Microrregião geográfica, conforme a API de Localidades do IBGE.
 *
 * <p>É o eco fiel do recurso {@code /localidades/microrregioes}, trazendo aninhada a mesorregião (e,
 * dentro dela, a unidade da federação e a região).</p>
 *
 * @param id código numérico da microrregião
 * @param nome nome da microrregião
 * @param mesorregiao mesorregião a que a microrregião pertence
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public record Microrregiao(Integer id, String nome, Mesorregiao mesorregiao) {}
