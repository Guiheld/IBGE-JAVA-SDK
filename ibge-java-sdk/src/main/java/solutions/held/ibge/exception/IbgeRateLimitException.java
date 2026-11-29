package solutions.held.ibge.exception;

import java.io.Serial;
import java.time.Duration;
import java.util.Optional;

/**
 * Exceção lançada quando a API sinaliza excesso de requisições (HTTP 429).
 *
 * <p>
 *     Estende {@link IbgeClientException} por tratar-se de um erro de cliente, mas é tratada de forma
 *     específica pela política de novas tentativas: quando o servidor informa o cabeçalho
 *     {@code Retry-After}, o tempo sugerido fica disponível em {@link #tempoEsperaSugerido()}. Capture
 *     esta exceção <em>antes</em> de {@link IbgeClientException} quando quiser tratá-la à parte.
 * </p>
 *
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public class IbgeRateLimitException extends IbgeClientException {

    @Serial
    private static final long serialVersionUID = 1L;

    private final transient Duration tempoEsperaSugerido;

    /**
     * Cria a exceção de limite de requisições.
     *
     * @param mensagem descrição do erro ocorrido
     * @param codigoStatus código de status HTTP retornado pela API
     * @param corpoResposta corpo bruto da resposta, possivelmente {@code null}
     * @param tempoEsperaSugerido tempo de espera sugerido pelo servidor, possivelmente {@code null}
     * @since 29/11/2026
     */
    public IbgeRateLimitException(
            String mensagem, Integer codigoStatus, String corpoResposta, Duration tempoEsperaSugerido) {
        super(mensagem, codigoStatus, corpoResposta, null);
        this.tempoEsperaSugerido = tempoEsperaSugerido;
    }

    /**
     * Devolve o tempo de espera sugerido pelo servidor, quando informado.
     *
     * @return o tempo de espera sugerido, ou vazio quando não informado
     * @since 29/11/2026
     */
    public Optional<Duration> tempoEsperaSugerido() {
        return Optional.ofNullable(this.tempoEsperaSugerido);
    }
}
