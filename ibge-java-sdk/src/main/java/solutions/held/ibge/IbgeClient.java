package solutions.held.ibge;

import solutions.held.ibge.agregados.AgregadosApi;
import solutions.held.ibge.cnae.CnaeApi;
import solutions.held.ibge.internal.HttpTransport;
import solutions.held.ibge.localidades.LocalidadesApi;
import solutions.held.ibge.metadados.MetadadosApi;
import solutions.held.ibge.nomes.NomesApi;
import solutions.held.ibge.pesquisas.PesquisasApi;

/**
 * Ponto de entrada da SDK de dados públicos do IBGE.
 *
 * <p>
 *     Reúne as sub-APIs do IBGE — Localidades ({@link #localidades()}), Agregados/SIDRA
 *     ({@link #agregados()}), Nomes ({@link #nomes()}), CNAE ({@link #cnae()}), Pesquisas
 *     ({@link #pesquisas()}) e Metadados ({@link #metadados()}) — e será ampliada a cada etapa. É imutável e segura para uso concorrente,
 *     compartilhando internamente um único transporte HTTP (e, com ele, um único limitador de vazão por
 *     host). Crie com {@link #criar()} para usar a configuração padrão ou com
 *     {@link #comConfig(IbgeClientConfig)} para personalizá-la.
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
    private final AgregadosApi agregados;
    private final NomesApi nomes;
    private final CnaeApi cnae;
    private final PesquisasApi pesquisas;
    private final MetadadosApi metadados;

    private IbgeClient(IbgeClientConfig config) {
        this.config = config;
        HttpTransport transporte = new HttpTransport(config);
        this.localidades = new LocalidadesApi(transporte, config.urlBase());
        this.agregados = new AgregadosApi(transporte, config.urlBase());
        this.nomes = new NomesApi(transporte, config.urlBase());
        this.cnae = new CnaeApi(transporte, config.urlBase());
        this.pesquisas = new PesquisasApi(transporte, config.urlBase());
        this.metadados = new MetadadosApi(transporte, config.urlBase());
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
     * Devolve a sub-API de Agregados (SIDRA): a estrutura dos agregados estatísticos.
     *
     * @return a sub-API de Agregados
     * @since 29/11/2026
     */
    public AgregadosApi agregados() {
        return this.agregados;
    }

    /**
     * Devolve a sub-API de Nomes (Censo): frequência e ranking de prenomes no Brasil.
     *
     * @return a sub-API de Nomes
     * @since 29/11/2026
     */
    public NomesApi nomes() {
        return this.nomes;
    }

    /**
     * Devolve a sub-API de CNAE (Classificação Nacional de Atividades Econômicas).
     *
     * @return a sub-API de CNAE
     * @since 04/12/2026
     */
    public CnaeApi cnae() {
        return this.cnae;
    }

    /**
     * Devolve a sub-API de Pesquisas: catálogo, períodos, indicadores e resultados.
     *
     * @return a sub-API de Pesquisas
     * @since 04/12/2026
     */
    public PesquisasApi pesquisas() {
        return this.pesquisas;
    }

    /**
     * Devolve a sub-API de Metadados: a base de metadados das pesquisas (operações estatísticas).
     *
     * @return a sub-API de Metadados
     * @since 11/12/2026
     */
    public MetadadosApi metadados() {
        return this.metadados;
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
