package solutions.held.ibge.model.localidades;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Identificador composto de um país na API de Localidades do IBGE.
 *
 * <p>O IBGE publica, para cada país, o código numérico <strong>M49</strong> da ONU e os códigos
 * <strong>ISO 3166-1</strong> alfa-2 e alfa-3. Os níveis geográficos mundiais (região, sub-região,
 * região intermediária) trazem apenas o {@code M49}; nesses casos {@code isoAlpha2} e {@code isoAlpha3}
 * vêm nulos.</p>
 *
 * @param m49 código numérico M49 da ONU
 * @param isoAlpha2 código ISO 3166-1 alfa-2 (duas letras), ou nulo
 * @param isoAlpha3 código ISO 3166-1 alfa-3 (três letras), ou nulo
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public record IdentificadorPais(
        @JsonProperty("M49") Integer m49,
        @JsonProperty("ISO-ALPHA-2") String isoAlpha2,
        @JsonProperty("ISO-ALPHA-3") String isoAlpha3) {}
