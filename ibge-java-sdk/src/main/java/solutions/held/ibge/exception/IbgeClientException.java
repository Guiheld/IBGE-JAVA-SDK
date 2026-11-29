package solutions.held.ibge.exception;

import java.io.Serial;

/**
 * Exceção para respostas de erro de cliente (HTTP 4xx) das APIs do IBGE.
 *
 * <p>
 *     Indica que a requisição foi rejeitada por conta dos parâmetros enviados (por exemplo, rota
 *     inexistente ou parâmetro inválido). Não é recuperável por nova tentativa automática. A condição
 *     específica de limite de requisições é sinalizada pela subclasse {@link IbgeRateLimitException}.
 * </p>
 *
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public class IbgeClientException extends IbgeApiException {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Cria a exceção de erro de cliente.
     *
     * @param mensagem descrição do erro ocorrido
     * @param codigoStatus código de status HTTP retornado pela API
     * @param corpoResposta corpo bruto da resposta, possivelmente {@code null}
     * @param erro erro já interpretado, possivelmente {@code null}
     * @since 29/11/2026
     */
    public IbgeClientException(String mensagem, Integer codigoStatus, String corpoResposta, ErroIbge erro) {
        super(mensagem, codigoStatus, corpoResposta, erro);
    }
}
