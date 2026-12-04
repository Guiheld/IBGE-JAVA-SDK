package solutions.held.ibge.model.pesquisas;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * O resultado de um indicador de pesquisa em uma localidade, por período.
 *
 * <p>Resultado de
 * {@link solutions.held.ibge.pesquisas.PesquisasApi#consultarResultados(int, String, int, String, int...)}:
 * para cada localidade, o valor do indicador por período ({@link #valores()}) e a nota correspondente
 * ({@link #notas()}, que pode ter entradas nulas). Os valores são textuais — podem ser numéricos
 * ({@code "12.3"}) ou categóricos ({@code "Sim"}, {@code "Não"}).</p>
 *
 * @param localidade o código da localidade
 * @param valores mapa período&rarr;valor; nunca nulo, preserva a ordem
 * @param notas mapa período&rarr;nota (valores podem ser nulos); nunca nulo, preserva a ordem
 * @author Guilherme A. Held
 * @since 04/12/2026
 */
public record ResultadoLocalidade(
        String localidade, @JsonProperty("res") Map<String, String> valores, Map<String, String> notas) {

    /**
     * Protege os mapas: copia-os de forma imutável preservando a ordem, tratando {@code null} como mapa
     * vazio. Usa {@link LinkedHashMap} (não {@link Map#copyOf}) porque {@code notas} pode ter valores
     * nulos.
     */
    public ResultadoLocalidade {
        valores = valores == null ? Map.of() : Collections.unmodifiableMap(new LinkedHashMap<>(valores));
        notas = notas == null ? Map.of() : Collections.unmodifiableMap(new LinkedHashMap<>(notas));
    }
}
