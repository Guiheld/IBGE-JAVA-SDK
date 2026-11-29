package solutions.held.ibge.model.localidades;

/**
 * Distrito, conforme a API de Localidades do IBGE.
 *
 * <p>É o eco fiel do recurso {@code /localidades/distritos}, trazendo aninhado o município a que
 * pertence (e, por meio dele, toda a hierarquia regional).</p>
 *
 * @param id código numérico do distrito no IBGE (nove dígitos)
 * @param nome nome do distrito
 * @param municipio município a que o distrito pertence
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public record Distrito(Long id, String nome, Municipio municipio) {}
