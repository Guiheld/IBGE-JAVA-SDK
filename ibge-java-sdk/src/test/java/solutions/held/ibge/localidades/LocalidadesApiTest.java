package solutions.held.ibge.localidades;

import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import solutions.held.ibge.IbgeClient;
import solutions.held.ibge.IbgeClientConfig;
import solutions.held.ibge.model.localidades.Estado;
import solutions.held.ibge.model.localidades.GrandeRegiao;
import solutions.held.ibge.model.localidades.Mesorregiao;
import solutions.held.ibge.model.localidades.Microrregiao;
import solutions.held.ibge.model.localidades.Regiao;
import solutions.held.ibge.model.localidades.Uf;
import solutions.held.ibge.suporte.CobreRota;
import solutions.held.ibge.suporte.RotaIbge;

/**
 * Testes offline da {@link LocalidadesApi}, com um servidor HTTP local devolvendo respostas canônicas
 * do IBGE (incluindo a peculiaridade objeto-ou-array-vazio nas buscas por identificador).
 *
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
class LocalidadesApiTest {

    private static final String REGIOES =
            "[{\"id\":1,\"sigla\":\"N\",\"nome\":\"Norte\"},{\"id\":2,\"sigla\":\"NE\",\"nome\":\"Nordeste\"},"
                    + "{\"id\":3,\"sigla\":\"SE\",\"nome\":\"Sudeste\"},{\"id\":4,\"sigla\":\"S\",\"nome\":\"Sul\"},"
                    + "{\"id\":5,\"sigla\":\"CO\",\"nome\":\"Centro-Oeste\"}]";
    private static final String REGIAO_SE = "{\"id\":3,\"sigla\":\"SE\",\"nome\":\"Sudeste\"}";
    private static final String ESTADO_SP =
            "{\"id\":35,\"sigla\":\"SP\",\"nome\":\"São Paulo\",\"regiao\":{\"id\":3,\"sigla\":\"SE\",\"nome\":\"Sudeste\"}}";
    private static final String ESTADOS = "[" + ESTADO_SP
            + ",{\"id\":41,\"sigla\":\"PR\",\"nome\":\"Paraná\",\"regiao\":{\"id\":4,\"sigla\":\"S\",\"nome\":\"Sul\"}}]";
    private static final String MESO_SINGULAR =
            "{\"id\":3301,\"nome\":\"Sul Fluminense\",\"UF\":{\"id\":33,\"sigla\":\"RJ\",\"nome\":\"Rio de Janeiro\","
                    + "\"regiao\":{\"id\":3,\"sigla\":\"SE\",\"nome\":\"Sudeste\"}}}";
    private static final String MICRO_SINGULAR =
            "{\"id\":33018,\"nome\":\"Vale do Paraíba Fluminense\"," + "\"mesorregiao\":" + MESO_SINGULAR + "}";
    private static final String VAZIO = "[]";

    private HttpServer servidor;
    private LocalidadesApi api;

    @BeforeEach
    void preparar() throws IOException {
        Map<String, String> rotas = Map.ofEntries(
                Map.entry("/api/v1/localidades/regioes", REGIOES),
                Map.entry("/api/v1/localidades/regioes/3", REGIAO_SE),
                Map.entry("/api/v1/localidades/regioes/99", VAZIO),
                Map.entry("/api/v1/localidades/estados", ESTADOS),
                Map.entry("/api/v1/localidades/estados/35", ESTADO_SP),
                Map.entry("/api/v1/localidades/estados/SP", ESTADO_SP),
                Map.entry("/api/v1/localidades/estados/99", VAZIO),
                Map.entry("/api/v1/localidades/regioes/3/estados", "[" + ESTADO_SP + "]"),
                Map.entry("/api/v1/localidades/mesorregioes", "[" + MESO_SINGULAR + "]"),
                Map.entry("/api/v1/localidades/mesorregioes/3301", MESO_SINGULAR),
                Map.entry("/api/v1/localidades/microrregioes", "[" + MICRO_SINGULAR + "]"),
                Map.entry("/api/v1/localidades/microrregioes/33018", MICRO_SINGULAR),
                Map.entry("/api/v1/localidades/estados/33/mesorregioes", "[" + MESO_SINGULAR + "]"),
                Map.entry("/api/v1/localidades/regioes/3/mesorregioes", "[" + MESO_SINGULAR + "]"),
                Map.entry("/api/v1/localidades/estados/33/microrregioes", "[" + MICRO_SINGULAR + "]"),
                Map.entry("/api/v1/localidades/mesorregioes/3301/microrregioes", "[" + MICRO_SINGULAR + "]"),
                Map.entry("/api/v1/localidades/regioes/3/microrregioes", "[" + MICRO_SINGULAR + "]"));

        this.servidor = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        this.servidor.createContext("/", despachar(rotas));
        this.servidor.start();
        String base = "http://localhost:" + this.servidor.getAddress().getPort();
        IbgeClientConfig config = IbgeClientConfig.builder()
                .urlBase(base)
                .vazaoPorSegundo(0.0)
                .maxTentativas(1)
                .build();
        this.api = IbgeClient.comConfig(config).localidades();
    }

    @AfterEach
    void encerrar() {
        if (this.servidor != null) {
            this.servidor.stop(0);
        }
    }

    @Test
    @CobreRota(RotaIbge.REGIOES_LISTAR)
    @DisplayName("Lista as 5 regiões")
    void listarRegioes() {
        List<Regiao> regioes = this.api.listarRegioes();
        Assertions.assertEquals(5, regioes.size());
        Assertions.assertEquals("N", regioes.get(0).sigla());
    }

    @Test
    @CobreRota(RotaIbge.REGIOES_BUSCAR)
    @DisplayName("Busca região por id e por identificador tipado")
    void buscarRegiao() {
        Optional<Regiao> porId = this.api.buscarRegiao(3);
        Assertions.assertTrue(porId.isPresent());
        Assertions.assertEquals("Sudeste", porId.get().nome());

        Optional<Regiao> porTipo = this.api.buscarRegiao(GrandeRegiao.SUDESTE);
        Assertions.assertTrue(porTipo.isPresent());
        Assertions.assertEquals(3, porTipo.get().id());
    }

    @Test
    @CobreRota(RotaIbge.REGIOES_BUSCAR)
    @DisplayName("Região inexistente ([]) vira Optional vazio")
    void buscarRegiaoInexistente() {
        Assertions.assertTrue(this.api.buscarRegiao(99).isEmpty());
    }

    @Test
    @CobreRota(RotaIbge.ESTADOS_LISTAR)
    @DisplayName("Lista estados com região aninhada")
    void listarEstados() {
        List<Estado> estados = this.api.listarEstados();
        Assertions.assertEquals(2, estados.size());
        Estado sp = estados.get(0);
        Assertions.assertEquals("SP", sp.sigla());
        Assertions.assertEquals("SE", sp.regiao().sigla());
    }

    @Test
    @CobreRota(RotaIbge.ESTADOS_POR_ESCOPO)
    @DisplayName("Lista UFs por recorte (região)")
    void listarEstadosPorEscopo() {
        List<Estado> estados = this.api.listarEstados(Escopo.regiao(3));
        Assertions.assertEquals(1, estados.size());
        Assertions.assertEquals("SP", estados.get(0).sigla());
        Assertions.assertEquals("SE", estados.get(0).regiao().sigla());
    }

    @Test
    @CobreRota(RotaIbge.ESTADOS_BUSCAR)
    @DisplayName("Busca estado por Uf, por sigla e trata inexistente")
    void buscarEstado() {
        Optional<Estado> porUf = this.api.buscarEstado(Uf.SP);
        Assertions.assertTrue(porUf.isPresent());
        Assertions.assertEquals(35, porUf.get().id());

        Optional<Estado> porSigla = this.api.buscarEstadoPorSigla("sp");
        Assertions.assertTrue(porSigla.isPresent());
        Assertions.assertEquals("São Paulo", porSigla.get().nome());

        Assertions.assertTrue(this.api.buscarEstado(99).isEmpty());
    }

    @Test
    @CobreRota(RotaIbge.ESTADOS_BUSCAR)
    @DisplayName("Sigla em branco ou inválida vira vazio (não colapsa para a lista)")
    void buscarEstadoPorSiglaInvalida() {
        Assertions.assertTrue(this.api.buscarEstadoPorSigla("").isEmpty());
        Assertions.assertTrue(this.api.buscarEstadoPorSigla("   ").isEmpty());
        Assertions.assertTrue(this.api.buscarEstadoPorSigla("s p").isEmpty());
        Assertions.assertTrue(this.api.buscarEstadoPorSigla("S-P").isEmpty());
    }

    @Test
    @CobreRota(RotaIbge.MESORREGIOES_LISTAR)
    @DisplayName("Lista mesorregiões com UF aninhada (chave maiúscula)")
    void listarMesorregioes() {
        List<Mesorregiao> mesos = this.api.listarMesorregioes();
        Assertions.assertEquals(1, mesos.size());
        Mesorregiao meso = mesos.get(0);
        Assertions.assertEquals("RJ", meso.uf().sigla());
        Assertions.assertEquals("SE", meso.uf().regiao().sigla());
    }

    @Test
    @CobreRota(RotaIbge.MESORREGIOES_BUSCAR)
    @DisplayName("Busca mesorregião por id")
    void buscarMesorregiao() {
        Optional<Mesorregiao> meso = this.api.buscarMesorregiao(3301);
        Assertions.assertTrue(meso.isPresent());
        Assertions.assertEquals("Sul Fluminense", meso.get().nome());
    }

    @Test
    @CobreRota(RotaIbge.MESORREGIOES_POR_ESCOPO)
    @DisplayName("Lista mesorregiões por recorte (UF e região)")
    void listarMesorregioesPorEscopo() {
        Assertions.assertEquals(1, this.api.listarMesorregioes(Escopo.uf(Uf.RJ)).size());
        Assertions.assertEquals(1, this.api.listarMesorregioes(Escopo.regiao(3)).size());
    }

    @Test
    @CobreRota(RotaIbge.MICRORREGIOES_LISTAR)
    @DisplayName("Lista microrregiões com aninhamento completo")
    void listarMicrorregioes() {
        List<Microrregiao> micros = this.api.listarMicrorregioes();
        Assertions.assertEquals(1, micros.size());
        Microrregiao micro = micros.get(0);
        Assertions.assertEquals("RJ", micro.mesorregiao().uf().sigla());
        Assertions.assertEquals("SE", micro.mesorregiao().uf().regiao().sigla());
    }

    @Test
    @CobreRota(RotaIbge.MICRORREGIOES_BUSCAR)
    @DisplayName("Busca microrregião por id")
    void buscarMicrorregiao() {
        Optional<Microrregiao> micro = this.api.buscarMicrorregiao(33018);
        Assertions.assertTrue(micro.isPresent());
        Assertions.assertEquals(33018, micro.get().id());
    }

    @Test
    @CobreRota(RotaIbge.MICRORREGIOES_POR_ESCOPO)
    @DisplayName("Lista microrregiões por recorte (UF, mesorregião e região)")
    void listarMicrorregioesPorEscopo() {
        Assertions.assertEquals(
                1, this.api.listarMicrorregioes(Escopo.uf(Uf.RJ)).size());
        Assertions.assertEquals(
                1, this.api.listarMicrorregioes(Escopo.mesorregiao(3301)).size());
        Assertions.assertEquals(
                1, this.api.listarMicrorregioes(Escopo.regiao(3)).size());
    }

    private static HttpHandler despachar(Map<String, String> rotas) {
        return exchange -> {
            String caminho = exchange.getRequestURI().getPath();
            String corpo = rotas.get(caminho);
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
