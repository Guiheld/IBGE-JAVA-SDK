package solutions.held.ibge.model.pesquisas;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * A colocação de uma localidade no {@link RankingPesquisa ranking} de um indicador.
 *
 * <p>Cada colocação traz a {@link #posicao() posição geral} — sequencial, {@code 1, 2, 3, …} — e o
 * {@link #ranking() ranking} propriamente dito, que <strong>compartilha</strong> o mesmo número entre
 * localidades empatadas: por exemplo, três localidades de mesmo valor têm {@code ranking} 3, embora ocupem
 * as posições 3, 4 e 5. O {@link #valor() valor} é textual, preservando os sentinais do IBGE
 * ({@code "-"}, {@code "..."}, {@code "X"}).</p>
 *
 * @param posicao a posição geral da localidade (sequencial), da chave {@code "#"} do fio
 * @param ranking a posição considerando empates — localidades empatadas compartilham o número
 * @param localidade o código da localidade
 * @param valor o resultado da localidade, textual
 * @author Guilherme A. Held
 * @since 04/12/2026
 */
public record ColocacaoRanking(
        @JsonProperty("#") int posicao,
        int ranking,
        String localidade,
        @JsonProperty("res") String valor) {}
