package solutions.held.ibge.model.cnae;

import java.util.List;

/**
 * Classe da CNAE — o quarto nível da hierarquia, dentro de um {@link Grupo}.
 *
 * <p>O identificador tem cinco dígitos (por exemplo, {@code "01113"}). O grupo aninhado embute a sua
 * divisão e seção. Quando a classe aparece aninhada em uma subclasse, {@link #observacoes()} fica
 * vazia.</p>
 *
 * @param id identificador da classe (cinco dígitos, por exemplo {@code "01113"})
 * @param descricao descrição da classe
 * @param grupo o grupo a que a classe pertence (que embute divisão e seção)
 * @param observacoes notas explicativas da classe; nunca nula (vazia quando a classe vem aninhada)
 * @author Guilherme A. Held
 * @since 04/12/2026
 */
public record Classe(String id, String descricao, Grupo grupo, List<String> observacoes) {

    /**
     * Protege a lista de observações: copia-a de forma imutável, tratando {@code null} como lista vazia.
     */
    public Classe {
        observacoes = observacoes == null ? List.of() : List.copyOf(observacoes);
    }
}
