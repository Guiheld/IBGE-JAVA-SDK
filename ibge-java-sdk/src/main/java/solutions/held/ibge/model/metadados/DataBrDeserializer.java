package solutions.held.ibge.model.metadados;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Desserializa as datas da base de metadados do IBGE, no formato brasileiro {@code dd/MM/yyyy}, em
 * {@link LocalDate}.
 *
 * <p>A API usa a string vazia para datas ausentes (por exemplo, a data de desativação de uma pesquisa
 * ainda ativa): nesse caso — e em qualquer valor em branco ou num formato não reconhecido — o resultado é
 * {@code null}, em vez de derrubar a desserialização inteira.</p>
 *
 * @author Guilherme A. Held
 * @since 11/12/2026
 */
final class DataBrDeserializer extends JsonDeserializer<LocalDate> {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/uuuu");

    @Override
    public LocalDate deserialize(JsonParser parser, DeserializationContext contexto) throws IOException {
        String texto = parser.getValueAsString();
        if (texto == null || texto.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(texto.strip(), FORMATO);
        } catch (DateTimeParseException naoReconhecida) {
            return null;
        }
    }
}
