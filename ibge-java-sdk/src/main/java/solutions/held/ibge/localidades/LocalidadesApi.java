package solutions.held.ibge.localidades;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import solutions.held.ibge.internal.HttpTransport;
import solutions.held.ibge.internal.QueryParams;
import solutions.held.ibge.model.localidades.AglomeracaoUrbana;
import solutions.held.ibge.model.localidades.Distrito;
import solutions.held.ibge.model.localidades.Estado;
import solutions.held.ibge.model.localidades.GrandeRegiao;
import solutions.held.ibge.model.localidades.LocalidadeNivelada;
import solutions.held.ibge.model.localidades.Mesorregiao;
import solutions.held.ibge.model.localidades.Microrregiao;
import solutions.held.ibge.model.localidades.Municipio;
import solutions.held.ibge.model.localidades.PaisLocalidade;
import solutions.held.ibge.model.localidades.Regiao;
import solutions.held.ibge.model.localidades.RegiaoImediata;
import solutions.held.ibge.model.localidades.RegiaoIntegradaDesenvolvimento;
import solutions.held.ibge.model.localidades.RegiaoIntermediaria;
import solutions.held.ibge.model.localidades.RegiaoMetropolitana;
import solutions.held.ibge.model.localidades.Subdistrito;
import solutions.held.ibge.model.localidades.Uf;

/**
 * Sub-API de Localidades do IBGE: a divisão político-administrativa e geográfica do Brasil.
 *
 * <p>
 *     Cobre a divisão político-administrativa e geográfica do Brasil: regiões, estados (UFs),
 *     mesorregiões, microrregiões, municípios, distritos e subdistritos, a divisão regional de 2017
 *     (regiões intermediárias e regiões imediatas), as unidades regionais metropolitanas (regiões
 *     metropolitanas e aglomerações urbanas) e os países (classificação geográfica mundial). Cada
 *     recurso oferece a listagem completa ({@code listar...}) e a busca por identificador
 *     ({@code buscar...}); municípios, distritos, subdistritos, regiões intermediárias, regiões
 *     imediatas e regiões metropolitanas também podem ser listados por recorte territorial
 *     ({@code listar...(Escopo)}). As buscas por identificador são tolerantes a uma peculiaridade da
 *     API: o IBGE devolve {@code HTTP 200} com um array vazio (não {@code 404}) quando o identificador
 *     não existe, o que esta sub-API traduz para um {@link Optional} vazio.
 * </p>
 *
 * <p>
 *     Além das listagens tipadas, a sub-API oferece a projeção <em>nivelada</em>
 *     ({@link #listarNivelado(RecursoNivelavel)} e sobrecargas): uma visão plana e denormalizada do
 *     recurso — útil para exportação tabular — em que toda a hierarquia vira chaves hifenizadas de um
 *     {@link LocalidadeNivelada}. A projeção aceita recorte territorial ({@link Escopo}) e ordenação
 *     server-side ({@link OrdenacaoLocalidade}).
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
     * Lista as unidades da federação contidas em uma grande região.
     *
     * @param escopo recorte-pai (uma região)
     * @return a lista imutável de estados do recorte, vazia quando não há dados
     * @throws NullPointerException quando {@code escopo} é nulo
     * @since 04/12/2026
     */
    public List<Estado> listarEstados(Escopo escopo) {
        Objects.requireNonNull(escopo, "escopo não pode ser nulo.");
        return this.transporte.obterLista(this.urlBase + CAMINHO + escopo.caminho() + "/estados", Estado.class);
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
     * Lista as mesorregiões contidas em um recorte territorial (uma região ou uma UF).
     *
     * @param escopo recorte-pai (região ou UF)
     * @return a lista imutável de mesorregiões do recorte, vazia quando não há dados
     * @throws NullPointerException quando {@code escopo} é nulo
     * @since 04/12/2026
     */
    public List<Mesorregiao> listarMesorregioes(Escopo escopo) {
        Objects.requireNonNull(escopo, "escopo não pode ser nulo.");
        return this.transporte.obterLista(
                this.urlBase + CAMINHO + escopo.caminho() + "/mesorregioes", Mesorregiao.class);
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
     * Lista as microrregiões contidas em um recorte territorial (uma região, uma UF ou uma mesorregião).
     *
     * @param escopo recorte-pai (região, UF ou mesorregião)
     * @return a lista imutável de microrregiões do recorte, vazia quando não há dados
     * @throws NullPointerException quando {@code escopo} é nulo
     * @since 04/12/2026
     */
    public List<Microrregiao> listarMicrorregioes(Escopo escopo) {
        Objects.requireNonNull(escopo, "escopo não pode ser nulo.");
        return this.transporte.obterLista(
                this.urlBase + CAMINHO + escopo.caminho() + "/microrregioes", Microrregiao.class);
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

    /**
     * Lista todos os municípios do Brasil.
     *
     * @return a lista imutável de municípios
     * @since 29/11/2026
     */
    public List<Municipio> listarMunicipios() {
        return this.transporte.obterLista(this.urlBase + CAMINHO + "/municipios", Municipio.class);
    }

    /**
     * Lista os municípios contidos em um recorte territorial (por exemplo, uma UF ou uma mesorregião).
     *
     * @param escopo recorte-pai (de região a microrregião)
     * @return a lista imutável de municípios do recorte, vazia quando não há dados
     * @throws NullPointerException quando {@code escopo} é nulo
     * @since 29/11/2026
     */
    public List<Municipio> listarMunicipios(Escopo escopo) {
        Objects.requireNonNull(escopo, "escopo não pode ser nulo.");
        return this.transporte.obterLista(this.urlBase + CAMINHO + escopo.caminho() + "/municipios", Municipio.class);
    }

    /**
     * Busca um município pelo código numérico do IBGE.
     *
     * @param id código do município (por exemplo, {@code 3550308} para São Paulo)
     * @return o município, ou vazio quando não encontrado
     * @since 29/11/2026
     */
    public Optional<Municipio> buscarMunicipio(long id) {
        return this.transporte.obterUnico(this.urlBase + CAMINHO + "/municipios/" + id, Municipio.class);
    }

    /**
     * Lista todos os distritos do Brasil.
     *
     * @return a lista imutável de distritos
     * @since 29/11/2026
     */
    public List<Distrito> listarDistritos() {
        return this.transporte.obterLista(this.urlBase + CAMINHO + "/distritos", Distrito.class);
    }

    /**
     * Lista os distritos contidos em um recorte territorial.
     *
     * @param escopo recorte-pai (de região a município)
     * @return a lista imutável de distritos do recorte, vazia quando não há dados
     * @throws NullPointerException quando {@code escopo} é nulo
     * @since 29/11/2026
     */
    public List<Distrito> listarDistritos(Escopo escopo) {
        Objects.requireNonNull(escopo, "escopo não pode ser nulo.");
        return this.transporte.obterLista(this.urlBase + CAMINHO + escopo.caminho() + "/distritos", Distrito.class);
    }

    /**
     * Busca um distrito pelo código numérico do IBGE.
     *
     * @param id código do distrito (nove dígitos)
     * @return o distrito, ou vazio quando não encontrado
     * @since 29/11/2026
     */
    public Optional<Distrito> buscarDistrito(long id) {
        return this.transporte.obterUnico(this.urlBase + CAMINHO + "/distritos/" + id, Distrito.class);
    }

    /**
     * Lista todos os subdistritos do Brasil.
     *
     * @return a lista imutável de subdistritos
     * @since 29/11/2026
     */
    public List<Subdistrito> listarSubdistritos() {
        return this.transporte.obterLista(this.urlBase + CAMINHO + "/subdistritos", Subdistrito.class);
    }

    /**
     * Lista os subdistritos contidos em um recorte territorial.
     *
     * @param escopo recorte-pai (de região a distrito)
     * @return a lista imutável de subdistritos do recorte, vazia quando não há dados
     * @throws NullPointerException quando {@code escopo} é nulo
     * @since 29/11/2026
     */
    public List<Subdistrito> listarSubdistritos(Escopo escopo) {
        Objects.requireNonNull(escopo, "escopo não pode ser nulo.");
        return this.transporte.obterLista(
                this.urlBase + CAMINHO + escopo.caminho() + "/subdistritos", Subdistrito.class);
    }

    /**
     * Busca um subdistrito pelo código numérico do IBGE.
     *
     * @param id código do subdistrito (onze dígitos)
     * @return o subdistrito, ou vazio quando não encontrado
     * @since 29/11/2026
     */
    public Optional<Subdistrito> buscarSubdistrito(long id) {
        return this.transporte.obterUnico(this.urlBase + CAMINHO + "/subdistritos/" + id, Subdistrito.class);
    }

    /**
     * Lista todas as regiões intermediárias do Brasil (divisão regional de 2017).
     *
     * @return a lista imutável de regiões intermediárias
     * @since 29/11/2026
     */
    public List<RegiaoIntermediaria> listarRegioesIntermediarias() {
        return this.transporte.obterLista(
                this.urlBase + CAMINHO + "/regioes-intermediarias", RegiaoIntermediaria.class);
    }

    /**
     * Lista as regiões intermediárias contidas em um recorte territorial.
     *
     * @param escopo recorte-pai (região ou UF)
     * @return a lista imutável de regiões intermediárias do recorte, vazia quando não há dados
     * @throws NullPointerException quando {@code escopo} é nulo
     * @since 29/11/2026
     */
    public List<RegiaoIntermediaria> listarRegioesIntermediarias(Escopo escopo) {
        Objects.requireNonNull(escopo, "escopo não pode ser nulo.");
        return this.transporte.obterLista(
                this.urlBase + CAMINHO + escopo.caminho() + "/regioes-intermediarias", RegiaoIntermediaria.class);
    }

    /**
     * Busca uma região intermediária pelo código numérico do IBGE.
     *
     * @param id código da região intermediária (quatro dígitos, por exemplo {@code 3301})
     * @return a região intermediária, ou vazio quando não encontrada
     * @since 29/11/2026
     */
    public Optional<RegiaoIntermediaria> buscarRegiaoIntermediaria(int id) {
        return this.transporte.obterUnico(
                this.urlBase + CAMINHO + "/regioes-intermediarias/" + id, RegiaoIntermediaria.class);
    }

    /**
     * Lista todas as regiões imediatas do Brasil (divisão regional de 2017).
     *
     * @return a lista imutável de regiões imediatas
     * @since 29/11/2026
     */
    public List<RegiaoImediata> listarRegioesImediatas() {
        return this.transporte.obterLista(this.urlBase + CAMINHO + "/regioes-imediatas", RegiaoImediata.class);
    }

    /**
     * Lista as regiões imediatas contidas em um recorte territorial.
     *
     * @param escopo recorte-pai (região, UF ou região intermediária)
     * @return a lista imutável de regiões imediatas do recorte, vazia quando não há dados
     * @throws NullPointerException quando {@code escopo} é nulo
     * @since 29/11/2026
     */
    public List<RegiaoImediata> listarRegioesImediatas(Escopo escopo) {
        Objects.requireNonNull(escopo, "escopo não pode ser nulo.");
        return this.transporte.obterLista(
                this.urlBase + CAMINHO + escopo.caminho() + "/regioes-imediatas", RegiaoImediata.class);
    }

    /**
     * Busca uma região imediata pelo código numérico do IBGE.
     *
     * @param id código da região imediata (seis dígitos, por exemplo {@code 330001})
     * @return a região imediata, ou vazio quando não encontrada
     * @since 29/11/2026
     */
    public Optional<RegiaoImediata> buscarRegiaoImediata(int id) {
        return this.transporte.obterUnico(this.urlBase + CAMINHO + "/regioes-imediatas/" + id, RegiaoImediata.class);
    }

    /**
     * Lista todas as unidades regionais metropolitanas do Brasil (regiões metropolitanas, RIDEs,
     * colares e entornos metropolitanos e afins — todas sob a mesma forma).
     *
     * @return a lista imutável de unidades regionais metropolitanas
     * @since 29/11/2026
     */
    public List<RegiaoMetropolitana> listarRegioesMetropolitanas() {
        return this.transporte.obterLista(
                this.urlBase + CAMINHO + "/regioes-metropolitanas", RegiaoMetropolitana.class);
    }

    /**
     * Lista as unidades regionais metropolitanas de um recorte territorial (tipicamente uma UF).
     *
     * @param escopo recorte-pai (tipicamente uma UF)
     * @return a lista imutável do recorte, vazia quando não há dados
     * @throws NullPointerException quando {@code escopo} é nulo
     * @since 29/11/2026
     */
    public List<RegiaoMetropolitana> listarRegioesMetropolitanas(Escopo escopo) {
        Objects.requireNonNull(escopo, "escopo não pode ser nulo.");
        return this.transporte.obterLista(
                this.urlBase + CAMINHO + escopo.caminho() + "/regioes-metropolitanas", RegiaoMetropolitana.class);
    }

    /**
     * Busca uma unidade regional metropolitana pelo identificador do IBGE.
     *
     * @param id código da unidade regional (cadeia de dígitos com zeros à esquerda, por exemplo
     *     {@code "00101"})
     * @return a unidade regional, ou vazio quando não encontrada ou quando o identificador é em branco
     *     ou não numérico
     * @throws NullPointerException quando {@code id} é nulo
     * @since 29/11/2026
     */
    public Optional<RegiaoMetropolitana> buscarRegiaoMetropolitana(String id) {
        Objects.requireNonNull(id, "id não pode ser nulo.");
        String normalizado = id.strip();
        if (!normalizado.matches("[0-9]+")) {
            return Optional.empty();
        }
        return this.transporte.obterUnico(
                this.urlBase + CAMINHO + "/regioes-metropolitanas/" + normalizado, RegiaoMetropolitana.class);
    }

    /**
     * Lista todas as aglomerações urbanas do Brasil.
     *
     * @return a lista imutável de aglomerações urbanas
     * @since 29/11/2026
     */
    public List<AglomeracaoUrbana> listarAglomeracoesUrbanas() {
        return this.transporte.obterLista(this.urlBase + CAMINHO + "/aglomeracoes-urbanas", AglomeracaoUrbana.class);
    }

    /**
     * Busca uma aglomeração urbana pelo identificador do IBGE.
     *
     * @param id código da aglomeração (cadeia de dígitos com zeros à esquerda, por exemplo
     *     {@code "00301"})
     * @return a aglomeração, ou vazio quando não encontrada ou quando o identificador é em branco ou não
     *     numérico
     * @throws NullPointerException quando {@code id} é nulo
     * @since 29/11/2026
     */
    public Optional<AglomeracaoUrbana> buscarAglomeracaoUrbana(String id) {
        Objects.requireNonNull(id, "id não pode ser nulo.");
        String normalizado = id.strip();
        // Apenas dígitos (com zeros à esquerda): o resto devolve vazio em vez de ir cru ao caminho da URL
        // (barra injeção de caminho; alinhado à ADR 0001 §8, como em buscarEstadoPorSigla).
        if (!normalizado.matches("[0-9]+")) {
            return Optional.empty();
        }
        return this.transporte.obterUnico(
                this.urlBase + CAMINHO + "/aglomeracoes-urbanas/" + normalizado, AglomeracaoUrbana.class);
    }

    /**
     * Lista todas as regiões integradas de desenvolvimento (RIDEs) do Brasil.
     *
     * <p>As RIDEs reúnem municípios de mais de uma unidade da federação sob uma região administrativa
     * criada por lei federal; por isso, como nas aglomerações urbanas, cada {@link
     * solutions.held.ibge.model.localidades.MunicipioResumo município} da lista traz a sua própria UF.
     * Este é o recurso dedicado às RIDEs; as mesmas unidades também constam, de forma agregada, em
     * {@link #listarRegioesMetropolitanas()}.</p>
     *
     * @return a lista imutável de regiões integradas de desenvolvimento
     * @since 04/12/2026
     */
    public List<RegiaoIntegradaDesenvolvimento> listarRegioesIntegradasDesenvolvimento() {
        return this.transporte.obterLista(
                this.urlBase + CAMINHO + "/regioes-integradas-de-desenvolvimento",
                RegiaoIntegradaDesenvolvimento.class);
    }

    /**
     * Busca uma região integrada de desenvolvimento pelo identificador do IBGE.
     *
     * @param id código da RIDE (cadeia de dígitos com zeros à esquerda, por exemplo {@code "07801"})
     * @return a região integrada de desenvolvimento, ou vazio quando não encontrada ou quando o
     *     identificador é em branco ou não numérico
     * @throws NullPointerException quando {@code id} é nulo
     * @since 04/12/2026
     */
    public Optional<RegiaoIntegradaDesenvolvimento> buscarRegiaoIntegradaDesenvolvimento(String id) {
        Objects.requireNonNull(id, "id não pode ser nulo.");
        String normalizado = id.strip();
        // Apenas dígitos (com zeros à esquerda): o resto devolve vazio em vez de ir cru ao caminho da URL
        // (barra injeção de caminho; alinhado à ADR 0001 §8, como em buscarEstadoPorSigla).
        if (!normalizado.matches("[0-9]+")) {
            return Optional.empty();
        }
        return this.transporte.obterUnico(
                this.urlBase + CAMINHO + "/regioes-integradas-de-desenvolvimento/" + normalizado,
                RegiaoIntegradaDesenvolvimento.class);
    }

    /**
     * Lista todos os países da classificação geográfica do IBGE.
     *
     * @return a lista imutável de países
     * @since 29/11/2026
     */
    public List<PaisLocalidade> listarPaises() {
        return this.transporte.obterLista(this.urlBase + CAMINHO + "/paises", PaisLocalidade.class);
    }

    /**
     * Busca um país pelo código numérico M49 da ONU.
     *
     * <p>A API aceita como segmento de caminho apenas o {@code M49} numérico — os códigos ISO vêm no
     * identificador, mas não funcionam na busca. Para localizar por sigla ISO, filtre
     * {@link #listarPaises()} pelo {@code id()}.</p>
     *
     * <p>Um {@code m49} não positivo devolve vazio sem bater na API: diferentemente dos demais
     * recursos, o endpoint {@code /paises/{id}} responde à busca por um código negativo com a lista
     * completa (não com {@code []}), o que confundiria a tradução de "não encontrado".</p>
     *
     * @param m49 código M49 do país (por exemplo, {@code 76} para o Brasil)
     * @return o país, ou vazio quando não encontrado ou quando {@code m49} não é positivo
     * @since 29/11/2026
     */
    public Optional<PaisLocalidade> buscarPais(int m49) {
        if (m49 <= 0) {
            return Optional.empty();
        }
        return this.transporte.obterUnico(this.urlBase + CAMINHO + "/paises/" + m49, PaisLocalidade.class);
    }

    /**
     * Lista um recurso na projeção nivelada ({@code view=nivelado}): um mapa plano por item, com toda a
     * hierarquia denormalizada em chaves hifenizadas.
     *
     * @param recurso o recurso a projetar (apenas os que a API nivela — ver {@link RecursoNivelavel})
     * @return a lista imutável de itens nivelados, vazia quando não há dados
     * @throws NullPointerException quando {@code recurso} é nulo
     * @since 29/11/2026
     */
    public List<LocalidadeNivelada> listarNivelado(RecursoNivelavel recurso) {
        return this.consultarNivelado(recurso, null, null);
    }

    /**
     * Lista um recurso na projeção nivelada, com ordenação server-side.
     *
     * @param recurso o recurso a projetar
     * @param ordenacao critério de ordenação
     * @return a lista imutável de itens nivelados, vazia quando não há dados
     * @throws NullPointerException quando {@code recurso} ou {@code ordenacao} é nulo
     * @since 29/11/2026
     */
    public List<LocalidadeNivelada> listarNivelado(RecursoNivelavel recurso, OrdenacaoLocalidade ordenacao) {
        Objects.requireNonNull(ordenacao, "ordenacao não pode ser nula.");
        return this.consultarNivelado(recurso, null, ordenacao);
    }

    /**
     * Lista, na projeção nivelada, um recurso contido em um recorte territorial.
     *
     * <p>Vale a mesma matriz pai&rarr;filho das listagens tipadas (ver {@link Escopo}): um recorte
     * inválido para o recurso é recusado pelo IBGE com {@code HTTP 404}, traduzido para a exceção de
     * cliente correspondente.</p>
     *
     * @param recurso o recurso a projetar
     * @param escopo recorte-pai
     * @return a lista imutável de itens nivelados do recorte, vazia quando não há dados
     * @throws NullPointerException quando {@code recurso} ou {@code escopo} é nulo
     * @since 29/11/2026
     */
    public List<LocalidadeNivelada> listarNivelado(RecursoNivelavel recurso, Escopo escopo) {
        Objects.requireNonNull(escopo, "escopo não pode ser nulo.");
        return this.consultarNivelado(recurso, escopo, null);
    }

    /**
     * Lista, na projeção nivelada, um recurso contido em um recorte territorial, com ordenação
     * server-side.
     *
     * @param recurso o recurso a projetar
     * @param escopo recorte-pai
     * @param ordenacao critério de ordenação
     * @return a lista imutável de itens nivelados do recorte, vazia quando não há dados
     * @throws NullPointerException quando {@code recurso}, {@code escopo} ou {@code ordenacao} é nulo
     * @since 29/11/2026
     */
    public List<LocalidadeNivelada> listarNivelado(
            RecursoNivelavel recurso, Escopo escopo, OrdenacaoLocalidade ordenacao) {
        Objects.requireNonNull(escopo, "escopo não pode ser nulo.");
        Objects.requireNonNull(ordenacao, "ordenacao não pode ser nula.");
        return this.consultarNivelado(recurso, escopo, ordenacao);
    }

    private List<LocalidadeNivelada> consultarNivelado(
            RecursoNivelavel recurso, Escopo escopo, OrdenacaoLocalidade ordenacao) {
        Objects.requireNonNull(recurso, "recurso não pode ser nulo.");
        StringBuilder url = new StringBuilder(this.urlBase).append(CAMINHO);
        if (escopo != null) {
            url.append(escopo.caminho());
        }
        url.append(recurso.caminho());
        QueryParams parametros = new QueryParams().adicionar("view", "nivelado");
        if (ordenacao != null) {
            parametros.adicionar("orderBy", ordenacao.parametro());
        }
        url.append('?').append(parametros.paraQueryString());
        return this.transporte.obterListaDeMapas(url.toString()).stream()
                .map(LocalidadeNivelada::new)
                .toList();
    }
}
