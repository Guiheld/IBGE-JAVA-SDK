package solutions.held.ibge.model.nomes;

/**
 * Frequência de um nome em uma faixa (década) da série histórica.
 *
 * <p>É a quantidade de registros do nome cujo nascimento caiu no {@link Periodo} indicado, no recorte
 * (Brasil ou localidade, com ou sem filtro de sexo) da consulta.</p>
 *
 * @param periodo o intervalo da década
 * @param frequencia a quantidade de registros do nome no período
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public record FrequenciaPeriodo(Periodo periodo, long frequencia) {}
