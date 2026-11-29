package solutions.held.ibge.internal;

import java.time.Duration;

/**
 * Costura de teste para a espera entre tentativas do transporte.
 *
 * <p>
 *     Abstrai a pausa do backoff para que os testes possam torná-la instantânea e observável, sem
 *     esperas reais. Em produção, {@link #padrao()} delega a {@link Thread#sleep(long)}. É de uso
 *     interno da SDK.
 * </p>
 *
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
@FunctionalInterface
interface Pausador {

    /**
     * Pausa a thread corrente pela duração informada.
     *
     * @param duracao duração da pausa
     * @throws InterruptedException se a thread for interrompida durante a pausa
     * @since 29/11/2026
     */
    void dormir(Duration duracao) throws InterruptedException;

    /**
     * Devolve o pausador padrão, baseado em {@link Thread#sleep(long)}.
     *
     * @return o pausador padrão
     * @since 29/11/2026
     */
    static Pausador padrao() {
        return duracao -> Thread.sleep(Math.max(0L, duracao.toMillis()));
    }
}
