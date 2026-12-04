package solutions.held.ibge.model.cnae;

import java.util.List;

/**
 * Seção da CNAE (Classificação Nacional de Atividades Econômicas) — o nível mais alto da hierarquia.
 *
 * <p>O identificador é uma letra (por exemplo, {@code "A"} para agricultura). Quando a seção aparece
 * aninhada em um nível inferior (divisão, grupo…), só {@link #id()} e {@link #descricao()} vêm
 * preenchidos, e {@link #observacoes()} fica vazia.</p>
 *
 * @param id identificador da seção (uma letra, por exemplo {@code "A"})
 * @param descricao descrição da seção
 * @param observacoes notas explicativas da seção; nunca nula (vazia quando a seção vem aninhada)
 * @author Guilherme A. Held
 * @since 04/12/2026
 */
public record Secao(String id, String descricao, List<String> observacoes) {

    /**
     * Protege a lista de observações: copia-a de forma imutável, tratando {@code null} como lista vazia.
     */
    public Secao {
        observacoes = observacoes == null ? List.of() : List.copyOf(observacoes);
    }
}
