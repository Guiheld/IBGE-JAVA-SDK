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
import solutions.held.ibge.model.localidades.AglomeracaoUrbana;
import solutions.held.ibge.model.localidades.PaisLocalidade;
import solutions.held.ibge.model.localidades.RegiaoIntegradaDesenvolvimento;
import solutions.held.ibge.model.localidades.RegiaoMetropolitana;
import solutions.held.ibge.model.localidades.Uf;
import solutions.held.ibge.suporte.CobreRota;
import solutions.held.ibge.suporte.RotaIbge;

/**
 * Testes offline das unidades regionais metropolitanas, aglomerações urbanas, regiões integradas de
 * desenvolvimento (RIDEs) e países da {@link LocalidadesApi}, com um servidor local devolvendo respostas
 * canônicas do IBGE — cobrindo a busca por id em array de um elemento, o recorte por UF, as sub-regiões
 * metropolitanas, o município em forma resumida (com e sem UF) e o identificador composto M49/ISO dos
 * países.
 *
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
class LocalidadesRegioesMetropolitanasTest {

    private static final String ESTADO_SP =
            "{\"id\":35,\"sigla\":\"SP\",\"nome\":\"São Paulo\",\"regiao\":{\"id\":3,\"sigla\":\"SE\",\"nome\":\"Sudeste\"}}";
    private static final String ESTADO_RO =
            "{\"id\":11,\"sigla\":\"RO\",\"nome\":\"Rondônia\",\"regiao\":{\"id\":1,\"sigla\":\"N\",\"nome\":\"Norte\"}}";

    private static final String RM_PORTO_VELHO = "{\"id\":\"00101\",\"nome\":\"Região Metropolitana de Porto Velho\","
            + "\"UF\":" + ESTADO_RO + ",\"sub-regioes-metropolitanas\":[],\"municipios\":["
            + "{\"id\":1100205,\"nome\":\"Porto Velho\"},{\"id\":1100809,\"nome\":\"Candeias do Jamari\"}]}";
    private static final String RM_SOROCABA = "{\"id\":\"0530\",\"nome\":\"Região Metropolitana de Sorocaba\","
            + "\"UF\":" + ESTADO_SP + ",\"sub-regioes-metropolitanas\":[{\"id\":\"0530101\",\"nome\":\"Sub-região 1\","
            + "\"municipios\":[{\"id\":3500758,\"nome\":\"Alambari\"}]}],"
            + "\"municipios\":[{\"id\":3552205,\"nome\":\"Sorocaba\"}]}";

    private static final String AGL_FRANCA = "{\"id\":\"00301\",\"nome\":\"Aglomeração Urbana de Franca\","
            + "\"municipios\":[{\"id\":3516200,\"nome\":\"Franca\",\"UF\":" + ESTADO_SP + "}]}";

    private static final String RIDE_DF = "{\"id\":\"07801\","
            + "\"nome\":\"Região Integrada de Desenvolvimento do Distrito Federal e Entorno\",\"municipios\":["
            + "{\"id\":5300108,\"nome\":\"Brasília\",\"UF\":{\"id\":53,\"sigla\":\"DF\",\"nome\":\"Distrito Federal\","
            + "\"regiao\":{\"id\":5,\"sigla\":\"CO\",\"nome\":\"Centro-Oeste\"}}},"
            + "{\"id\":5200258,\"nome\":\"Águas Lindas de Goiás\",\"UF\":{\"id\":52,\"sigla\":\"GO\",\"nome\":\"Goiás\","
            + "\"regiao\":{\"id\":5,\"sigla\":\"CO\",\"nome\":\"Centro-Oeste\"}}}]}";

    private static final String PAIS_BRASIL = "{\"id\":{\"M49\":76,\"ISO-ALPHA-2\":\"BR\",\"ISO-ALPHA-3\":\"BRA\"},"
            + "\"nome\":\"Brasil\",\"regiao-intermediaria\":{\"id\":{\"M49\":5},\"nome\":\"América do sul\"},"
            + "\"sub-regiao\":{\"id\":{\"M49\":419},\"nome\":\"América Latina e Caribe\","
            + "\"regiao\":{\"id\":{\"M49\":19},\"nome\":\"América\"}}}";
    private static final String PAIS_AFEGANISTAO =
            "{\"id\":{\"M49\":4,\"ISO-ALPHA-2\":\"AF\",\"ISO-ALPHA-3\":\"AFG\"},\"nome\":\"Afeganistão\","
                    + "\"regiao-intermediaria\":null,\"sub-regiao\":{\"id\":{\"M49\":34},\"nome\":\"Ásia meridional\","
                    + "\"regiao\":{\"id\":{\"M49\":142},\"nome\":\"Ásia\"}}}";
    private static final String VAZIO = "[]";

    private HttpServer servidor;
    private LocalidadesApi api;

    @BeforeEach
    void preparar() throws IOException {
        Map<String, String> rotas = Map.ofEntries(
                Map.entry("/api/v1/localidades/regioes-metropolitanas", "[" + RM_PORTO_VELHO + "," + RM_SOROCABA + "]"),
                Map.entry("/api/v1/localidades/regioes-metropolitanas/00101", "[" + RM_PORTO_VELHO + "]"),
                Map.entry("/api/v1/localidades/regioes-metropolitanas/99999", VAZIO),
                Map.entry("/api/v1/localidades/estados/35/regioes-metropolitanas", "[" + RM_SOROCABA + "]"),
                Map.entry("/api/v1/localidades/aglomeracoes-urbanas", "[" + AGL_FRANCA + "]"),
                Map.entry("/api/v1/localidades/aglomeracoes-urbanas/00301", "[" + AGL_FRANCA + "]"),
                Map.entry("/api/v1/localidades/aglomeracoes-urbanas/99999", VAZIO),
                Map.entry("/api/v1/localidades/regioes-integradas-de-desenvolvimento", "[" + RIDE_DF + "]"),
                Map.entry("/api/v1/localidades/regioes-integradas-de-desenvolvimento/07801", "[" + RIDE_DF + "]"),
                Map.entry("/api/v1/localidades/regioes-integradas-de-desenvolvimento/99999", VAZIO),
                Map.entry("/api/v1/localidades/paises", "[" + PAIS_AFEGANISTAO + "," + PAIS_BRASIL + "]"),
                Map.entry("/api/v1/localidades/paises/76", "[" + PAIS_BRASIL + "]"),
                Map.entry("/api/v1/localidades/paises/999", VAZIO));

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
    @CobreRota(RotaIbge.REGIOES_METROPOLITANAS_LISTAR)
    @DisplayName("Lista regiões metropolitanas com UF, municípios e sub-regiões")
    void listarRegioesMetropolitanas() {
        List<RegiaoMetropolitana> rms = this.api.listarRegioesMetropolitanas();
        Assertions.assertEquals(2, rms.size());
        RegiaoMetropolitana pv = rms.get(0);
        Assertions.assertEquals("00101", pv.id());
        Assertions.assertEquals("RO", pv.uf().sigla());
        Assertions.assertEquals("N", pv.uf().regiao().sigla());
        Assertions.assertEquals(2, pv.municipios().size());
        Assertions.assertTrue(pv.subRegioesMetropolitanas().isEmpty());
        Assertions.assertNull(pv.municipios().get(0).uf(), "município de RM vem sem UF");
    }

    @Test
    @CobreRota(RotaIbge.REGIOES_METROPOLITANAS_BUSCAR)
    @DisplayName("Busca RM por id (array de um), trata inexistente e id em branco")
    void buscarRegiaoMetropolitana() {
        Optional<RegiaoMetropolitana> pv = this.api.buscarRegiaoMetropolitana("00101");
        Assertions.assertTrue(pv.isPresent());
        Assertions.assertEquals("Região Metropolitana de Porto Velho", pv.get().nome());
        Assertions.assertTrue(this.api.buscarRegiaoMetropolitana("99999").isEmpty());
        Assertions.assertTrue(this.api.buscarRegiaoMetropolitana("   ").isEmpty(), "id em branco não colapsa na lista");
        Assertions.assertTrue(
                this.api.buscarRegiaoMetropolitana("0A1").isEmpty(),
                "id não numérico devolve vazio sem ir ao servidor");
    }

    @Test
    @CobreRota(RotaIbge.REGIOES_METROPOLITANAS_POR_ESCOPO)
    @DisplayName("Lista RMs por recorte (UF) e desserializa as sub-regiões")
    void listarRegioesMetropolitanasPorEscopo() {
        List<RegiaoMetropolitana> rms = this.api.listarRegioesMetropolitanas(Escopo.uf(Uf.SP));
        Assertions.assertEquals(1, rms.size());
        RegiaoMetropolitana sorocaba = rms.get(0);
        Assertions.assertEquals(1, sorocaba.subRegioesMetropolitanas().size());
        Assertions.assertEquals(
                "Sub-região 1", sorocaba.subRegioesMetropolitanas().get(0).nome());
        Assertions.assertEquals(
                "Alambari",
                sorocaba.subRegioesMetropolitanas().get(0).municipios().get(0).nome());
    }

    @Test
    @CobreRota(RotaIbge.AGLOMERACOES_URBANAS_LISTAR)
    @DisplayName("Lista aglomerações urbanas (município com UF preenchida)")
    void listarAglomeracoesUrbanas() {
        List<AglomeracaoUrbana> aglomeracoes = this.api.listarAglomeracoesUrbanas();
        Assertions.assertEquals(1, aglomeracoes.size());
        AglomeracaoUrbana franca = aglomeracoes.get(0);
        Assertions.assertEquals("00301", franca.id());
        Assertions.assertEquals("SP", franca.municipios().get(0).uf().sigla());
    }

    @Test
    @CobreRota(RotaIbge.AGLOMERACOES_URBANAS_BUSCAR)
    @DisplayName("Busca aglomeração por id (array de um), inexistente e id em branco")
    void buscarAglomeracaoUrbana() {
        Assertions.assertTrue(this.api.buscarAglomeracaoUrbana("00301").isPresent());
        Assertions.assertTrue(this.api.buscarAglomeracaoUrbana("99999").isEmpty());
        Assertions.assertTrue(this.api.buscarAglomeracaoUrbana(" ").isEmpty());
        Assertions.assertTrue(
                this.api.buscarAglomeracaoUrbana("0A1").isEmpty(), "id não numérico devolve vazio sem ir ao servidor");
    }

    @Test
    @CobreRota(RotaIbge.RIDE_LISTAR)
    @DisplayName("Lista RIDEs (municípios de UFs distintas, cada um com a sua UF)")
    void listarRegioesIntegradas() {
        List<RegiaoIntegradaDesenvolvimento> rides = this.api.listarRegioesIntegradasDesenvolvimento();
        Assertions.assertEquals(1, rides.size());
        RegiaoIntegradaDesenvolvimento df = rides.get(0);
        Assertions.assertEquals("07801", df.id());
        Assertions.assertEquals(2, df.municipios().size());
        Assertions.assertEquals("DF", df.municipios().get(0).uf().sigla());
        Assertions.assertEquals("GO", df.municipios().get(1).uf().sigla());
    }

    @Test
    @CobreRota(RotaIbge.RIDE_BUSCAR)
    @DisplayName("Busca RIDE por id (array de um), inexistente e id em branco")
    void buscarRegiaoIntegrada() {
        Assertions.assertTrue(
                this.api.buscarRegiaoIntegradaDesenvolvimento("07801").isPresent());
        Assertions.assertTrue(
                this.api.buscarRegiaoIntegradaDesenvolvimento("99999").isEmpty());
        Assertions.assertTrue(this.api.buscarRegiaoIntegradaDesenvolvimento(" ").isEmpty());
        Assertions.assertTrue(
                this.api.buscarRegiaoIntegradaDesenvolvimento("0A1").isEmpty(),
                "id não numérico devolve vazio sem ir ao servidor");
    }

    @Test
    @CobreRota(RotaIbge.PAISES_LISTAR)
    @DisplayName("Lista países com id composto (M49/ISO) e hierarquia mundial")
    void listarPaises() {
        List<PaisLocalidade> paises = this.api.listarPaises();
        Assertions.assertEquals(2, paises.size());

        PaisLocalidade brasil = paises.stream()
                .filter(p -> "Brasil".equals(p.nome()))
                .findFirst()
                .orElseThrow();
        Assertions.assertEquals(76, brasil.id().m49());
        Assertions.assertEquals("BR", brasil.id().isoAlpha2());
        Assertions.assertEquals("BRA", brasil.id().isoAlpha3());
        Assertions.assertEquals("América do sul", brasil.regiaoIntermediaria().nome());
        Assertions.assertEquals("América Latina e Caribe", brasil.subRegiao().nome());
        Assertions.assertEquals("América", brasil.subRegiao().regiao().nome());
        Assertions.assertEquals(19, brasil.subRegiao().regiao().id().m49());

        PaisLocalidade afeganistao = paises.stream()
                .filter(p -> "Afeganistão".equals(p.nome()))
                .findFirst()
                .orElseThrow();
        Assertions.assertNull(afeganistao.regiaoIntermediaria(), "regiao-intermediaria nula quando ausente");
        Assertions.assertEquals("AF", afeganistao.id().isoAlpha2());
    }

    @Test
    @CobreRota(RotaIbge.PAISES_BUSCAR)
    @DisplayName("Busca país por M49 (array de um) e trata inexistente")
    void buscarPais() {
        Optional<PaisLocalidade> brasil = this.api.buscarPais(76);
        Assertions.assertTrue(brasil.isPresent());
        Assertions.assertEquals("Brasil", brasil.get().nome());
        Assertions.assertEquals("BRA", brasil.get().id().isoAlpha3());
        Assertions.assertTrue(this.api.buscarPais(999).isEmpty());
        // M49 não positivo é barrado antes da chamada: a API responde a /paises/-1 com a lista
        // completa (não com []), o que faria obterUnico devolver o primeiro país por engano.
        Assertions.assertTrue(this.api.buscarPais(-1).isEmpty());
        Assertions.assertTrue(this.api.buscarPais(0).isEmpty());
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
