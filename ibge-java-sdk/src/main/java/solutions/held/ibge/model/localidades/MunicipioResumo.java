package solutions.held.ibge.model.localidades;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Município em forma resumida, como aparece listado dentro de uma {@link RegiaoMetropolitana}, de uma
 * {@link SubRegiaoMetropolitana} ou de uma {@link AglomeracaoUrbana}.
 *
 * <p>É deliberadamente mais enxuto que o {@link Municipio} do recurso {@code /municipios}: traz sempre
 * o código e o nome, e a unidade da federação ({@code UF}) apenas quando o IBGE a inclui — nas
 * aglomerações urbanas ela vem preenchida; nas regiões metropolitanas e suas sub-regiões vem nula.</p>
 *
 * @param id código do município
 * @param nome nome do município
 * @param uf unidade da federação do município, ou nula quando o IBGE não a inclui
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public record MunicipioResumo(
        Long id, String nome, @JsonProperty("UF") Estado uf) {}
