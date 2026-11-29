package solutions.held.ibge.model.localidades;

/**
 * Unidade da Federação (estado), conforme a API de Localidades do IBGE.
 *
 * <p>É o eco fiel do recurso {@code /localidades/estados}, com a região a que o estado pertence
 * aninhada. Para seleção tipada em requisições, veja o enum {@link Uf}.</p>
 *
 * @param id código numérico do estado no IBGE (por exemplo, {@code 35} para São Paulo)
 * @param sigla sigla da UF (por exemplo, {@code SP})
 * @param nome nome do estado
 * @param regiao região a que o estado pertence
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public record Estado(Integer id, String sigla, String nome, Regiao regiao) {}
