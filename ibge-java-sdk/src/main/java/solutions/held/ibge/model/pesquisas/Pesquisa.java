package solutions.held.ibge.model.pesquisas;

import java.util.List;

/**
 * Uma pesquisa do IBGE (por exemplo, a MUNIC — Perfil dos Municípios Brasileiros).
 *
 * <p>Resultado de {@link solutions.held.ibge.pesquisas.PesquisasApi#listarPesquisas()} e
 * {@link solutions.held.ibge.pesquisas.PesquisasApi#buscarPesquisa(int)}. Traz os {@link #periodos()} de
 * referência embutidos; os indicadores e os resultados são consultados por período.</p>
 *
 * @param id código numérico da pesquisa (por exemplo, {@code 1})
 * @param nome nome da pesquisa
 * @param descricao descrição da pesquisa
 * @param contexto contexto da pesquisa (código textual)
 * @param observacao observação da pesquisa
 * @param periodos os períodos de referência da pesquisa; nunca nulo
 * @author Guilherme A. Held
 * @since 04/12/2026
 */
public record Pesquisa(
        int id, String nome, String descricao, String contexto, String observacao, List<PeriodoPesquisa> periodos) {

    /**
     * Protege a lista de períodos: copia-a de forma imutável, tratando {@code null} como lista vazia.
     */
    public Pesquisa {
        periodos = periodos == null ? List.of() : List.copyOf(periodos);
    }
}
