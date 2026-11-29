package solutions.held.ibge.model.localidades;

import java.util.List;

/**
 * Aglomeração urbana na API de Localidades do IBGE (recurso {@code /aglomeracoes-urbanas}).
 *
 * <p>Diferente da {@link RegiaoMetropolitana}, não traz uma UF no topo: cada {@link MunicipioResumo
 * município} da lista carrega a sua própria unidade da federação. O recurso não aceita recorte por UF
 * (só listagem completa e busca por identificador).</p>
 *
 * @param id código da aglomeração (uma cadeia de dígitos com zeros à esquerda, por exemplo
 *     {@code "00301"})
 * @param nome nome da aglomeração urbana
 * @param municipios municípios que a compõem, cada um com a sua UF (imutável e nunca nula)
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public record AglomeracaoUrbana(String id, String nome, List<MunicipioResumo> municipios) {

    /**
     * Normaliza a lista de municípios: nula vira vazia, e o conteúdo é copiado para uma lista imutável.
     *
     * @since 29/11/2026
     */
    public AglomeracaoUrbana {
        municipios = municipios == null ? List.of() : List.copyOf(municipios);
    }
}
