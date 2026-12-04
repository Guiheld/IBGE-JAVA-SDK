package solutions.held.ibge.pesquisas;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import solutions.held.ibge.model.pesquisas.ResultadoLocalidade;

/**
 * Representação de fio (interna) do endpoint de resultados: o IBGE embrulha os resultados por localidade
 * num envelope por indicador (`[{id, res:[...]}]`). Como a SDK consulta um indicador por vez, ela achata
 * para a lista de {@link ResultadoLocalidade}.
 *
 * @param id código do indicador consultado
 * @param resultados os resultados por localidade
 * @author Guilherme A. Held
 * @since 04/12/2026
 */
record ResultadoIndicadorWire(int id, @JsonProperty("res") List<ResultadoLocalidade> resultados) {

    ResultadoIndicadorWire {
        resultados = resultados == null ? List.of() : List.copyOf(resultados);
    }
}
