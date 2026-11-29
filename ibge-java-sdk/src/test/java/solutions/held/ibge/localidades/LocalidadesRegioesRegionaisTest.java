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
import solutions.held.ibge.model.localidades.RegiaoImediata;
import solutions.held.ibge.model.localidades.RegiaoIntermediaria;
import solutions.held.ibge.model.localidades.Uf;
import solutions.held.ibge.suporte.CobreRota;
import solutions.held.ibge.suporte.RotaIbge;

/**
 * Testes offline das regiões intermediárias e imediatas (divisão regional de 2017) da
 * {@link LocalidadesApi}, com um servidor local devolvendo respostas canônicas do IBGE — a região
 * intermediária aninha {@code UF}; a imediata aninha {@code regiao-intermediaria}; a busca por id vem
 * como objeto único; e os recortes por região, UF e região intermediária.
 *
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
class LocalidadesRegioesRegionaisTest {

    private static final String INTERMEDIARIA_RJ = "{\"id\":3301,\"nome\":\"Rio de Janeiro\",\"UF\":{\"id\":33,"
            + "\"sigla\":\"RJ\",\"nome\":\"Rio de Janeiro\",\"regiao\":{\"id\":3,\"sigla\":\"SE\",\"nome\":\"Sudeste\"}}}";
    private static final String IMEDIATA_RJ =
            "{\"id\":330001,\"nome\":\"Rio de Janeiro\",\"regiao-intermediaria\":" + INTERMEDIARIA_RJ + "}";
    private static final String VAZIO = "[]";

    private HttpServer servidor;
    private LocalidadesApi api;

    @BeforeEach
    void preparar() throws IOException {
        Map<String, String> rotas = Map.ofEntries(
                Map.entry("/api/v1/localidades/regioes-intermediarias", "[" + INTERMEDIARIA_RJ + "]"),
                Map.entry("/api/v1/localidades/regioes-intermediarias/3301", INTERMEDIARIA_RJ),
                Map.entry("/api/v1/localidades/regioes-intermediarias/9999", VAZIO),
                Map.entry("/api/v1/localidades/estados/33/regioes-intermediarias", "[" + INTERMEDIARIA_RJ + "]"),
                Map.entry("/api/v1/localidades/regioes/3/regioes-intermediarias", "[" + INTERMEDIARIA_RJ + "]"),
                Map.entry("/api/v1/localidades/regioes-imediatas", "[" + IMEDIATA_RJ + "]"),
                Map.entry("/api/v1/localidades/regioes-imediatas/330001", IMEDIATA_RJ),
                Map.entry("/api/v1/localidades/regioes-imediatas/999999", VAZIO),
                Map.entry("/api/v1/localidades/estados/33/regioes-imediatas", "[" + IMEDIATA_RJ + "]"),
                Map.entry(
                        "/api/v1/localidades/regioes-intermediarias/3301/regioes-imediatas", "[" + IMEDIATA_RJ + "]"));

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
    @CobreRota(RotaIbge.REGIOES_INTERMEDIARIAS_LISTAR)
    @DisplayName("Lista regiões intermediárias com a UF aninhada")
    void listarIntermediarias() {
        List<RegiaoIntermediaria> intermediarias = this.api.listarRegioesIntermediarias();
        Assertions.assertEquals(1, intermediarias.size());
        RegiaoIntermediaria rj = intermediarias.get(0);
        Assertions.assertEquals(3301, rj.id());
        Assertions.assertEquals("RJ", rj.uf().sigla());
        Assertions.assertEquals("SE", rj.uf().regiao().sigla());
    }

    @Test
    @CobreRota(RotaIbge.REGIOES_INTERMEDIARIAS_BUSCAR)
    @DisplayName("Busca região intermediária por id (objeto) e trata inexistente")
    void buscarIntermediaria() {
        Optional<RegiaoIntermediaria> rj = this.api.buscarRegiaoIntermediaria(3301);
        Assertions.assertTrue(rj.isPresent());
        Assertions.assertEquals("Rio de Janeiro", rj.get().nome());
        Assertions.assertTrue(this.api.buscarRegiaoIntermediaria(9999).isEmpty());
    }

    @Test
    @CobreRota(RotaIbge.REGIOES_INTERMEDIARIAS_POR_ESCOPO)
    @DisplayName("Lista regiões intermediárias por recorte (UF e região)")
    void listarIntermediariasPorEscopo() {
        Assertions.assertEquals(
                1, this.api.listarRegioesIntermediarias(Escopo.uf(Uf.RJ)).size());
        Assertions.assertEquals(
                1, this.api.listarRegioesIntermediarias(Escopo.regiao(3)).size());
    }

    @Test
    @CobreRota(RotaIbge.REGIOES_IMEDIATAS_LISTAR)
    @DisplayName("Lista regiões imediatas com a cadeia intermediária aninhada")
    void listarImediatas() {
        List<RegiaoImediata> imediatas = this.api.listarRegioesImediatas();
        Assertions.assertEquals(1, imediatas.size());
        RegiaoImediata rj = imediatas.get(0);
        Assertions.assertEquals(330001, rj.id());
        Assertions.assertEquals("RJ", rj.regiaoIntermediaria().uf().sigla());
        Assertions.assertEquals("SE", rj.regiaoIntermediaria().uf().regiao().sigla());
    }

    @Test
    @CobreRota(RotaIbge.REGIOES_IMEDIATAS_BUSCAR)
    @DisplayName("Busca região imediata por id (objeto) e trata inexistente")
    void buscarImediata() {
        Optional<RegiaoImediata> rj = this.api.buscarRegiaoImediata(330001);
        Assertions.assertTrue(rj.isPresent());
        Assertions.assertEquals(3301, rj.get().regiaoIntermediaria().id());
        Assertions.assertTrue(this.api.buscarRegiaoImediata(999999).isEmpty());
    }

    @Test
    @CobreRota(RotaIbge.REGIOES_IMEDIATAS_POR_ESCOPO)
    @DisplayName("Lista regiões imediatas por recorte (região intermediária e UF)")
    void listarImediatasPorEscopo() {
        Assertions.assertEquals(
                1,
                this.api
                        .listarRegioesImediatas(Escopo.regiaoIntermediaria(3301))
                        .size());
        Assertions.assertEquals(
                1, this.api.listarRegioesImediatas(Escopo.uf(Uf.RJ)).size());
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
