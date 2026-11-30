package solutions.held.ibge.model.agregados;

/**
 * Localidade disponível para um agregado, em um dado nível territorial.
 *
 * <p>É a localidade na ótica da API de Agregados (SIDRA): o identificador é textual (o código do IBGE
 * como cadeia, por exemplo {@code "3550308"} ou {@code "1"} para o Brasil), distinto dos modelos tipados
 * da sub-API de Localidades.</p>
 *
 * @param id código da localidade, como texto (por exemplo, {@code "3550308"})
 * @param nome nome da localidade
 * @param nivel nível territorial da localidade
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public record LocalidadeAgregado(String id, String nome, NivelAgregado nivel) {}
