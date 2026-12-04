package solutions.held.ibge.model.pesquisas;

import java.util.List;

/**
 * Um indicador de uma pesquisa, nó de uma árvore hierárquica.
 *
 * <p>Resultado de
 * {@link solutions.held.ibge.pesquisas.PesquisasApi#listarIndicadores(int, String)}: a resposta é a raiz
 * de uma árvore — cada indicador pode ter {@link #children()} (sub-indicadores). A {@link #posicao()} dá a
 * numeração hierárquica (por exemplo, {@code "1"}, {@code "1.1"}); a {@link #classe()} é nula nos nós
 * agrupadores e preenchida nas folhas (tipo do indicador). O {@link #id()} é o que se passa a
 * {@link solutions.held.ibge.pesquisas.PesquisasApi#consultarResultados(int, String, int, String, int...)}
 * para obter os valores.</p>
 *
 * @param id código numérico do indicador
 * @param posicao numeração hierárquica (por exemplo, {@code "1.1"})
 * @param indicador descrição do indicador
 * @param classe classe/tipo do indicador; {@code null} nos nós agrupadores
 * @param unidade unidade de medida do indicador; {@code null} quando o indicador não tem unidade
 * @param children os sub-indicadores; nunca nulo (vazio nas folhas)
 * @param nota notas do indicador, agrupadas por período; nunca nula
 * @param fonte fontes do indicador, agrupadas por período; nunca nula
 * @author Guilherme A. Held
 * @since 04/12/2026
 */
public record Indicador(
        int id,
        String posicao,
        String indicador,
        String classe,
        UnidadeIndicador unidade,
        List<Indicador> children,
        List<NotaIndicador> nota,
        List<FonteIndicador> fonte) {

    /**
     * Protege as listas: copia-as de forma imutável, tratando {@code null} como lista vazia.
     */
    public Indicador {
        children = children == null ? List.of() : List.copyOf(children);
        nota = nota == null ? List.of() : List.copyOf(nota);
        fonte = fonte == null ? List.of() : List.copyOf(fonte);
    }
}
