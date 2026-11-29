package solutions.held.ibge.internal;

import solutions.held.ibge.exception.IbgeException;

/**
 * Limitador de vazão (throttle) client-side das requisições às APIs do IBGE.
 *
 * <p>
 *     Garante um intervalo mínimo entre requisições consecutivas, derivado da vazão configurada em
 *     requisições por segundo. É de uso interno da SDK e seguro para uso concorrente. Uma vazão menor
 *     ou igual a zero desliga o limitador.
 * </p>
 *
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public final class Throttler {

    private final long intervaloNanos;
    private long proximoInstantePermitidoNanos;

    /**
     * Cria o limitador para a vazão informada.
     *
     * @param vazaoPorSegundo número máximo de requisições por segundo; {@code <= 0} desliga o limite
     * @since 29/11/2026
     */
    public Throttler(double vazaoPorSegundo) {
        this.intervaloNanos = vazaoPorSegundo <= 0 ? 0L : (long) (1_000_000_000.0 / vazaoPorSegundo);
        this.proximoInstantePermitidoNanos = System.nanoTime();
    }

    /**
     * Bloqueia a thread corrente, se necessário, até que uma nova requisição possa ser emitida sem
     * violar a vazão configurada.
     *
     * @since 29/11/2026
     */
    public synchronized void adquirir() {
        if (this.intervaloNanos == 0L) {
            return;
        }

        long agora = System.nanoTime();
        long esperaNanos = this.proximoInstantePermitidoNanos - agora;
        if (esperaNanos > 0) {
            try {
                Thread.sleep(esperaNanos / 1_000_000L, (int) (esperaNanos % 1_000_000L));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IbgeException("Espera por vazão de requisições ao IBGE interrompida.", e);
            }
        }
        this.proximoInstantePermitidoNanos = Math.max(agora, this.proximoInstantePermitidoNanos) + this.intervaloNanos;
    }
}
