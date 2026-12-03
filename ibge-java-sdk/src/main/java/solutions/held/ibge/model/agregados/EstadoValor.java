package solutions.held.ibge.model.agregados;

/**
 * Estado de um {@link Valor} observado, distinguindo um número de verdade das várias ausências que o IBGE
 * codifica por sentinelas de texto na série de dados.
 *
 * <p>O SIDRA não devolve apenas números: usa rótulos curtos para situações especiais. Tratá-los como
 * estados explícitos evita o erro clássico de somar um traço ({@code -}) como se fosse vazio, ou um vazio
 * ({@code ...}) como se fosse zero.</p>
 *
 * @author Guilherme A. Held
 * @since 30/11/2026
 */
public enum EstadoValor {

    /** Há um valor numérico. */
    PRESENTE,

    /** Zero absoluto (sentinela {@code "-"}): o fenômeno existe e vale zero — <strong>não</strong> é ausência. */
    ZERO_ABSOLUTO,

    /** Não se aplica (sentinela {@code ".."}): a medição não faz sentido para a célula. */
    NAO_APLICAVEL,

    /** Dado não disponível (sentinela {@code "..."}): ainda não divulgado ou inexistente para a célula. */
    INDISPONIVEL,

    /** Valor omitido para não identificar o informante (sentinela {@code "X"}): sigiloso. */
    SIGILOSO,

    /** Rótulo não reconhecido (a API introduziu uma notação nova): o texto bruto fica preservado. */
    DESCONHECIDO
}
