package solutions.held.ibge.model.nomes;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Sexo, como identificador tipado para filtrar as consultas de Nomes.
 *
 * <p>Corresponde ao código de sexo da API de Nomes do IBGE ({@code "M"} / {@code "F"}). Usá-lo como enum
 * evita dois erros comuns: enviar um valor fora do vocabulário (que o IBGE simplesmente ignora, devolvendo
 * o resultado sem filtro) e, sobretudo, <strong>deduzir o sexo do eco da resposta</strong> — o IBGE às
 * vezes devolve {@code "sexo": null} mesmo quando o filtro foi aplicado (por exemplo, combinado com
 * {@code decada} e {@code localidade}). O sexo de uma consulta é, portanto, o que você pediu, não o que a
 * resposta ecoa.</p>
 *
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public enum Sexo {

    /** Masculino (código {@code "M"} na API). */
    @JsonProperty("M")
    MASCULINO("M"),

    /** Feminino (código {@code "F"} na API). */
    @JsonProperty("F")
    FEMININO("F");

    private final String codigo;

    Sexo(String codigo) {
        this.codigo = codigo;
    }

    /**
     * Devolve o código de sexo usado pela API do IBGE ({@code "M"} ou {@code "F"}).
     *
     * @return o código do sexo
     * @since 29/11/2026
     */
    public String codigo() {
        return this.codigo;
    }
}
