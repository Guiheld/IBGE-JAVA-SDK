package solutions.held.ibge.cnae;

import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import solutions.held.ibge.IbgeClient;
import solutions.held.ibge.IbgeClientConfig;
import solutions.held.ibge.model.cnae.Classe;
import solutions.held.ibge.model.cnae.Divisao;
import solutions.held.ibge.model.cnae.Grupo;
import solutions.held.ibge.model.cnae.Secao;
import solutions.held.ibge.model.cnae.Subclasse;
import solutions.held.ibge.suporte.CobreRota;
import solutions.held.ibge.suporte.RotaIbge;

/**
 * Testes offline da sub-API de CNAE, com um servidor local devolvendo respostas canônicas do IBGE —
 * cobrindo os cinco níveis em listar / buscar / navegar pai&rarr;filho, a cadeia de ancestrais aninhada
 * (que o pai aninhado vem só com id e descrição, sem observações), as {@code atividades} da subclasse, o
 * "não encontrado" como {@link java.util.Optional} vazio ({@code 200 []}), a imutabilidade e a validação
 * de identificador (injeção de caminho). Captura a URI para conferir que o id do pai vai no lugar certo.
 *
 * @author Guilherme A. Held
 * @since 04/12/2026
 */
class CnaeApiTest {

    private static final String BASE = "/api/v2/cnae";

    private static final String SECAO_NESTED = "{\"id\":\"A\",\"descricao\":\"AGRICULTURA\"}";
    private static final String SECAO_A =
            "{\"id\":\"A\",\"descricao\":\"AGRICULTURA\",\"observacoes\":[\"obs da secao\"]}";
    private static final String DIVISAO_NESTED =
            "{\"id\":\"01\",\"descricao\":\"AGRICULTURA E SERVICOS\",\"secao\":" + SECAO_NESTED + "}";
    private static final String DIVISAO_01 = "{\"id\":\"01\",\"descricao\":\"AGRICULTURA E SERVICOS\",\"secao\":"
            + SECAO_NESTED + ",\"observacoes\":[\"obs da divisao\"]}";
    private static final String GRUPO_NESTED =
            "{\"id\":\"011\",\"descricao\":\"LAVOURAS TEMPORARIAS\",\"divisao\":" + DIVISAO_NESTED + "}";
    private static final String GRUPO_011 = "{\"id\":\"011\",\"descricao\":\"LAVOURAS TEMPORARIAS\",\"divisao\":"
            + DIVISAO_NESTED + ",\"observacoes\":[\"obs do grupo\"]}";
    private static final String CLASSE_NESTED =
            "{\"id\":\"01113\",\"descricao\":\"CULTIVO DE CEREAIS\",\"grupo\":" + GRUPO_NESTED + "}";
    private static final String CLASSE_01113 = "{\"id\":\"01113\",\"descricao\":\"CULTIVO DE CEREAIS\",\"grupo\":"
            + GRUPO_NESTED + ",\"observacoes\":[\"obs da classe\"]}";
    private static final String SUBCLASSE = "{\"id\":\"0111301\",\"descricao\":\"CULTIVO DE ARROZ\",\"classe\":"
            + CLASSE_NESTED + ",\"atividades\":[\"ARROZ; CULTIVO DE\",\"ARROZ IRRIGADO; CULTIVO DE\"],"
            + "\"observacoes\":[\"obs da subclasse\"]}";

    private HttpServer servidor;
    private CnaeApi api;
    private volatile URI ultimaUri;

    @BeforeEach
    void preparar() throws IOException {
        Map<String, String> rotas = Map.ofEntries(
                Map.entry(BASE + "/secoes", "[" + SECAO_A + "]"),
                Map.entry(BASE + "/secoes/A", SECAO_A),
                Map.entry(BASE + "/secoes/A/divisoes", "[" + DIVISAO_01 + "]"),
                Map.entry(BASE + "/divisoes", "[" + DIVISAO_01 + "]"),
                Map.entry(BASE + "/divisoes/01", DIVISAO_01),
                Map.entry(BASE + "/divisoes/01/grupos", "[" + GRUPO_011 + "]"),
                Map.entry(BASE + "/grupos", "[" + GRUPO_011 + "]"),
                Map.entry(BASE + "/grupos/011", GRUPO_011),
                Map.entry(BASE + "/grupos/011/classes", "[" + CLASSE_01113 + "]"),
                Map.entry(BASE + "/classes", "[" + CLASSE_01113 + "]"),
                Map.entry(BASE + "/classes/01113", CLASSE_01113),
                Map.entry(BASE + "/classes/01113/subclasses", "[" + SUBCLASSE + "]"),
                Map.entry(BASE + "/subclasses", "[" + SUBCLASSE + "]"),
                Map.entry(BASE + "/subclasses/0111301", SUBCLASSE),
                Map.entry(BASE + "/secoes/A/grupos", "[" + GRUPO_011 + "]"),
                Map.entry(BASE + "/secoes/A/classes", "[" + CLASSE_01113 + "]"),
                Map.entry(BASE + "/secoes/A/subclasses", "[" + SUBCLASSE + "]"),
                Map.entry(BASE + "/divisoes/01/classes", "[" + CLASSE_01113 + "]"),
                Map.entry(BASE + "/divisoes/01/subclasses", "[" + SUBCLASSE + "]"),
                Map.entry(BASE + "/grupos/011/subclasses", "[" + SUBCLASSE + "]"));

        this.servidor = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        this.servidor.createContext("/", this.despachar(rotas));
        this.servidor.start();
        String base = "http://localhost:" + this.servidor.getAddress().getPort();
        IbgeClientConfig config = IbgeClientConfig.builder()
                .urlBase(base)
                .vazaoPorSegundo(0.0)
                .maxTentativas(1)
                .build();
        this.api = IbgeClient.comConfig(config).cnae();
    }

    @AfterEach
    void encerrar() {
        if (this.servidor != null) {
            this.servidor.stop(0);
        }
    }

    @Test
    @CobreRota({RotaIbge.CNAE_SECOES_LISTAR, RotaIbge.CNAE_SECOES_BUSCAR})
    @DisplayName("Seções: listar e buscar; observações presentes no item de topo")
    void secoes() {
        List<Secao> secoes = this.api.listarSecoes();
        Assertions.assertEquals(1, secoes.size());
        Assertions.assertEquals("A", secoes.get(0).id());
        Assertions.assertEquals("AGRICULTURA", secoes.get(0).descricao());
        Assertions.assertEquals(List.of("obs da secao"), secoes.get(0).observacoes());

        Secao a = this.api.buscarSecao("A").orElseThrow();
        Assertions.assertEquals("A", a.id());
        Assertions.assertTrue(this.ultimaUri.getRawPath().endsWith("/cnae/secoes/A"));
    }

    @Test
    @CobreRota({RotaIbge.CNAE_DIVISOES_LISTAR, RotaIbge.CNAE_DIVISOES_BUSCAR, RotaIbge.CNAE_DIVISOES_POR_SECAO})
    @DisplayName("Divisões: listar, buscar, por seção; a seção aninhada vem sem observações")
    void divisoes() {
        List<Divisao> todas = this.api.listarDivisoes();
        Assertions.assertEquals(1, todas.size());
        Assertions.assertEquals("A", todas.get(0).secao().id(), "a listagem também traz a cadeia parseada");

        Divisao d = this.api.buscarDivisao("01").orElseThrow();
        Assertions.assertEquals("01", d.id());
        Assertions.assertEquals("AGRICULTURA E SERVICOS", d.descricao());
        Assertions.assertEquals(List.of("obs da divisao"), d.observacoes(), "o item de topo traz suas observações");
        Assertions.assertEquals("A", d.secao().id(), "a divisão embute a sua seção");
        Assertions.assertTrue(d.secao().observacoes().isEmpty(), "a seção aninhada não traz observações");

        List<Divisao> daSecao = this.api.listarDivisoesDaSecao("A");
        Assertions.assertEquals(1, daSecao.size());
        Assertions.assertTrue(this.ultimaUri.getRawPath().endsWith("/cnae/secoes/A/divisoes"), "id do pai no caminho");
    }

    @Test
    @CobreRota({RotaIbge.CNAE_GRUPOS_LISTAR, RotaIbge.CNAE_GRUPOS_BUSCAR, RotaIbge.CNAE_GRUPOS_POR_DIVISAO})
    @DisplayName("Grupos: listar, buscar, por divisão; cadeia grupo→divisão→seção")
    void grupos() {
        Assertions.assertEquals(
                "A", this.api.listarGrupos().get(0).divisao().secao().id(), "listar traz a cadeia");

        Grupo g = this.api.buscarGrupo("011").orElseThrow();
        Assertions.assertEquals("011", g.id());
        Assertions.assertEquals("LAVOURAS TEMPORARIAS", g.descricao());
        Assertions.assertEquals(List.of("obs do grupo"), g.observacoes(), "o grupo de topo traz suas observações");
        Assertions.assertEquals("01", g.divisao().id());
        Assertions.assertTrue(g.divisao().observacoes().isEmpty(), "a divisão aninhada não traz observações");
        Assertions.assertEquals("A", g.divisao().secao().id());
        Assertions.assertTrue(g.divisao().secao().observacoes().isEmpty(), "a seção aninhada não traz observações");

        List<Grupo> daDivisao = this.api.listarGruposDaDivisao("01");
        Assertions.assertEquals(1, daDivisao.size());
        Assertions.assertTrue(this.ultimaUri.getRawPath().endsWith("/cnae/divisoes/01/grupos"));
    }

    @Test
    @CobreRota({RotaIbge.CNAE_CLASSES_LISTAR, RotaIbge.CNAE_CLASSES_BUSCAR, RotaIbge.CNAE_CLASSES_POR_GRUPO})
    @DisplayName("Classes: listar, buscar, por grupo; cadeia classe→grupo→divisão→seção")
    void classes() {
        Assertions.assertEquals(
                "A", this.api.listarClasses().get(0).grupo().divisao().secao().id(), "listar: cadeia");

        Classe c = this.api.buscarClasse("01113").orElseThrow();
        Assertions.assertEquals("01113", c.id());
        Assertions.assertEquals("CULTIVO DE CEREAIS", c.descricao());
        Assertions.assertEquals(List.of("obs da classe"), c.observacoes(), "a classe de topo traz observações");
        Assertions.assertTrue(c.grupo().observacoes().isEmpty(), "o grupo aninhado não traz observações");
        Assertions.assertEquals("A", c.grupo().divisao().secao().id());

        Assertions.assertEquals(1, this.api.listarClassesDoGrupo("011").size());
        Assertions.assertTrue(this.ultimaUri.getRawPath().endsWith("/cnae/grupos/011/classes"));
    }

    @Test
    @CobreRota({RotaIbge.CNAE_SUBCLASSES_LISTAR, RotaIbge.CNAE_SUBCLASSES_BUSCAR, RotaIbge.CNAE_SUBCLASSES_POR_CLASSE})
    @DisplayName("Subclasses: listar, buscar, por classe; atividades e cadeia completa até a seção")
    void subclasses() {
        Assertions.assertEquals(
                "A",
                this.api
                        .listarSubclasses()
                        .get(0)
                        .classe()
                        .grupo()
                        .divisao()
                        .secao()
                        .id(),
                "listar: cadeia");

        Subclasse s = this.api.buscarSubclasse("0111301").orElseThrow();
        Assertions.assertEquals("0111301", s.id());
        Assertions.assertEquals("CULTIVO DE ARROZ", s.descricao());
        Assertions.assertEquals(
                "A", s.classe().grupo().divisao().secao().id(), "a cadeia completa até a seção é parseada");
        Assertions.assertEquals(2, s.atividades().size(), "a subclasse é o único nível com atividades");
        Assertions.assertTrue(s.atividades().contains("ARROZ; CULTIVO DE"));
        Assertions.assertEquals(List.of("obs da subclasse"), s.observacoes());
        Assertions.assertTrue(
                s.classe().observacoes().isEmpty()
                        && s.classe().grupo().observacoes().isEmpty()
                        && s.classe().grupo().divisao().observacoes().isEmpty()
                        && s.classe().grupo().divisao().secao().observacoes().isEmpty(),
                "todos os ancestrais aninhados vêm sem observações");

        Assertions.assertEquals(1, this.api.listarSubclassesDaClasse("01113").size());
        Assertions.assertTrue(this.ultimaUri.getRawPath().endsWith("/cnae/classes/01113/subclasses"));
    }

    @Test
    @CobreRota({
        RotaIbge.CNAE_GRUPOS_POR_SECAO,
        RotaIbge.CNAE_CLASSES_POR_SECAO,
        RotaIbge.CNAE_SUBCLASSES_POR_SECAO,
        RotaIbge.CNAE_CLASSES_POR_DIVISAO,
        RotaIbge.CNAE_SUBCLASSES_POR_DIVISAO,
        RotaIbge.CNAE_SUBCLASSES_POR_GRUPO
    })
    @DisplayName("Navegação com salto de nível: o ancestral vai no caminho certo nas 6 rotas")
    void navegacaoCruzada() {
        Assertions.assertEquals(1, this.api.listarGruposDaSecao("A").size());
        Assertions.assertTrue(this.ultimaUri.getRawPath().endsWith("/cnae/secoes/A/grupos"));

        Assertions.assertEquals(1, this.api.listarClassesDaSecao("A").size());
        Assertions.assertTrue(this.ultimaUri.getRawPath().endsWith("/cnae/secoes/A/classes"));

        Assertions.assertEquals(1, this.api.listarSubclassesDaSecao("A").size());
        Assertions.assertTrue(this.ultimaUri.getRawPath().endsWith("/cnae/secoes/A/subclasses"));

        Assertions.assertEquals(1, this.api.listarClassesDaDivisao("01").size());
        Assertions.assertTrue(this.ultimaUri.getRawPath().endsWith("/cnae/divisoes/01/classes"));

        Assertions.assertEquals(1, this.api.listarSubclassesDaDivisao("01").size());
        Assertions.assertTrue(this.ultimaUri.getRawPath().endsWith("/cnae/divisoes/01/subclasses"));

        Assertions.assertEquals(1, this.api.listarSubclassesDoGrupo("011").size());
        Assertions.assertTrue(this.ultimaUri.getRawPath().endsWith("/cnae/grupos/011/subclasses"));
    }

    @Test
    @DisplayName("Não encontrado: 200 [] vira Optional vazio (busca) e lista vazia (navegação)")
    void naoEncontrado() {
        Assertions.assertTrue(this.api.buscarSecao("Z").isEmpty(), "seção inexistente");
        Assertions.assertTrue(this.api.buscarSubclasse("9999999").isEmpty(), "subclasse inexistente");
        Assertions.assertTrue(this.api.listarDivisoesDaSecao("Z").isEmpty(), "navegação de pai inexistente");
    }

    @Test
    @DisplayName("Coleções devolvidas são imutáveis")
    void imutabilidade() {
        List<Secao> secoes = this.api.listarSecoes();
        Assertions.assertThrows(UnsupportedOperationException.class, () -> secoes.add(null));

        Subclasse s = this.api.buscarSubclasse("0111301").orElseThrow();
        Assertions.assertThrows(
                UnsupportedOperationException.class, () -> s.atividades().add("x"));
        Assertions.assertThrows(
                UnsupportedOperationException.class, () -> s.observacoes().add("x"));
    }

    @Test
    @DisplayName("Validação de id: nulo, em branco e não-alfanumérico (injeção de caminho) são recusados")
    void validacaoDeId() {
        Assertions.assertThrows(NullPointerException.class, () -> this.api.buscarSecao(null));
        Assertions.assertThrows(IllegalArgumentException.class, () -> this.api.buscarSecao("   "));
        Assertions.assertThrows(IllegalArgumentException.class, () -> this.api.buscarClasse("01/113"));
        Assertions.assertThrows(IllegalArgumentException.class, () -> this.api.buscarSubclasse("../secoes"));
        Assertions.assertThrows(IllegalArgumentException.class, () -> this.api.listarDivisoesDaSecao("A B"));
        Assertions.assertThrows(IllegalArgumentException.class, () -> this.api.listarClassesDoGrupo("0/1"));
        Assertions.assertThrows(NullPointerException.class, () -> this.api.listarSubclassesDaClasse(null));
    }

    private HttpHandler despachar(Map<String, String> rotas) {
        return exchange -> {
            URI uri = exchange.getRequestURI();
            this.ultimaUri = uri;
            String caminho = uri.getPath();
            // Rota conhecida devolve a resposta canônica; qualquer outro caminho da CNAE devolve 200 []
            // (o "não encontrado" real do IBGE); fora da CNAE, 404.
            String corpo = rotas.get(caminho);
            if (corpo == null) {
                corpo = caminho.startsWith(BASE) ? "[]" : null;
            }
            if (corpo == null) {
                exchange.sendResponseHeaders(404, -1);
                exchange.close();
                return;
            }
            byte[] bytes = corpo.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream saida = exchange.getResponseBody()) {
                saida.write(bytes);
            }
        };
    }
}
