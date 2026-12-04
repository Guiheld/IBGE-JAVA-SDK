package solutions.held.ibge.model.cnae;

import java.util.List;

/**
 * Divisão da CNAE — o segundo nível da hierarquia, dentro de uma {@link Secao}.
 *
 * <p>O identificador tem dois dígitos (por exemplo, {@code "01"}). Quando a divisão aparece aninhada em um
 * nível inferior, só {@link #id()} e {@link #descricao()} (e a seção) vêm preenchidos, e
 * {@link #observacoes()} fica vazia.</p>
 *
 * @param id identificador da divisão (dois dígitos, por exemplo {@code "01"})
 * @param descricao descrição da divisão
 * @param secao a seção a que a divisão pertence
 * @param observacoes notas explicativas da divisão; nunca nula (vazia quando a divisão vem aninhada)
 * @author Guilherme A. Held
 * @since 04/12/2026
 */
public record Divisao(String id, String descricao, Secao secao, List<String> observacoes) {

    /**
     * Protege a lista de observações: copia-a de forma imutável, tratando {@code null} como lista vazia.
     */
    public Divisao {
        observacoes = observacoes == null ? List.of() : List.copyOf(observacoes);
    }
}
