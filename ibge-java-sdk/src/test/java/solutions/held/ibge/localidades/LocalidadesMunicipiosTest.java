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
import solutions.held.ibge.model.localidades.Distrito;
import solutions.held.ibge.model.localidades.Municipio;
import solutions.held.ibge.model.localidades.Subdistrito;
import solutions.held.ibge.model.localidades.Uf;
import solutions.held.ibge.suporte.CobreRota;
import solutions.held.ibge.suporte.RotaIbge;

/**
 * Testes offline de municípios, distritos e subdistritos da {@link LocalidadesApi}, com um servidor
 * local devolvendo respostas canônicas do IBGE — incluindo a diferença de forma entre o município (um
 * objeto) e o distrito/subdistrito por id (um array de um elemento), além das rotas pai→filho.
 *
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
class LocalidadesMunicipiosTest {

    private static final String MUNICIPIO_SP =
            "{\"id\":3550308,\"nome\":\"São Paulo\",\"microrregiao\":{\"id\":35061,\"nome\":\"São Paulo\","
                    + "\"mesorregiao\":{\"id\":3515,\"nome\":\"Metropolitana de São Paulo\",\"UF\":{\"id\":35,"
                    + "\"sigla\":\"SP\",\"nome\":\"São Paulo\",\"regiao\":{\"id\":3,\"sigla\":\"SE\",\"nome\":\"Sudeste\"}}}},"
                    + "\"regiao-imediata\":{\"id\":350001,\"nome\":\"São Paulo\",\"regiao-intermediaria\":{\"id\":3501,"
                    + "\"nome\":\"São Paulo\",\"UF\":{\"id\":35,\"sigla\":\"SP\",\"nome\":\"São Paulo\","
                    + "\"regiao\":{\"id\":3,\"sigla\":\"SE\",\"nome\":\"Sudeste\"}}}}}";
    private static final String DISTRITO_SINGULAR =
            "{\"id\":355030801,\"nome\":\"Água Rasa\",\"municipio\":" + MUNICIPIO_SP + "}";
    private static final String SUBDISTRITO_SINGULAR =
            "{\"id\":35503080500,\"nome\":\"Zona Central\",\"distrito\":" + DISTRITO_SINGULAR + "}";
    private static final String VAZIO = "[]";

    private HttpServer servidor;
    private LocalidadesApi api;

    @BeforeEach
    void preparar() throws IOException {
        Map<String, String> rotas = Map.ofEntries(
                Map.entry("/api/v1/localidades/municipios", "[" + MUNICIPIO_SP + "]"),
                Map.entry("/api/v1/localidades/municipios/3550308", MUNICIPIO_SP),
                Map.entry("/api/v1/localidades/municipios/9999999", VAZIO),
                Map.entry("/api/v1/localidades/estados/35/municipios", "[" + MUNICIPIO_SP + "]"),
                Map.entry("/api/v1/localidades/estados/99/municipios", VAZIO),
                Map.entry("/api/v1/localidades/distritos", "[" + DISTRITO_SINGULAR + "]"),
                Map.entry("/api/v1/localidades/distritos/355030801", "[" + DISTRITO_SINGULAR + "]"),
                Map.entry("/api/v1/localidades/distritos/111111111", VAZIO),
                Map.entry("/api/v1/localidades/municipios/3550308/distritos", "[" + DISTRITO_SINGULAR + "]"),
                Map.entry("/api/v1/localidades/subdistritos", "[" + SUBDISTRITO_SINGULAR + "]"),
                Map.entry("/api/v1/localidades/subdistritos/35503080500", "[" + SUBDISTRITO_SINGULAR + "]"),
                Map.entry("/api/v1/localidades/distritos/355030801/subdistritos", "[" + SUBDISTRITO_SINGULAR + "]"),
                Map.entry("/api/v1/localidades/regioes-imediatas/350001/municipios", "[" + MUNICIPIO_SP + "]"),
                Map.entry("/api/v1/localidades/regioes-imediatas/350001/distritos", "[" + DISTRITO_SINGULAR + "]"),
                Map.entry(
                        "/api/v1/localidades/regioes-imediatas/350001/subdistritos", "[" + SUBDISTRITO_SINGULAR + "]"));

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
    @CobreRota(RotaIbge.MUNICIPIOS_LISTAR)
    @DisplayName("Lista municípios com as duas cadeias regionais")
    void listarMunicipios() {
        List<Municipio> municipios = this.api.listarMunicipios();
        Assertions.assertEquals(1, municipios.size());
        Municipio sp = municipios.get(0);
        Assertions.assertEquals("São Paulo", sp.nome());
        Assertions.assertEquals("SP", sp.microrregiao().mesorregiao().uf().sigla());
        Assertions.assertEquals(
                "SP", sp.regiaoImediata().regiaoIntermediaria().uf().sigla());
    }

    @Test
    @CobreRota(RotaIbge.MUNICIPIOS_BUSCAR)
    @DisplayName("Busca município por id (objeto) e trata inexistente")
    void buscarMunicipio() {
        Optional<Municipio> sp = this.api.buscarMunicipio(3550308L);
        Assertions.assertTrue(sp.isPresent());
        Assertions.assertEquals(3550308L, sp.get().id());
        Assertions.assertNotNull(sp.get().regiaoImediata());
        Assertions.assertTrue(this.api.buscarMunicipio(9999999L).isEmpty());
    }

    @Test
    @CobreRota(RotaIbge.MUNICIPIOS_POR_ESCOPO)
    @DisplayName("Lista municípios por recorte (UF)")
    void listarMunicipiosPorEscopo() {
        List<Municipio> municipios = this.api.listarMunicipios(Escopo.uf(Uf.SP));
        Assertions.assertEquals(1, municipios.size());
        Assertions.assertEquals("São Paulo", municipios.get(0).nome());
    }

    @Test
    @CobreRota(RotaIbge.MUNICIPIOS_POR_ESCOPO)
    @DisplayName("Recorte sem dados ([]) devolve lista vazia, sem lançar")
    void listarMunicipiosPorEscopoSemDados() {
        Assertions.assertTrue(this.api.listarMunicipios(Escopo.uf(99)).isEmpty());
    }

    @Test
    @CobreRota(RotaIbge.DISTRITOS_LISTAR)
    @DisplayName("Lista distritos com o município aninhado")
    void listarDistritos() {
        List<Distrito> distritos = this.api.listarDistritos();
        Assertions.assertEquals(1, distritos.size());
        Assertions.assertEquals("São Paulo", distritos.get(0).municipio().nome());
    }

    @Test
    @CobreRota(RotaIbge.DISTRITOS_BUSCAR)
    @DisplayName("Busca distrito por id (array de um) e trata inexistente")
    void buscarDistrito() {
        Optional<Distrito> distrito = this.api.buscarDistrito(355030801L);
        Assertions.assertTrue(distrito.isPresent());
        Assertions.assertEquals("Água Rasa", distrito.get().nome());
        Assertions.assertTrue(this.api.buscarDistrito(111111111L).isEmpty());
    }

    @Test
    @CobreRota(RotaIbge.DISTRITOS_POR_ESCOPO)
    @DisplayName("Lista distritos por recorte (município)")
    void listarDistritosPorEscopo() {
        List<Distrito> distritos = this.api.listarDistritos(Escopo.municipio(3550308L));
        Assertions.assertEquals(1, distritos.size());
        Assertions.assertEquals(355030801L, distritos.get(0).id());
    }

    @Test
    @CobreRota(RotaIbge.SUBDISTRITOS_LISTAR)
    @DisplayName("Lista subdistritos com o distrito aninhado")
    void listarSubdistritos() {
        List<Subdistrito> subdistritos = this.api.listarSubdistritos();
        Assertions.assertEquals(1, subdistritos.size());
        Assertions.assertEquals("Água Rasa", subdistritos.get(0).distrito().nome());
    }

    @Test
    @CobreRota(RotaIbge.SUBDISTRITOS_BUSCAR)
    @DisplayName("Busca subdistrito por id (array de um)")
    void buscarSubdistrito() {
        Optional<Subdistrito> subdistrito = this.api.buscarSubdistrito(35503080500L);
        Assertions.assertTrue(subdistrito.isPresent());
        Assertions.assertEquals(35503080500L, subdistrito.get().id());
    }

    @Test
    @CobreRota(RotaIbge.SUBDISTRITOS_POR_ESCOPO)
    @DisplayName("Lista subdistritos por recorte (distrito)")
    void listarSubdistritosPorEscopo() {
        List<Subdistrito> subdistritos = this.api.listarSubdistritos(Escopo.distrito(355030801L));
        Assertions.assertEquals(1, subdistritos.size());
    }

    @Test
    @CobreRota({RotaIbge.MUNICIPIOS_POR_ESCOPO, RotaIbge.DISTRITOS_POR_ESCOPO, RotaIbge.SUBDISTRITOS_POR_ESCOPO})
    @DisplayName("Lista municípios, distritos e subdistritos por recorte (região imediata)")
    void listarPorRegiaoImediata() {
        Escopo imediata = Escopo.regiaoImediata(350001);
        Assertions.assertEquals(1, this.api.listarMunicipios(imediata).size());
        Assertions.assertEquals(1, this.api.listarDistritos(imediata).size());
        Assertions.assertEquals(1, this.api.listarSubdistritos(imediata).size());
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
