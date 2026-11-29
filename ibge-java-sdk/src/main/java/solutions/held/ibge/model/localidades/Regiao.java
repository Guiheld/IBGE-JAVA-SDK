package solutions.held.ibge.model.localidades;

/**
 * Macrorregião (grande região) do Brasil, conforme a API de Localidades do IBGE.
 *
 * <p>É o eco fiel do recurso {@code /localidades/regioes}. Para seleção tipada em requisições, veja o
 * enum {@link GrandeRegiao}.</p>
 *
 * @param id código numérico da região (de 1 a 5)
 * @param sigla sigla da região (por exemplo, {@code SE})
 * @param nome nome da região (por exemplo, {@code Sudeste})
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public record Regiao(Integer id, String sigla, String nome) {}
