package solutions.held.ibge.nomes;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import solutions.held.ibge.model.nomes.RankingNome;

/**
 * Representação de fio (interna) do ranking: o IBGE embrulha a lista de nomes num envelope com o eco do
 * recorte ({@code localidade}, {@code sexo}). A SDK devolve apenas a lista de {@link RankingNome}, pois o
 * eco é redundante com a consulta — e, no caso do {@code sexo}, por vezes incorreto.
 *
 * @param localidade eco da localidade do recorte
 * @param sexo eco do sexo do recorte
 * @param nomes os nomes ranqueados
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
record RankingWire(
        String localidade, String sexo, @JsonProperty("res") List<RankingNome> nomes) {}
