package solutions.held.ibge.model.pesquisas;

import java.util.List;

/**
 * Notas de um {@link Indicador}, agrupadas por período.
 *
 * <p>No campo {@code nota} de um indicador, o IBGE agrupa as notas por período de referência — cada
 * entrada traz o período e as suas notas.</p>
 *
 * @param periodo o código do período a que as notas se referem (por exemplo, {@code "2017"})
 * @param notas as notas do período; nunca nula
 * @author Guilherme A. Held
 * @since 04/12/2026
 */
public record NotaIndicador(String periodo, List<String> notas) {

    /**
     * Protege a lista de notas: copia-a de forma imutável, tratando {@code null} como lista vazia.
     */
    public NotaIndicador {
        notas = notas == null ? List.of() : List.copyOf(notas);
    }
}
