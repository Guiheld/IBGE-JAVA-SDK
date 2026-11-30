package solutions.held.ibge.model.agregados;

import java.util.List;

/**
 * Classificação de um agregado: uma dimensão de desagregação dos dados (por exemplo, "Geral, grupo,
 * subgrupo, item e subitem" do IPCA), com suas categorias.
 *
 * @param id código numérico da classificação
 * @param nome nome da classificação
 * @param sumarizacao regra de sumarização da classificação
 * @param categorias categorias que compõem a classificação; nunca nula
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public record Classificacao(int id, String nome, SumarizacaoClassificacao sumarizacao, List<Categoria> categorias) {

    /**
     * Protege a lista de categorias: copia-a de forma imutável, tratando {@code null} como lista vazia.
     */
    public Classificacao {
        categorias = categorias == null ? List.of() : List.copyOf(categorias);
    }
}
