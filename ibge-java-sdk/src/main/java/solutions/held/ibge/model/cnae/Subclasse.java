package solutions.held.ibge.model.cnae;

import java.util.List;

/**
 * Subclasse da CNAE — o nível mais baixo (folha) da hierarquia, dentro de uma {@link Classe}.
 *
 * <p>O identificador tem sete dígitos (por exemplo, {@code "0111301"}). É o único nível que traz
 * {@link #atividades()} — a lista de atividades econômicas compreendidas pela subclasse. A classe aninhada
 * embute grupo, divisão e seção.</p>
 *
 * @param id identificador da subclasse (sete dígitos, por exemplo {@code "0111301"})
 * @param descricao descrição da subclasse
 * @param classe a classe a que a subclasse pertence (que embute grupo, divisão e seção)
 * @param atividades as atividades compreendidas pela subclasse; nunca nula
 * @param observacoes notas explicativas da subclasse; nunca nula
 * @author Guilherme A. Held
 * @since 04/12/2026
 */
public record Subclasse(String id, String descricao, Classe classe, List<String> atividades, List<String> observacoes) {

    /**
     * Protege as listas: copia-as de forma imutável, tratando {@code null} como lista vazia.
     */
    public Subclasse {
        atividades = atividades == null ? List.of() : List.copyOf(atividades);
        observacoes = observacoes == null ? List.of() : List.copyOf(observacoes);
    }
}
