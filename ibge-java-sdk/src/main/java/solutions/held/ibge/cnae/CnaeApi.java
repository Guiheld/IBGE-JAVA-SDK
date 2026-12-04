package solutions.held.ibge.cnae;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;
import solutions.held.ibge.internal.HttpTransport;
import solutions.held.ibge.model.cnae.Classe;
import solutions.held.ibge.model.cnae.Divisao;
import solutions.held.ibge.model.cnae.Grupo;
import solutions.held.ibge.model.cnae.Secao;
import solutions.held.ibge.model.cnae.Subclasse;

/**
 * Sub-API de CNAE (Classificação Nacional de Atividades Econômicas) do IBGE.
 *
 * <p>
 *     Cobre a hierarquia de cinco níveis de {@code /api/v2/cnae} — seção &rarr; divisão &rarr; grupo
 *     &rarr; classe &rarr; subclasse — em três formas, por nível: listar o nível inteiro
 *     ({@link #listarSecoes()}, {@link #listarDivisoes()}, …), buscar um item por identificador
 *     ({@link #buscarDivisao(String)}, …) e navegar de um ancestral para os seus descendentes — tanto
 *     adjacentes ({@link #listarDivisoesDaSecao(String)}, {@link #listarSubclassesDaClasse(String)}, …)
 *     quanto com salto de nível ({@link #listarSubclassesDaSecao(String)},
 *     {@link #listarSubclassesDoGrupo(String)}, …). Cada item embute a sua cadeia de ancestrais (só com id
 *     e descrição); a {@link Subclasse} é o único nível com {@code atividades}.
 * </p>
 *
 * <p>
 *     Como em Localidades, um identificador inexistente devolve {@code HTTP 200} com {@code []} (não
 *     {@code 404}) — a SDK traduz isso para {@link Optional} vazio nas buscas e para lista vazia nas
 *     navegações. Os identificadores são validados como alfanuméricos antes de irem ao caminho, barrando
 *     injeção.
 * </p>
 *
 * <p>É imutável, sem estado e segura para uso concorrente. Obtenha-a por
 * {@link solutions.held.ibge.IbgeClient#cnae()}.</p>
 *
 * @author Guilherme A. Held
 * @since 04/12/2026
 */
public final class CnaeApi {

    private static final String CAMINHO = "/api/v2/cnae";
    private static final Pattern ID_VALIDO = Pattern.compile("[A-Za-z0-9]+");

    private final HttpTransport transporte;
    private final String urlBase;

    /**
     * Cria a sub-API de CNAE.
     *
     * @param transporte transporte HTTP compartilhado pela SDK
     * @param urlBase endereço base do serviço do IBGE (sem barra final)
     * @since 04/12/2026
     */
    public CnaeApi(HttpTransport transporte, String urlBase) {
        this.transporte = transporte;
        this.urlBase = urlBase;
    }

    /**
     * Lista todas as seções.
     *
     * @return a lista imutável de seções
     * @since 04/12/2026
     */
    public List<Secao> listarSecoes() {
        return this.transporte.obterLista(this.urlBase + CAMINHO + "/secoes", Secao.class);
    }

    /**
     * Busca uma seção pelo identificador.
     *
     * @param id identificador da seção (uma letra, por exemplo {@code "A"})
     * @return a seção, ou vazio quando não existe
     * @throws NullPointerException quando {@code id} é nulo
     * @throws IllegalArgumentException quando {@code id} é em branco ou não é alfanumérico
     * @since 04/12/2026
     */
    public Optional<Secao> buscarSecao(String id) {
        return this.transporte.obterUnico(this.urlBase + CAMINHO + "/secoes/" + exigirId(id), Secao.class);
    }

    /**
     * Lista todas as divisões.
     *
     * @return a lista imutável de divisões
     * @since 04/12/2026
     */
    public List<Divisao> listarDivisoes() {
        return this.transporte.obterLista(this.urlBase + CAMINHO + "/divisoes", Divisao.class);
    }

    /**
     * Lista as divisões de uma seção.
     *
     * @param secaoId identificador da seção-pai (uma letra, por exemplo {@code "A"})
     * @return a lista imutável de divisões da seção, vazia quando a seção não existe
     * @throws NullPointerException quando {@code secaoId} é nulo
     * @throws IllegalArgumentException quando {@code secaoId} é em branco ou não é alfanumérico
     * @since 04/12/2026
     */
    public List<Divisao> listarDivisoesDaSecao(String secaoId) {
        return this.transporte.obterLista(
                this.urlBase + CAMINHO + "/secoes/" + exigirId(secaoId) + "/divisoes", Divisao.class);
    }

    /**
     * Busca uma divisão pelo identificador.
     *
     * @param id identificador da divisão (dois dígitos, por exemplo {@code "01"})
     * @return a divisão, ou vazio quando não existe
     * @throws NullPointerException quando {@code id} é nulo
     * @throws IllegalArgumentException quando {@code id} é em branco ou não é alfanumérico
     * @since 04/12/2026
     */
    public Optional<Divisao> buscarDivisao(String id) {
        return this.transporte.obterUnico(this.urlBase + CAMINHO + "/divisoes/" + exigirId(id), Divisao.class);
    }

    /**
     * Lista todos os grupos.
     *
     * @return a lista imutável de grupos
     * @since 04/12/2026
     */
    public List<Grupo> listarGrupos() {
        return this.transporte.obterLista(this.urlBase + CAMINHO + "/grupos", Grupo.class);
    }

    /**
     * Lista os grupos de uma divisão.
     *
     * @param divisaoId identificador da divisão-pai (dois dígitos, por exemplo {@code "01"})
     * @return a lista imutável de grupos da divisão, vazia quando a divisão não existe
     * @throws NullPointerException quando {@code divisaoId} é nulo
     * @throws IllegalArgumentException quando {@code divisaoId} é em branco ou não é alfanumérico
     * @since 04/12/2026
     */
    public List<Grupo> listarGruposDaDivisao(String divisaoId) {
        return this.transporte.obterLista(
                this.urlBase + CAMINHO + "/divisoes/" + exigirId(divisaoId) + "/grupos", Grupo.class);
    }

    /**
     * Busca um grupo pelo identificador.
     *
     * @param id identificador do grupo (três dígitos, por exemplo {@code "011"})
     * @return o grupo, ou vazio quando não existe
     * @throws NullPointerException quando {@code id} é nulo
     * @throws IllegalArgumentException quando {@code id} é em branco ou não é alfanumérico
     * @since 04/12/2026
     */
    public Optional<Grupo> buscarGrupo(String id) {
        return this.transporte.obterUnico(this.urlBase + CAMINHO + "/grupos/" + exigirId(id), Grupo.class);
    }

    /**
     * Lista todas as classes.
     *
     * @return a lista imutável de classes
     * @since 04/12/2026
     */
    public List<Classe> listarClasses() {
        return this.transporte.obterLista(this.urlBase + CAMINHO + "/classes", Classe.class);
    }

    /**
     * Lista as classes de um grupo.
     *
     * @param grupoId identificador do grupo-pai (três dígitos, por exemplo {@code "011"})
     * @return a lista imutável de classes do grupo, vazia quando o grupo não existe
     * @throws NullPointerException quando {@code grupoId} é nulo
     * @throws IllegalArgumentException quando {@code grupoId} é em branco ou não é alfanumérico
     * @since 04/12/2026
     */
    public List<Classe> listarClassesDoGrupo(String grupoId) {
        return this.transporte.obterLista(
                this.urlBase + CAMINHO + "/grupos/" + exigirId(grupoId) + "/classes", Classe.class);
    }

    /**
     * Busca uma classe pelo identificador.
     *
     * @param id identificador da classe (cinco dígitos, por exemplo {@code "01113"})
     * @return a classe, ou vazio quando não existe
     * @throws NullPointerException quando {@code id} é nulo
     * @throws IllegalArgumentException quando {@code id} é em branco ou não é alfanumérico
     * @since 04/12/2026
     */
    public Optional<Classe> buscarClasse(String id) {
        return this.transporte.obterUnico(this.urlBase + CAMINHO + "/classes/" + exigirId(id), Classe.class);
    }

    /**
     * Lista todas as subclasses (o nível folha; a resposta é grande).
     *
     * @return a lista imutável de subclasses
     * @since 04/12/2026
     */
    public List<Subclasse> listarSubclasses() {
        return this.transporte.obterLista(this.urlBase + CAMINHO + "/subclasses", Subclasse.class);
    }

    /**
     * Lista as subclasses de uma classe.
     *
     * @param classeId identificador da classe-pai (cinco dígitos, por exemplo {@code "01113"})
     * @return a lista imutável de subclasses da classe, vazia quando a classe não existe
     * @throws NullPointerException quando {@code classeId} é nulo
     * @throws IllegalArgumentException quando {@code classeId} é em branco ou não é alfanumérico
     * @since 04/12/2026
     */
    public List<Subclasse> listarSubclassesDaClasse(String classeId) {
        return this.transporte.obterLista(
                this.urlBase + CAMINHO + "/classes/" + exigirId(classeId) + "/subclasses", Subclasse.class);
    }

    /**
     * Busca uma subclasse pelo identificador.
     *
     * @param id identificador da subclasse (sete dígitos, por exemplo {@code "0111301"})
     * @return a subclasse, ou vazio quando não existe
     * @throws NullPointerException quando {@code id} é nulo
     * @throws IllegalArgumentException quando {@code id} é em branco ou não é alfanumérico
     * @since 04/12/2026
     */
    public Optional<Subclasse> buscarSubclasse(String id) {
        return this.transporte.obterUnico(this.urlBase + CAMINHO + "/subclasses/" + exigirId(id), Subclasse.class);
    }

    /**
     * Lista os grupos de uma seção (navegação com salto de nível).
     *
     * @param secaoId identificador da seção-pai (uma letra, por exemplo {@code "A"})
     * @return a lista imutável de grupos da seção, vazia quando a seção não existe
     * @throws NullPointerException quando {@code secaoId} é nulo
     * @throws IllegalArgumentException quando {@code secaoId} é em branco ou não é alfanumérico
     * @since 04/12/2026
     */
    public List<Grupo> listarGruposDaSecao(String secaoId) {
        return this.transporte.obterLista(
                this.urlBase + CAMINHO + "/secoes/" + exigirId(secaoId) + "/grupos", Grupo.class);
    }

    /**
     * Lista as classes de uma seção (navegação com salto de nível).
     *
     * @param secaoId identificador da seção-pai (uma letra, por exemplo {@code "A"})
     * @return a lista imutável de classes da seção, vazia quando a seção não existe
     * @throws NullPointerException quando {@code secaoId} é nulo
     * @throws IllegalArgumentException quando {@code secaoId} é em branco ou não é alfanumérico
     * @since 04/12/2026
     */
    public List<Classe> listarClassesDaSecao(String secaoId) {
        return this.transporte.obterLista(
                this.urlBase + CAMINHO + "/secoes/" + exigirId(secaoId) + "/classes", Classe.class);
    }

    /**
     * Lista as subclasses de uma seção (navegação com salto de nível).
     *
     * @param secaoId identificador da seção-pai (uma letra, por exemplo {@code "A"})
     * @return a lista imutável de subclasses da seção, vazia quando a seção não existe
     * @throws NullPointerException quando {@code secaoId} é nulo
     * @throws IllegalArgumentException quando {@code secaoId} é em branco ou não é alfanumérico
     * @since 04/12/2026
     */
    public List<Subclasse> listarSubclassesDaSecao(String secaoId) {
        return this.transporte.obterLista(
                this.urlBase + CAMINHO + "/secoes/" + exigirId(secaoId) + "/subclasses", Subclasse.class);
    }

    /**
     * Lista as classes de uma divisão (navegação com salto de nível).
     *
     * @param divisaoId identificador da divisão-pai (dois dígitos, por exemplo {@code "01"})
     * @return a lista imutável de classes da divisão, vazia quando a divisão não existe
     * @throws NullPointerException quando {@code divisaoId} é nulo
     * @throws IllegalArgumentException quando {@code divisaoId} é em branco ou não é alfanumérico
     * @since 04/12/2026
     */
    public List<Classe> listarClassesDaDivisao(String divisaoId) {
        return this.transporte.obterLista(
                this.urlBase + CAMINHO + "/divisoes/" + exigirId(divisaoId) + "/classes", Classe.class);
    }

    /**
     * Lista as subclasses de uma divisão (navegação com salto de nível).
     *
     * @param divisaoId identificador da divisão-pai (dois dígitos, por exemplo {@code "01"})
     * @return a lista imutável de subclasses da divisão, vazia quando a divisão não existe
     * @throws NullPointerException quando {@code divisaoId} é nulo
     * @throws IllegalArgumentException quando {@code divisaoId} é em branco ou não é alfanumérico
     * @since 04/12/2026
     */
    public List<Subclasse> listarSubclassesDaDivisao(String divisaoId) {
        return this.transporte.obterLista(
                this.urlBase + CAMINHO + "/divisoes/" + exigirId(divisaoId) + "/subclasses", Subclasse.class);
    }

    /**
     * Lista as subclasses de um grupo (navegação com salto de nível).
     *
     * @param grupoId identificador do grupo-pai (três dígitos, por exemplo {@code "011"})
     * @return a lista imutável de subclasses do grupo, vazia quando o grupo não existe
     * @throws NullPointerException quando {@code grupoId} é nulo
     * @throws IllegalArgumentException quando {@code grupoId} é em branco ou não é alfanumérico
     * @since 04/12/2026
     */
    public List<Subclasse> listarSubclassesDoGrupo(String grupoId) {
        return this.transporte.obterLista(
                this.urlBase + CAMINHO + "/grupos/" + exigirId(grupoId) + "/subclasses", Subclasse.class);
    }

    private static String exigirId(String id) {
        Objects.requireNonNull(id, "id não pode ser nulo.");
        String limpo = id.strip();
        if (limpo.isEmpty()) {
            throw new IllegalArgumentException("id não pode ser em branco.");
        }
        // Os identificadores da CNAE são alfanuméricos (letra ou dígitos); rejeitar o resto evita que uma
        // barra ou "../" no valor redirecione a requisição para outra rota.
        if (!ID_VALIDO.matcher(limpo).matches()) {
            throw new IllegalArgumentException("id deve ser alfanumérico; recebido: " + id + ".");
        }
        return limpo;
    }
}
