package solutions.held.ibge.model.localidades;

import java.util.List;

/**
 * Região integrada de desenvolvimento (RIDE) na API de Localidades do IBGE (recurso
 * {@code /regioes-integradas-de-desenvolvimento}).
 *
 * <p>As RIDEs são regiões administrativas que reúnem municípios de mais de uma unidade da federação,
 * criadas por lei federal. Por isso, como nas {@link AglomeracaoUrbana aglomerações urbanas} — e ao
 * contrário das {@link RegiaoMetropolitana regiões metropolitanas} —, não há uma UF no topo: cada
 * {@link MunicipioResumo município} da lista carrega a sua própria unidade da federação.</p>
 *
 * <p>Este é o recurso <strong>dedicado</strong> às RIDEs; as mesmas unidades também constam, de forma
 * agregada junto das demais unidades regionais, no recurso {@code /regioes-metropolitanas}.</p>
 *
 * @param id código da RIDE (uma cadeia de dígitos com zeros à esquerda, por exemplo {@code "07801"})
 * @param nome nome da região integrada de desenvolvimento
 * @param municipios municípios que a compõem, cada um com a sua UF (imutável e nunca nula)
 * @author Guilherme A. Held
 * @since 04/12/2026
 */
public record RegiaoIntegradaDesenvolvimento(String id, String nome, List<MunicipioResumo> municipios) {

    /**
     * Normaliza a lista de municípios: nula vira vazia, e o conteúdo é copiado para uma lista imutável.
     *
     * @since 04/12/2026
     */
    public RegiaoIntegradaDesenvolvimento {
        municipios = municipios == null ? List.of() : List.copyOf(municipios);
    }
}
