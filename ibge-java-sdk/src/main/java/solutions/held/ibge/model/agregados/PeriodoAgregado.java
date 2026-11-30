package solutions.held.ibge.model.agregados;

import java.util.List;

/**
 * Período de referência disponível para um agregado.
 *
 * <p>O identificador codifica o período conforme a periodicidade do agregado (por exemplo,
 * {@code "201201"} para janeiro de 2012, em um agregado mensal; {@code "2012"} em um anual). Os
 * {@code literals} trazem rótulos legíveis do mesmo período, e {@code modificacao} indica a data da
 * última atualização do dado (no formato {@code dd/MM/aaaa}).</p>
 *
 * @param id código do período (por exemplo, {@code "201201"})
 * @param literals rótulos legíveis do período; nunca nulo
 * @param modificacao data da última modificação, como texto {@code dd/MM/aaaa}
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public record PeriodoAgregado(String id, List<String> literals, String modificacao) {

    /**
     * Protege a lista de rótulos: copia-a de forma imutável, tratando {@code null} como lista vazia.
     */
    public PeriodoAgregado {
        literals = literals == null ? List.of() : List.copyOf(literals);
    }
}
