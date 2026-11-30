package solutions.held.ibge.model.nomes;

/**
 * Posição de um nome no ranking dos mais frequentes.
 *
 * <p>Resultado de {@link solutions.held.ibge.nomes.NomesApi#listarRanking()} (e variantes): o IBGE devolve
 * os 20 nomes mais frequentes do recorte (Brasil ou localidade, década e sexo, conforme a consulta), já em
 * ordem de {@link #ranking()} crescente (1 é o mais frequente).</p>
 *
 * @param nome o nome, normalizado pela API (maiúsculas, sem acentos)
 * @param frequencia a quantidade de registros do nome no recorte
 * @param ranking a posição no ranking (1 é o mais frequente)
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public record RankingNome(String nome, long frequencia, int ranking) {}
