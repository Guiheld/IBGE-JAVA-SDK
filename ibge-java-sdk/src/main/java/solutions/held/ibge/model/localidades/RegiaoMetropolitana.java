package solutions.held.ibge.model.localidades;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Unidade regional metropolitana do IBGE: regiões metropolitanas e as demais figuras afins que o mesmo
 * recurso {@code /regioes-metropolitanas} agrupa — RIDEs (regiões integradas de desenvolvimento),
 * colares e entornos metropolitanos, aglomerações urbanas instituídas por lei etc. Todas compartilham
 * esta mesma forma; o tipo específico, quando importa, aparece no {@code nome}.
 *
 * <p>Pertence a uma única {@link Estado unidade da federação} (chave JSON {@code UF}, em maiúsculas).
 * Pode se dividir em {@link SubRegiaoMetropolitana sub-regiões} (chave {@code sub-regioes-metropolitanas})
 * e lista os {@link MunicipioResumo municípios} que a compõem. Pode ser listada por recorte de UF via
 * {@code listarRegioesMetropolitanas(Escopo.uf(...))}.</p>
 *
 * @param id código da unidade regional (uma cadeia de dígitos com zeros à esquerda, por exemplo
 *     {@code "00101"})
 * @param nome nome da unidade regional
 * @param uf unidade da federação a que pertence
 * @param subRegioesMetropolitanas sub-regiões internas (imutável e nunca nula; vazia quando não há)
 * @param municipios municípios que a compõem (imutável e nunca nula)
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public record RegiaoMetropolitana(
        String id,
        String nome,
        @JsonProperty("UF") Estado uf,
        @JsonProperty("sub-regioes-metropolitanas") List<SubRegiaoMetropolitana> subRegioesMetropolitanas,
        List<MunicipioResumo> municipios) {

    /**
     * Normaliza as listas: nulas viram vazias, e o conteúdo é copiado para listas imutáveis.
     *
     * @since 29/11/2026
     */
    public RegiaoMetropolitana {
        subRegioesMetropolitanas = subRegioesMetropolitanas == null ? List.of() : List.copyOf(subRegioesMetropolitanas);
        municipios = municipios == null ? List.of() : List.copyOf(municipios);
    }
}
