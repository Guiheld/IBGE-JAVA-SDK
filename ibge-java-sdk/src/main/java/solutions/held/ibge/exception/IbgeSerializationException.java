package solutions.held.ibge.exception;

import java.io.Serial;

/**
 * Exceção lançada quando ocorre falha ao interpretar a resposta das APIs do IBGE.
 *
 * <p>
 *     Normalmente indica que o corpo recebido não correspondeu ao modelo esperado — ou que a resposta
 *     veio num formato diferente de JSON (por exemplo, uma página de bloqueio HTML), ainda que com
 *     código de sucesso. Preserva a causa original para diagnóstico. Relate se alguma tipagem não
 *     estiver de acordo!
 * </p>
 *
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public class IbgeSerializationException extends IbgeException {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Cria a exceção de interpretação com uma mensagem descritiva.
     *
     * @param mensagem descrição do erro ocorrido
     * @since 29/11/2026
     */
    public IbgeSerializationException(String mensagem) {
        super(mensagem);
    }

    /**
     * Cria a exceção de interpretação com uma mensagem descritiva e a causa original.
     *
     * @param mensagem descrição do erro ocorrido
     * @param causa exceção que originou esta falha
     * @since 29/11/2026
     */
    public IbgeSerializationException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
