package solutions.held.ibge.model.cnae;

import java.util.List;

/**
 * Grupo da CNAE — o terceiro nível da hierarquia, dentro de uma {@link Divisao}.
 *
 * <p>O identificador tem três dígitos (por exemplo, {@code "011"}). A divisão aninhada embute, por sua
 * vez, a sua seção. Quando o grupo aparece aninhado em um nível inferior, {@link #observacoes()} fica
 * vazia.</p>
 *
 * @param id identificador do grupo (três dígitos, por exemplo {@code "011"})
 * @param descricao descrição do grupo
 * @param divisao a divisão a que o grupo pertence (que embute a sua seção)
 * @param observacoes notas explicativas do grupo; nunca nula (vazia quando o grupo vem aninhado)
 * @author Guilherme A. Held
 * @since 04/12/2026
 */
public record Grupo(String id, String descricao, Divisao divisao, List<String> observacoes) {

    /**
     * Protege a lista de observações: copia-a de forma imutável, tratando {@code null} como lista vazia.
     */
    public Grupo {
        observacoes = observacoes == null ? List.of() : List.copyOf(observacoes);
    }
}
