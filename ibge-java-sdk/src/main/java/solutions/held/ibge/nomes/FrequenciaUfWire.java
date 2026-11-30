package solutions.held.ibge.nomes;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Representação de fio (interna) da frequência por UF ({@code groupBy=UF}): o IBGE embrulha o detalhe
 * ({@code populacao}, {@code frequencia}, {@code proporcao}) numa lista {@code res} de um só elemento. A
 * SDK achata esse detalhe em
 * {@link solutions.held.ibge.model.nomes.FrequenciaNomeLocalidade}.
 *
 * @param localidade o código da localidade (UF)
 * @param detalhes a lista {@code res} (tipicamente de um elemento)
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
record FrequenciaUfWire(
        String localidade, @JsonProperty("res") List<Detalhe> detalhes) {

    /**
     * Detalhe de uma UF na frequência agrupada.
     *
     * @param populacao a população da localidade
     * @param frequencia a frequência do nome na localidade
     * @param proporcao a proporção por 100&nbsp;000 habitantes
     */
    record Detalhe(long populacao, long frequencia, double proporcao) {}
}
