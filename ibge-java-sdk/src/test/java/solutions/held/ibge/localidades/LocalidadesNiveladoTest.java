package solutions.held.ibge.localidades;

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
import solutions.held.ibge.model.localidades.LocalidadeNivelada;
import solutions.held.ibge.model.localidades.Uf;
import solutions.held.ibge.suporte.CobreRota;
import solutions.held.ibge.suporte.RotaIbge;

/**
 * Testes offline da projeção nivelada ({@code view=nivelado}) e da ordenação server-side
 * ({@code orderBy}) da {@link LocalidadesApi}, com um servidor local devolvendo mapas planos canônicos do
 * IBGE. Verifica a desserialização dos mapas, os acessores tipados de {@link LocalidadeNivelada} (texto,
 * inteiro com guarda de estouro, longo), os valores {@code null}, o recorte territorial e — capturando a
 * URI de cada requisição — que os parâmetros {@code view} e {@code orderBy} são de fato enviados.
 *
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
class LocalidadesNiveladoTest {

    private static final String MUNICIPIO_SP = "{\"municipio-id\":3550308,\"municipio-nome\":\"São Paulo\","
            + "\"microrregiao-id\":35061,\"microrregiao-nome\":\"São Paulo\","
            + "\"mesorregiao-id\":3515,\"mesorregiao-nome\":\"Metropolitana de São Paulo\","
            + "\"regiao-imediata-id\":350001,\"regiao-imediata-nome\":\"São Paulo\","
            + "\"regiao-intermediaria-id\":3501,\"regiao-intermediaria-nome\":\"São Paulo\","
            + "\"UF-id\":35,\"UF-sigla\":\"SP\",\"UF-nome\":\"São Paulo\","
            + "\"regiao-id\":3,\"regiao-sigla\":\"SE\",\"regiao-nome\":\"Sudeste\"}";
    private static final String MUNICIPIO_RJ = "{\"municipio-id\":3304557,\"municipio-nome\":\"Rio de Janeiro\","
            + "\"microrregiao-id\":33018,\"microrregiao-nome\":\"Rio de Janeiro\","
            + "\"mesorregiao-id\":3306,\"mesorregiao-nome\":\"Metropolitana do Rio de Janeiro\","
            + "\"UF-id\":33,\"UF-sigla\":\"RJ\",\"UF-nome\":\"Rio de Janeiro\","
            + "\"regiao-id\":3,\"regiao-sigla\":\"SE\",\"regiao-nome\":\"Sudeste\"}";
    private static final String SUBDISTRITO_RS =
            "{\"subdistrito-id\":43004060506,\"subdistrito-nome\":\"Zona Central\","
                    + "\"distrito-id\":430040605,\"distrito-nome\":\"Alegrete\","
                    + "\"municipio-id\":4300406,\"municipio-nome\":\"Alegrete\","
                    + "\"UF-id\":43,\"UF-sigla\":\"RS\",\"UF-nome\":\"Rio Grande do Sul\","
                    + "\"regiao-id\":4,\"regiao-sigla\":\"S\",\"regiao-nome\":\"Sul\"}";
    private static final String PAIS_AFEGANISTAO = "{\"pais-M49\":4,\"pais-ISO-ALPHA-2\":\"AF\","
            + "\"pais-ISO-ALPHA-3\":\"AFG\",\"pais-nome\":\"Afeganistão\","
            + "\"regiao-intermediaria-M49\":null,\"regiao-intermediaria-nome\":null,"
            + "\"sub-regiao-M49\":34,\"sub-regiao-nome\":\"Ásia meridional\","
            + "\"regiao-M49\":142,\"regiao-nome\":\"Ásia\"}";

    private HttpServer servidor;
    private LocalidadesApi api;
    private volatile URI ultimaUri;

    @BeforeEach
    void preparar() throws IOException {
        Map<String, String> rotas = Map.ofEntries(
                Map.entry("/api/v1/localidades/municipios", "[" + MUNICIPIO_SP + "," + MUNICIPIO_RJ + "]"),
                Map.entry("/api/v1/localidades/estados/33/municipios", "[" + MUNICIPIO_RJ + "]"),
                Map.entry("/api/v1/localidades/subdistritos", "[" + SUBDISTRITO_RS + "]"),
                Map.entry("/api/v1/localidades/paises", "[" + PAIS_AFEGANISTAO + "]"),
                Map.entry("/api/v1/localidades/regioes", "[]"));

        this.servidor = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        this.servidor.createContext("/", this.despachar(rotas));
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
    @CobreRota(RotaIbge.LOCALIDADES_VIEW_NIVELADO)
    @DisplayName("Projeção nivelada: mapa plano com acessores tipados e view=nivelado na URI")
    void listarNivelado() {
        List<LocalidadeNivelada> municipios = this.api.listarNivelado(RecursoNivelavel.MUNICIPIOS);
        Assertions.assertEquals(2, municipios.size());

        LocalidadeNivelada sp = municipios.get(0);
        Assertions.assertEquals(3550308, sp.inteiro("municipio-id").orElseThrow());
        Assertions.assertEquals("São Paulo", sp.texto("municipio-nome").orElseThrow());
        Assertions.assertEquals("SP", sp.texto("UF-sigla").orElseThrow());
        Assertions.assertEquals("Sudeste", sp.texto("regiao-nome").orElseThrow());
        Assertions.assertTrue(sp.chaves().contains("regiao-imediata-id"), "a nivelada funde a divisão de 2017");
        Assertions.assertEquals(
                "3550308", sp.texto("municipio-id").orElseThrow(), "texto() converte número em decimal");
        Assertions.assertEquals(
                List.of("municipio-id", "municipio-nome", "microrregiao-id"),
                sp.chaves().stream().limit(3).toList(),
                "a ordem de inserção das chaves é preservada");

        List<String> parametros = parametrosDe(this.ultimaUri);
        Assertions.assertTrue(parametros.contains("view=nivelado"));
        Assertions.assertTrue(
                parametros.stream().noneMatch(p -> p.startsWith("orderBy")), "sem ordenação quando não pedida");
    }

    @Test
    @CobreRota(RotaIbge.LOCALIDADES_ORDER_BY)
    @DisplayName("Ordenação: orderBy enviado junto de view=nivelado")
    void listarNiveladoOrdenado() {
        this.api.listarNivelado(RecursoNivelavel.MUNICIPIOS, OrdenacaoLocalidade.POR_NOME);
        List<String> parametros = parametrosDe(this.ultimaUri);
        Assertions.assertTrue(parametros.contains("view=nivelado"), "a view nivelada acompanha a ordenação");
        Assertions.assertTrue(parametros.contains("orderBy=nome"));
    }

    @Test
    @DisplayName("Recorte territorial: caminho do escopo e parâmetros combinados")
    void listarNiveladoPorEscopo() {
        List<LocalidadeNivelada> semOrdem = this.api.listarNivelado(RecursoNivelavel.MUNICIPIOS, Escopo.uf(Uf.RJ));
        Assertions.assertEquals("/api/v1/localidades/estados/33/municipios", this.ultimaUri.getPath());
        Assertions.assertTrue(parametrosDe(this.ultimaUri).contains("view=nivelado"));
        Assertions.assertTrue(parametrosDe(this.ultimaUri).stream().noneMatch(p -> p.startsWith("orderBy")));
        Assertions.assertEquals(1, semOrdem.size());
        Assertions.assertEquals("RJ", semOrdem.get(0).texto("UF-sigla").orElseThrow());

        this.api.listarNivelado(RecursoNivelavel.MUNICIPIOS, Escopo.uf(Uf.RJ), OrdenacaoLocalidade.POR_NOME);
        Assertions.assertEquals("/api/v1/localidades/estados/33/municipios", this.ultimaUri.getPath());
        List<String> comOrdem = parametrosDe(this.ultimaUri);
        Assertions.assertTrue(comOrdem.contains("view=nivelado"));
        Assertions.assertTrue(comOrdem.contains("orderBy=nome"));
    }

    @Test
    @DisplayName("Identificador longo (subdistrito) estoura int e é lido por longo()")
    void acessoresNumericos() {
        LocalidadeNivelada sd =
                this.api.listarNivelado(RecursoNivelavel.SUBDISTRITOS).get(0);
        Assertions.assertEquals(43004060506L, sd.longo("subdistrito-id").orElseThrow());
        Assertions.assertTrue(sd.inteiro("subdistrito-id").isEmpty(), "id de 11 dígitos não cabe em int");
        Assertions.assertEquals(430040605, sd.inteiro("distrito-id").orElseThrow(), "id de distrito cabe em int");
        Assertions.assertEquals(430040605L, sd.longo("distrito-id").orElseThrow());
        Assertions.assertEquals("RS", sd.texto("UF-sigla").orElseThrow());
    }

    @Test
    @DisplayName("Valores null são chaves presentes, mas acessores devolvem vazio")
    void valoresNulos() {
        LocalidadeNivelada afeganistao =
                this.api.listarNivelado(RecursoNivelavel.PAISES).get(0);
        Assertions.assertEquals(4, afeganistao.inteiro("pais-M49").orElseThrow());
        Assertions.assertEquals("AF", afeganistao.texto("pais-ISO-ALPHA-2").orElseThrow());
        Assertions.assertTrue(
                afeganistao.chaves().contains("regiao-intermediaria-M49"), "a chave null continua presente");
        Assertions.assertTrue(afeganistao.atributo("regiao-intermediaria-M49").isEmpty());
        Assertions.assertTrue(afeganistao.longo("regiao-intermediaria-M49").isEmpty());
        Assertions.assertTrue(afeganistao.inteiro("regiao-intermediaria-M49").isEmpty(), "chave de valor null é vazia");
        Assertions.assertTrue(afeganistao.texto("regiao-intermediaria-nome").isEmpty());
        Assertions.assertTrue(afeganistao.inteiro("chave-ausente").isEmpty(), "chave ausente também é vazia");
    }

    @Test
    @DisplayName("Lista vazia e guardas de nulidade dos parâmetros")
    void vazioEGuardas() {
        Assertions.assertTrue(this.api.listarNivelado(RecursoNivelavel.REGIOES).isEmpty());
        Assertions.assertThrows(NullPointerException.class, () -> this.api.listarNivelado(null));
        Assertions.assertThrows(
                NullPointerException.class,
                () -> this.api.listarNivelado(RecursoNivelavel.REGIOES, (OrdenacaoLocalidade) null));
        Assertions.assertThrows(
                NullPointerException.class, () -> this.api.listarNivelado(RecursoNivelavel.REGIOES, (Escopo) null));
        Assertions.assertThrows(
                NullPointerException.class,
                () -> this.api.listarNivelado(RecursoNivelavel.REGIOES, null, OrdenacaoLocalidade.POR_NOME));
        Assertions.assertThrows(
                NullPointerException.class,
                () -> this.api.listarNivelado(RecursoNivelavel.REGIOES, Escopo.uf(Uf.RJ), null));
        Assertions.assertThrows(
                NullPointerException.class,
                () -> this.api.listarNivelado(null, Escopo.uf(Uf.RJ), OrdenacaoLocalidade.POR_NOME));
    }

    private static List<String> parametrosDe(URI uri) {
        String query = uri.getRawQuery();
        return query == null || query.isEmpty() ? List.of() : List.of(query.split("&"));
    }

    private HttpHandler despachar(Map<String, String> rotas) {
        return exchange -> {
            this.ultimaUri = exchange.getRequestURI();
            String corpo = rotas.get(exchange.getRequestURI().getPath());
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
