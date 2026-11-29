package solutions.held.ibge.model.localidades;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * País na API de Localidades do IBGE, com sua classificação geográfica mundial.
 *
 * <p>Chama-se {@code PaisLocalidade} para não colidir com um futuro modelo da API de Países (dedicada,
 * com perfil e indicadores). Aqui há apenas a classificação: o identificador composto
 * ({@link IdentificadorPais} — M49 + ISO), o nome e a hierarquia mundial — {@link SubRegiaoPais} (sob a
 * chave {@code sub-regiao}) e {@link RegiaoPais} aninhada nela, mais a {@link RegiaoIntermediariaPais}
 * opcional (sob a chave {@code regiao-intermediaria}, nula em parte dos países).</p>
 *
 * <p>A API aceita a busca por caminho apenas pelo código {@code M49} numérico; os códigos ISO vêm no
 * identificador, mas não funcionam como segmento de caminho.</p>
 *
 * @param id identificador composto (M49 + ISO alfa-2 e alfa-3)
 * @param nome nome do país em português
 * @param regiaoIntermediaria região intermediária do mundo, ou nula quando não se aplica
 * @param subRegiao sub-região do mundo a que o país pertence
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public record PaisLocalidade(
        IdentificadorPais id,
        String nome,
        @JsonProperty("regiao-intermediaria") RegiaoIntermediariaPais regiaoIntermediaria,
        @JsonProperty("sub-regiao") SubRegiaoPais subRegiao) {}
