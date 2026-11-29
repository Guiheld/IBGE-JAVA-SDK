package solutions.held.ibge.model.localidades;

import java.util.List;

/**
 * Sub-região de uma {@link RegiaoMetropolitana}, quando a região metropolitana se divide internamente.
 *
 * <p>A maioria das regiões metropolitanas não tem sub-regiões (lista vazia); algumas, como a de
 * Sorocaba, são divididas em sub-regiões numeradas, cada uma com seus municípios.</p>
 *
 * @param id código da sub-região (uma cadeia de dígitos, por exemplo {@code "0530101"})
 * @param nome nome da sub-região
 * @param municipios municípios que compõem a sub-região (imutável e nunca nula)
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public record SubRegiaoMetropolitana(String id, String nome, List<MunicipioResumo> municipios) {

    /**
     * Normaliza a lista de municípios: nula vira vazia, e o conteúdo é copiado para uma lista imutável.
     *
     * @since 29/11/2026
     */
    public SubRegiaoMetropolitana {
        municipios = municipios == null ? List.of() : List.copyOf(municipios);
    }
}
