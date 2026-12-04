package solutions.held.ibge.model.pesquisas;

import java.util.List;

/**
 * Fontes de um {@link Indicador}, agrupadas por período.
 *
 * <p>Alguns indicadores trazem, além das notas, as fontes dos dados — agrupadas por período, no mesmo
 * formato de {@link NotaIndicador}, mas sob a chave {@code fontes}.</p>
 *
 * @param periodo o código do período a que as fontes se referem
 * @param fontes as fontes do período; nunca nula
 * @author Guilherme A. Held
 * @since 04/12/2026
 */
public record FonteIndicador(String periodo, List<String> fontes) {

    /**
     * Protege a lista de fontes: copia-a de forma imutável, tratando {@code null} como lista vazia.
     */
    public FonteIndicador {
        fontes = fontes == null ? List.of() : List.copyOf(fontes);
    }
}
