package solutions.held.ibge.agregados;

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
import solutions.held.ibge.exception.IbgeServerException;
import solutions.held.ibge.model.agregados.LocalidadeAgregado;
import solutions.held.ibge.model.agregados.MetadadosAgregado;
import solutions.held.ibge.model.agregados.PeriodoAgregado;
import solutions.held.ibge.model.agregados.PesquisaAgregados;
import solutions.held.ibge.suporte.CobreRota;
import solutions.held.ibge.suporte.RotaIbge;

/**
 * Testes offline da sub-API de Agregados (SIDRA), com um servidor local devolvendo respostas canônicas do
 * IBGE — cobrindo o catálogo (com o código do agregado coagido de texto para inteiro), o catálogo filtrado
 * (parâmetros de query), os metadados completos (periodicidade, níveis territoriais, variáveis e
 * classificações com exceções de sumarização), os períodos, as localidades por nível (inclusive nível
 * inexistente), a validação local do código do agregado e a tradução do {@code HTTP 500} do IBGE para
 * agregado inexistente.
 *
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
class AgregadosApiTest {

    private static final String ERRO_500 = "__500__";

    private static final String CATALOGO = "[{\"id\":\"IA\",\"nome\":\"Índice Nacional de Preços ao Consumidor Amplo\","
            + "\"agregados\":[{\"id\":\"1419\",\"nome\":\"IPCA - Variação mensal, acumulada no ano\"},"
            + "{\"id\":\"7060\",\"nome\":\"IPCA - Variação mensal (a partir de 2020)\"}]}]";

    private static final String METADADOS_1419 = "{\"id\":1419,\"nome\":\"IPCA - Variação mensal\","
            + "\"URL\":\"https://sidra.ibge.gov.br/tabela/1419\","
            + "\"pesquisa\":\"Índice Nacional de Preços ao Consumidor Amplo\",\"assunto\":\"Índices de preços\","
            + "\"periodicidade\":{\"frequencia\":\"mensal\",\"inicio\":201201,\"fim\":201912},"
            + "\"nivelTerritorial\":{\"Administrativo\":[\"N1\",\"N6\",\"N7\"],\"Especial\":[],\"IBGE\":[]},"
            + "\"variaveis\":[{\"id\":63,\"nome\":\"IPCA - Variação mensal\",\"unidade\":\"%\",\"sumarizacao\":[]},"
            + "{\"id\":66,\"nome\":\"IPCA - Variação acumulada no ano\",\"unidade\":\"%\","
            + "\"sumarizacao\":[\"nivelTerritorial\"]}],"
            + "\"classificacoes\":[{\"id\":315,\"nome\":\"Geral, grupo, subgrupo, item e subitem\","
            + "\"sumarizacao\":{\"status\":true,\"excecao\":[183,214]},"
            + "\"categorias\":[{\"id\":7169,\"nome\":\"Índice geral\",\"unidade\":null,\"nivel\":-1}]}]}";

    private static final String PERIODOS = "[{\"id\":\"201201\",\"literals\":[\"janeiro 2012\",\"janeiro de 2012\"],"
            + "\"modificacao\":\"10/02/2012\"},{\"id\":\"201202\",\"literals\":[\"fevereiro 2012\"],"
            + "\"modificacao\":\"17/07/2013\"}]";

    private static final String LOCALIDADES_N1 =
            "[{\"id\":\"1\",\"nome\":\"Brasil\"," + "\"nivel\":{\"id\":\"N1\",\"nome\":\"Brasil\"}}]";
    private static final String LOCALIDADES_MULTI = "[{\"id\":\"1\",\"nome\":\"Brasil\","
            + "\"nivel\":{\"id\":\"N1\",\"nome\":\"Brasil\"}},{\"id\":\"33\",\"nome\":\"Rio de Janeiro\","
            + "\"nivel\":{\"id\":\"N3\",\"nome\":\"Unidade da Federação\"}}]";

    private HttpServer servidor;
    private AgregadosApi api;
    private volatile URI ultimaUri;

    @BeforeEach
    void preparar() throws IOException {
        Map<String, String> rotas = Map.ofEntries(
                Map.entry("/api/v3/agregados", CATALOGO),
                Map.entry("/api/v3/agregados/1419/metadados", METADADOS_1419),
                Map.entry("/api/v3/agregados/1419/periodos", PERIODOS),
                Map.entry("/api/v3/agregados/1419/localidades/N1", LOCALIDADES_N1),
                Map.entry("/api/v3/agregados/1419/localidades/N1|N3", LOCALIDADES_MULTI),
                Map.entry("/api/v3/agregados/1419/localidades/N999", "[]"),
                Map.entry("/api/v3/agregados/2/metadados", ""),
                Map.entry("/api/v3/agregados/999999999/metadados", ERRO_500));

        this.servidor = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        this.servidor.createContext("/", this.despachar(rotas));
        this.servidor.start();
        String base = "http://localhost:" + this.servidor.getAddress().getPort();
        IbgeClientConfig config = IbgeClientConfig.builder()
                .urlBase(base)
                .vazaoPorSegundo(0.0)
                .maxTentativas(1)
                .build();
        this.api = IbgeClient.comConfig(config).agregados();
    }

    @AfterEach
    void encerrar() {
        if (this.servidor != null) {
            this.servidor.stop(0);
        }
    }

    @Test
    @CobreRota(RotaIbge.AGREGADOS_LISTAR)
    @DisplayName("Catálogo: pesquisa com agregados; código textual coagido para inteiro")
    void listarAgregados() {
        List<PesquisaAgregados> catalogo = this.api.listarAgregados();
        Assertions.assertEquals(1, catalogo.size());
        PesquisaAgregados ipca = catalogo.get(0);
        Assertions.assertEquals("IA", ipca.id());
        Assertions.assertEquals(2, ipca.agregados().size());
        Assertions.assertEquals(1419, ipca.agregados().get(0).id(), "o código textual \"1419\" vira int");
        Assertions.assertTrue(ipca.agregados().get(0).nome().contains("IPCA"));
        Assertions.assertNull(this.ultimaUri.getRawQuery(), "catálogo sem filtro não gera query string");
    }

    @Test
    @CobreRota(RotaIbge.AGREGADOS_FILTROS)
    @DisplayName("Catálogo filtrado: periodo/assunto/classificacao/periodicidade/nivel vão como query")
    void listarAgregadosFiltrado() {
        List<PesquisaAgregados> catalogo = this.api.listarAgregados(FiltroAgregados.criar()
                .periodo("P5[202001]")
                .assunto(70)
                .classificacao(12896)
                .periodicidade("P5")
                .nivel("N6"));
        Assertions.assertEquals(1, catalogo.size(), "o corpo (fixture) é o mesmo; o que muda é a query");

        String query = this.ultimaUri.getRawQuery();
        Assertions.assertNotNull(query);
        Assertions.assertTrue(query.contains("periodo=P5%5B202001%5D"), "colchetes do período codificados");
        Assertions.assertTrue(query.contains("assunto=70"));
        Assertions.assertTrue(query.contains("classificacao=12896"));
        Assertions.assertTrue(query.contains("periodicidade=P5"));
        Assertions.assertTrue(query.contains("nivel=N6"));
    }

    @Test
    @DisplayName("Validação do filtro: numéricos positivos e periodicidade/nível alfanuméricos")
    void validacaoFiltro() {
        Assertions.assertThrows(
                IllegalArgumentException.class, () -> FiltroAgregados.criar().assunto(0));
        Assertions.assertThrows(
                IllegalArgumentException.class, () -> FiltroAgregados.criar().classificacao(-1));
        Assertions.assertThrows(
                IllegalArgumentException.class, () -> FiltroAgregados.criar().periodicidade("P 5"));
        Assertions.assertThrows(
                IllegalArgumentException.class, () -> FiltroAgregados.criar().nivel("N6/x"));
        Assertions.assertThrows(
                IllegalArgumentException.class, () -> FiltroAgregados.criar().periodo("   "));
        Assertions.assertThrows(
                NullPointerException.class, () -> FiltroAgregados.criar().nivel(null));
        Assertions.assertThrows(NullPointerException.class, () -> this.api.listarAgregados((FiltroAgregados) null));
    }

    @Test
    @CobreRota(RotaIbge.AGREGADOS_METADADOS)
    @DisplayName("Metadados: periodicidade, níveis, variáveis e classificações com exceções")
    void buscarMetadados() {
        MetadadosAgregado m = this.api.buscarMetadados(1419).orElseThrow();
        Assertions.assertEquals(1419, m.id());
        Assertions.assertEquals("https://sidra.ibge.gov.br/tabela/1419", m.url(), "o campo URL é mapeado");
        Assertions.assertEquals("mensal", m.periodicidade().frequencia());
        Assertions.assertEquals(201201, m.periodicidade().inicio());
        Assertions.assertEquals(201912, m.periodicidade().fim());
        Assertions.assertEquals(List.of("N1", "N6", "N7"), m.nivelTerritorial().get("Administrativo"));
        Assertions.assertTrue(m.nivelTerritorial().get("Especial").isEmpty());
        Assertions.assertEquals(
                List.of("Administrativo", "Especial", "IBGE"),
                m.nivelTerritorial().keySet().stream().toList(),
                "a ordem das chaves do nivelTerritorial é preservada");

        Assertions.assertEquals(2, m.variaveis().size());
        Assertions.assertEquals(63, m.variaveis().get(0).id());
        Assertions.assertEquals("IPCA - Variação mensal", m.variaveis().get(0).nome());
        Assertions.assertEquals("%", m.variaveis().get(0).unidade());
        Assertions.assertTrue(m.variaveis().get(0).sumarizacao().isEmpty());
        Assertions.assertEquals(66, m.variaveis().get(1).id());
        Assertions.assertEquals(
                List.of("nivelTerritorial"), m.variaveis().get(1).sumarizacao());

        Assertions.assertEquals(1, m.classificacoes().size());
        Assertions.assertEquals(315, m.classificacoes().get(0).id());
        Assertions.assertTrue(m.classificacoes().get(0).sumarizacao().status());
        Assertions.assertEquals(
                List.of(183, 214), m.classificacoes().get(0).sumarizacao().excecao());
        Assertions.assertEquals(
                7169, m.classificacoes().get(0).categorias().get(0).id());
        Assertions.assertEquals(
                "Índice geral", m.classificacoes().get(0).categorias().get(0).nome());
        Assertions.assertEquals(
                -1, m.classificacoes().get(0).categorias().get(0).nivel());
        Assertions.assertNull(m.classificacoes().get(0).categorias().get(0).unidade());
    }

    @Test
    @DisplayName("Coleções devolvidas são imutáveis (lista do transporte, mapa e listas internas)")
    void imutabilidade() {
        List<PeriodoAgregado> periodos = this.api.listarPeriodos(1419);
        Assertions.assertThrows(UnsupportedOperationException.class, () -> periodos.add(null));

        MetadadosAgregado m = this.api.buscarMetadados(1419).orElseThrow();
        Assertions.assertThrows(
                UnsupportedOperationException.class, () -> m.nivelTerritorial().put("X", List.of()));
        Assertions.assertThrows(
                UnsupportedOperationException.class,
                () -> m.nivelTerritorial().get("Administrativo").add("N9"));
        Assertions.assertThrows(
                UnsupportedOperationException.class,
                () -> m.classificacoes().get(0).categorias().add(null));
        Assertions.assertThrows(
                UnsupportedOperationException.class,
                () -> m.classificacoes().get(0).sumarizacao().excecao().add(0));
    }

    @Test
    @DisplayName("Corpo vazio no metadados vira Optional vazio")
    void metadadosCorpoVazio() {
        Assertions.assertTrue(this.api.buscarMetadados(2).isEmpty());
    }

    @Test
    @DisplayName("Agregado inexistente: o IBGE responde 500, propagado como IbgeServerException")
    void metadadosInexistente() {
        Assertions.assertThrows(IbgeServerException.class, () -> this.api.buscarMetadados(999999999));
    }

    @Test
    @CobreRota(RotaIbge.AGREGADOS_PERIODOS)
    @DisplayName("Períodos: id, rótulos e data de modificação")
    void listarPeriodos() {
        List<PeriodoAgregado> periodos = this.api.listarPeriodos(1419);
        Assertions.assertEquals(2, periodos.size());
        Assertions.assertEquals("201201", periodos.get(0).id());
        Assertions.assertTrue(periodos.get(0).literals().contains("janeiro 2012"));
        Assertions.assertEquals("10/02/2012", periodos.get(0).modificacao());
    }

    @Test
    @CobreRota(RotaIbge.AGREGADOS_LOCALIDADES)
    @DisplayName("Localidades por nível (Brasil) e nível inexistente vira lista vazia")
    void listarLocalidades() {
        List<LocalidadeAgregado> brasil = this.api.listarLocalidades(1419, "N1");
        Assertions.assertEquals(1, brasil.size());
        Assertions.assertEquals("1", brasil.get(0).id());
        Assertions.assertEquals("Brasil", brasil.get(0).nome());
        Assertions.assertEquals("N1", brasil.get(0).nivel().id());
        Assertions.assertEquals("Brasil", brasil.get(0).nivel().nome());

        Assertions.assertTrue(this.api.listarLocalidades(1419, "N999").isEmpty(), "nível inexistente é vazio");
    }

    @Test
    @CobreRota(RotaIbge.AGREGADOS_LOCALIDADES)
    @DisplayName("Localidades multi-nível: N1|N3 numa só chamada; pipe codificado no caminho")
    void listarLocalidadesMultiNivel() {
        List<LocalidadeAgregado> loc = this.api.listarLocalidades(1419, "N1", "N3");
        Assertions.assertEquals(2, loc.size());
        Assertions.assertEquals("N1", loc.get(0).nivel().id());
        Assertions.assertEquals("N3", loc.get(1).nivel().id());
        Assertions.assertTrue(
                this.ultimaUri.getRawPath().endsWith("/localidades/N1%7CN3"), "níveis juntos por | codificado");
    }

    @Test
    @DisplayName("Validação local: código não positivo, nível em branco/nulo/inválido")
    void validacaoLocal() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> this.api.buscarMetadados(0));
        Assertions.assertThrows(IllegalArgumentException.class, () -> this.api.buscarMetadados(-1));
        Assertions.assertThrows(IllegalArgumentException.class, () -> this.api.listarPeriodos(0));
        Assertions.assertThrows(IllegalArgumentException.class, () -> this.api.listarPeriodos(-1));
        Assertions.assertThrows(IllegalArgumentException.class, () -> this.api.listarLocalidades(0, "N1"));
        Assertions.assertThrows(IllegalArgumentException.class, () -> this.api.listarLocalidades(-1, "N1"));
        Assertions.assertThrows(IllegalArgumentException.class, () -> this.api.listarLocalidades(1419, "   "));
        // Nível com caracteres de caminho é recusado antes da chamada (não redireciona a requisição).
        Assertions.assertThrows(IllegalArgumentException.class, () -> this.api.listarLocalidades(1419, "../periodos"));
        // A sobrecarga de vários níveis valida cada nível com o mesmo critério.
        Assertions.assertThrows(IllegalArgumentException.class, () -> this.api.listarLocalidades(1419, "N6", "../x"));

        NullPointerException npe =
                Assertions.assertThrows(NullPointerException.class, () -> this.api.listarLocalidades(1419, null));
        Assertions.assertTrue(npe.getMessage().contains("nivel"), "a guarda explícita de nulo tem mensagem");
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
            int status = 200;
            if (ERRO_500.equals(corpo)) {
                status = 500;
                corpo = "{\"statusCode\":500,\"message\":\"Internal server error\"}";
            }
            byte[] bytes = corpo.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(status, bytes.length);
            try (OutputStream saida = exchange.getResponseBody()) {
                saida.write(bytes);
            }
        };
    }
}
