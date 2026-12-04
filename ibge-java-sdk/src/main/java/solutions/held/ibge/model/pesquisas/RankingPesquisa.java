package solutions.held.ibge.model.pesquisas;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * O ranking das localidades por um indicador de pesquisa, em um período.
 *
 * <p>Resultado de {@link solutions.held.ibge.pesquisas.PesquisasApi#consultarRanking(int, String, int)}: as
 * localidades ordenadas pelo valor do indicador ({@link #colocacoes()}), com a {@link #unidade() unidade de
 * medida} (quando houver) para interpretar os valores. Só faz sentido para indicadores numéricos ou
 * monetários (classes {@code "N"} ou {@code "$"}).</p>
 *
 * <p>O código do indicador chega como texto no fio e é coagido a {@code int}.</p>
 *
 * @param indicador o código do indicador ranqueado
 * @param periodo o período de referência
 * @param contexto o contexto territorial de onde vieram as localidades (por exemplo, {@code "BR"})
 * @param unidade a unidade de medida dos valores; pode ser nula
 * @param colocacoes as localidades ordenadas; nunca nula
 * @author Guilherme A. Held
 * @since 04/12/2026
 */
public record RankingPesquisa(
        int indicador,
        String periodo,
        String contexto,
        UnidadeIndicador unidade,
        @JsonProperty("res") List<ColocacaoRanking> colocacoes) {

    /**
     * Protege a lista de colocações: copia-a de forma imutável, tratando {@code null} como lista vazia.
     */
    public RankingPesquisa {
        colocacoes = colocacoes == null ? List.of() : List.copyOf(colocacoes);
    }
}
