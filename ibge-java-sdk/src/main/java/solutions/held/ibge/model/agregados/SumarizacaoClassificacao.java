package solutions.held.ibge.model.agregados;

import java.util.List;

/**
 * Regra de sumarização de uma classificação: se a classificação é sumarizável e as categorias excetuadas.
 *
 * @param status {@code true} quando a classificação admite sumarização (totalização)
 * @param excecao códigos das categorias excetuadas da sumarização; nunca nulo
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public record SumarizacaoClassificacao(boolean status, List<Integer> excecao) {

    /**
     * Protege a lista de exceções: copia-a de forma imutável, tratando {@code null} como lista vazia.
     */
    public SumarizacaoClassificacao {
        excecao = excecao == null ? List.of() : List.copyOf(excecao);
    }
}
