package solutions.held.ibge.model.agregados;

import java.util.List;

/**
 * Variável de um agregado: a grandeza efetivamente medida (por exemplo, "IPCA - Variação mensal").
 *
 * @param id código numérico da variável
 * @param nome nome da variável
 * @param unidade unidade de medida (por exemplo, {@code "%"}); pode ser nula
 * @param sumarizacao dimensões pelas quais a variável pode ser sumarizada (por exemplo,
 *     {@code "nivelTerritorial"}); nunca nula
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public record Variavel(int id, String nome, String unidade, List<String> sumarizacao) {

    /**
     * Protege a lista de sumarização: copia-a de forma imutável, tratando {@code null} como lista vazia.
     */
    public Variavel {
        sumarizacao = sumarizacao == null ? List.of() : List.copyOf(sumarizacao);
    }
}
