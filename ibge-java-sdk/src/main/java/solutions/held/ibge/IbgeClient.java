package solutions.held.ibge;

import solutions.held.ibge.internal.HttpTransport;
import solutions.held.ibge.localidades.LocalidadesApi;

/**
 * Ponto de entrada da SDK de dados públicos do IBGE.
 *
 * <p>
 *     Reúne as sub-APIs do IBGE — neste ciclo, Localidades ({@link #localidades()}) — e será ampliada
 *     a cada etapa. É imutável e segura para uso concorrente, compartilhando internamente um único
 *     transporte HTTP (e, com ele, um único limitador de vazão por host). Crie com {@link #criar()}
 *     para usar a configuração padrão ou com {@link #comConfig(IbgeClientConfig)} para personalizá-la.
 * </p>
 *
 * <pre>{@code
 * IbgeClient ibge = IbgeClient.criar();
 * ibge.localidades().listarRegioes().forEach(System.out::println);
 * ibge.localidades().buscarEstado(Uf.SP).ifPresent(System.out::println);
 * }</pre>
 *
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public final class IbgeClient {

    private final IbgeClientConfig config;
    private final LocalidadesApi localidades;

    private IbgeClient(IbgeClientConfig config) {
        this.config = config;
        HttpTransport transporte = new HttpTransport(config);
        this.localidades = new LocalidadesApi(transporte, config.urlBase());
    }

    /**
     * Cria um cliente com a configuração padrão.
     *
     * @return um novo cliente
     * @since 29/11/2026
     */
    public static IbgeClient criar() {
        return new IbgeClient(IbgeClientConfig.padrao());
    }

    /**
     * Cria um cliente com a configuração informada.
     *
     * @param config configuração do cliente
     * @return um novo cliente
     * @since 29/11/2026
     */
    public static IbgeClient comConfig(IbgeClientConfig config) {
        return new IbgeClient(config);
    }

    /**
     * Devolve a sub-API de Localidades (divisão territorial do Brasil).
     *
     * @return a sub-API de Localidades
     * @since 29/11/2026
     */
    public LocalidadesApi localidades() {
        return this.localidades;
    }

    /**
     * Devolve a configuração em uso por este cliente.
     *
     * @return a configuração do cliente
     * @since 29/11/2026
     */
    public IbgeClientConfig config() {
        return this.config;
    }
}
