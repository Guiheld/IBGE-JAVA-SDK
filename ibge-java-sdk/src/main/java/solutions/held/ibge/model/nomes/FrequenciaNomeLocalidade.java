package solutions.held.ibge.model.nomes;

/**
 * Frequência de um nome em uma localidade, com a proporção na população.
 *
 * <p>Resultado de {@link solutions.held.ibge.nomes.NomesApi#listarFrequenciasPorUf(String)}: para o nome
 * consultado, a quantidade de registros em cada UF e a proporção correspondente. A API devolve a lista já
 * ordenada pela proporção, em ordem decrescente.</p>
 *
 * @param localidade o código da localidade (código de UF, por exemplo {@code "33"} para o Rio de Janeiro)
 * @param populacao a população da localidade considerada no cálculo
 * @param frequencia a quantidade de registros do nome na localidade
 * @param proporcao a proporção do nome por 100&nbsp;000 habitantes da localidade
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public record FrequenciaNomeLocalidade(String localidade, long populacao, long frequencia, double proporcao) {}
