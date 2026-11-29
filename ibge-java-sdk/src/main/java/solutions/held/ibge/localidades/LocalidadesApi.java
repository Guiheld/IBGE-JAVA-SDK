package solutions.held.ibge.localidades;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import solutions.held.ibge.internal.HttpTransport;
import solutions.held.ibge.model.localidades.Estado;
import solutions.held.ibge.model.localidades.GrandeRegiao;
import solutions.held.ibge.model.localidades.Mesorregiao;
import solutions.held.ibge.model.localidades.Microrregiao;
import solutions.held.ibge.model.localidades.Regiao;
import solutions.held.ibge.model.localidades.Uf;

/**
 * Sub-API de Localidades do IBGE: a divisão político-administrativa e geográfica do Brasil.
 *
 * <p>
 *     Neste ciclo cobre a hierarquia clássica — regiões, estados (UFs), mesorregiões e microrregiões.
 *     Cada recurso oferece a listagem completa ({@code listar...}) e a busca por identificador
 *     ({@code buscar...}). As buscas por identificador são tolerantes a uma peculiaridade da API: o
 *     IBGE devolve {@code HTTP 200} com um array vazio (não {@code 404}) quando o identificador não
 *     existe, o que esta sub-API traduz para um {@link Optional} vazio.
 * </p>
 *
 * <p>É imutável, sem estado e segura para uso concorrente. Obtenha-a por {@link
 * solutions.held.ibge.IbgeClient#localidades()}.</p>
 *
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public final class LocalidadesApi {

    private static final String CAMINHO = "/api/v1/localidades";

    private final HttpTransport transporte;
    private final String urlBase;

    /**
     * Cria a sub-API de Localidades.
     *
     * @param transporte transporte HTTP compartilhado pela SDK
     * @param urlBase endereço base do serviço do IBGE (sem barra final)
     * @since 29/11/2026
     */
    public LocalidadesApi(HttpTransport transporte, String urlBase) {
        this.transporte = transporte;
        this.urlBase = urlBase;
    }

    /**
     * Lista as cinco grandes regiões do Brasil.
     *
     * @return a lista imutável de regiões
     * @since 29/11/2026
     */
    public List<Regiao> listarRegioes() {
        return this.transporte.obterLista(this.urlBase + CAMINHO + "/regioes", Regiao.class);
    }

    /**
     * Busca uma região pelo código numérico do IBGE.
     *
     * @param id código da região (de 1 a 5)
     * @return a região, ou vazio quando não encontrada
     * @since 29/11/2026
     */
    public Optional<Regiao> buscarRegiao(int id) {
        return this.transporte.obterUnico(this.urlBase + CAMINHO + "/regioes/" + id, Regiao.class);
    }

    /**
     * Busca uma região a partir do identificador tipado.
     *
     * @param regiao a grande região desejada
     * @return a região, ou vazio quando não encontrada
     * @throws NullPointerException quando {@code regiao} é nula
     * @since 29/11/2026
     */
    public Optional<Regiao> buscarRegiao(GrandeRegiao regiao) {
        Objects.requireNonNull(regiao, "regiao não pode ser nula.");
        return this.buscarRegiao(regiao.codigo());
    }

    /**
     * Lista as 27 unidades da federação.
     *
     * @return a lista imutável de estados
     * @since 29/11/2026
     */
    public List<Estado> listarEstados() {
        return this.transporte.obterLista(this.urlBase + CAMINHO + "/estados", Estado.class);
    }

    /**
     * Busca um estado pelo código numérico do IBGE.
     *
     * @param id código do estado (por exemplo, {@code 35} para São Paulo)
     * @return o estado, ou vazio quando não encontrado
     * @since 29/11/2026
     */
    public Optional<Estado> buscarEstado(int id) {
        return this.transporte.obterUnico(this.urlBase + CAMINHO + "/estados/" + id, Estado.class);
    }

    /**
     * Busca um estado a partir do identificador tipado.
     *
     * @param uf a unidade da federação desejada
     * @return o estado, ou vazio quando não encontrado
     * @throws NullPointerException quando {@code uf} é nula
     * @since 29/11/2026
     */
    public Optional<Estado> buscarEstado(Uf uf) {
        Objects.requireNonNull(uf, "uf não pode ser nula.");
        return this.buscarEstado(uf.codigo());
    }

    /**
     * Busca um estado pela sigla da UF (por exemplo, {@code SP}).
     *
     * <p>A sigla é normalizada (sem espaços nas bordas, em maiúsculas). Uma sigla em branco ou que não
     * seja formada apenas por letras devolve vazio — em vez de colapsar para a listagem completa de
     * estados, que é o que o endpoint do IBGE faz quando o segmento de caminho fica vazio.</p>
     *
     * @param sigla sigla da UF; é normalizada para maiúsculas
     * @return o estado, ou vazio quando não encontrado ou quando a sigla é em branco/inválida
     * @throws NullPointerException quando {@code sigla} é nula
     * @since 29/11/2026
     */
    public Optional<Estado> buscarEstadoPorSigla(String sigla) {
        Objects.requireNonNull(sigla, "sigla não pode ser nula.");
        String normalizada = sigla.strip().toUpperCase(Locale.ROOT);
        if (!normalizada.matches("[A-Z]+")) {
            return Optional.empty();
        }
        return this.transporte.obterUnico(this.urlBase + CAMINHO + "/estados/" + normalizada, Estado.class);
    }

    /**
     * Lista todas as mesorregiões do Brasil.
     *
     * @return a lista imutável de mesorregiões
     * @since 29/11/2026
     */
    public List<Mesorregiao> listarMesorregioes() {
        return this.transporte.obterLista(this.urlBase + CAMINHO + "/mesorregioes", Mesorregiao.class);
    }

    /**
     * Busca uma mesorregião pelo código numérico do IBGE.
     *
     * @param id código da mesorregião
     * @return a mesorregião, ou vazio quando não encontrada
     * @since 29/11/2026
     */
    public Optional<Mesorregiao> buscarMesorregiao(int id) {
        return this.transporte.obterUnico(this.urlBase + CAMINHO + "/mesorregioes/" + id, Mesorregiao.class);
    }

    /**
     * Lista todas as microrregiões do Brasil.
     *
     * @return a lista imutável de microrregiões
     * @since 29/11/2026
     */
    public List<Microrregiao> listarMicrorregioes() {
        return this.transporte.obterLista(this.urlBase + CAMINHO + "/microrregioes", Microrregiao.class);
    }

    /**
     * Busca uma microrregião pelo código numérico do IBGE.
     *
     * @param id código da microrregião
     * @return a microrregião, ou vazio quando não encontrada
     * @since 29/11/2026
     */
    public Optional<Microrregiao> buscarMicrorregiao(int id) {
        return this.transporte.obterUnico(this.urlBase + CAMINHO + "/microrregioes/" + id, Microrregiao.class);
    }
}
