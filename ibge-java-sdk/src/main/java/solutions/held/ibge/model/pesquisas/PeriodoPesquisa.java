package solutions.held.ibge.model.pesquisas;

import java.util.List;

/**
 * Período de referência de uma pesquisa do IBGE.
 *
 * <p>Os indicadores de uma pesquisa variam por período (mais precisamente, por {@link #versao()}): a
 * consulta de indicadores e de resultados exige um período específico. A {@link #publicacao()} é a data e
 * hora da publicação, como texto {@code dd/MM/aaaa HH:mm:ss}.</p>
 *
 * @param fonte as fontes do período; nunca nula
 * @param nota notas do período; nunca nula
 * @param periodo o código do período (por exemplo, {@code "2017"})
 * @param versao a versão do período (períodos com a mesma versão compartilham os mesmos indicadores)
 * @param publicacao data/hora da publicação, como texto
 * @author Guilherme A. Held
 * @since 04/12/2026
 */
public record PeriodoPesquisa(List<String> fonte, List<String> nota, String periodo, int versao, String publicacao) {

    /**
     * Protege as listas: copia-as de forma imutável, tratando {@code null} como lista vazia.
     */
    public PeriodoPesquisa {
        fonte = fonte == null ? List.of() : List.copyOf(fonte);
        nota = nota == null ? List.of() : List.copyOf(nota);
    }
}
