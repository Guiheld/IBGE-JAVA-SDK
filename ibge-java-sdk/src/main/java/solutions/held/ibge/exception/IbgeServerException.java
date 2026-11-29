package solutions.held.ibge.exception;

import java.io.Serial;

/**
 * Exceção para respostas de erro de servidor (HTTP 5xx) das APIs do IBGE.
 *
 * <p>
 *     Indica uma falha do lado do servidor. É considerada recuperável pela política de novas
 *     tentativas da SDK, sendo lançada apenas após o esgotamento das tentativas configuradas. O IBGE
 *     costuma devolver {@code HTTP 500} também para combinações de parâmetros sem dados (não apenas
 *     para falhas reais do servidor), por isso a mensagem pode indicar uma consulta inválida.
 * </p>
 *
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public class IbgeServerException extends IbgeApiException {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Cria a exceção de erro de servidor.
     *
     * @param mensagem descrição do erro ocorrido
     * @param codigoStatus código de status HTTP retornado pela API
     * @param corpoResposta corpo bruto da resposta, possivelmente {@code null}
     * @param erro erro já interpretado, possivelmente {@code null}
     * @since 29/11/2026
     */
    public IbgeServerException(String mensagem, Integer codigoStatus, String corpoResposta, ErroIbge erro) {
        super(mensagem, codigoStatus, corpoResposta, erro);
    }
}
