package solutions.held.ibge.pesquisas;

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
import solutions.held.ibge.model.pesquisas.ColocacaoRanking;
import solutions.held.ibge.model.pesquisas.Indicador;
import solutions.held.ibge.model.pesquisas.Pesquisa;
import solutions.held.ibge.model.pesquisas.RankingPesquisa;
import solutions.held.ibge.model.pesquisas.ResultadoLocalidade;
import solutions.held.ibge.suporte.CobreRota;
import solutions.held.ibge.suporte.RotaIbge;

/**
 * Testes offline da sub-API de Pesquisas, com um servidor local devolvendo respostas canônicas do IBGE —
 * cobrindo o catálogo, a busca por id (e o {@code HTTP 500} para pesquisa inexistente), os períodos, a
 * árvore recursiva de indicadores, o achatamento dos resultados por localidade (com {@code notas} de valor
 * nulo), a imutabilidade e a validação local. Captura a URI para conferir o período no caminho e os
 * colchetes percent-codificados do segmento de localidades.
 *
 * @author Guilherme A. Held
 * @since 04/12/2026
 */
class PesquisasApiTest {

    private static final String BASE = "/api/v1/pesquisas";
    private static final String ERRO_500 = "__500__";

    private static final String PERIODO_2017 = "{\"fonte\":[\"IBGE, MUNIC 2017\"],\"nota\":[],\"periodo\":\"2017\","
            + "\"versao\":1,\"publicacao\":\"08/01/2016 12:13:06\"}";
    private static final String PESQUISA_1 = "{\"id\":1,\"nome\":\"MUNIC - Perfil dos Municípios\","
            + "\"descricao\":\"Perfil dos Municípios Brasileiros\",\"contexto\":\"10\",\"observacao\":\"obs\","
            + "\"periodos\":[" + PERIODO_2017 + "]}";
    private static final String INDICADORES = "[{\"id\":74454,\"posicao\":\"1\",\"indicador\":\"INFORMAÇÕES DO "
            + "PREFEITO\",\"classe\":null,\"children\":[{\"id\":74455,\"posicao\":\"1.1\","
            + "\"indicador\":\"Em exercício do mandato em 2016\",\"classe\":\"I\","
            + "\"unidade\":{\"id\":\"%\",\"classe\":\"N\",\"multiplicador\":1},\"children\":[],"
            + "\"nota\":[{\"periodo\":\"2017\",\"notas\":[\"nota do indicador\"]}],"
            + "\"fonte\":[{\"periodo\":\"2017\",\"fontes\":[\"fonte do indicador\"]}]}],\"nota\":[]}]";
    private static final String RESULTADOS = "[{\"id\":74455,\"res\":[{\"localidade\":\"355030\","
            + "\"res\":{\"2017\":\"Não\"},\"notas\":{\"2017\":null}}]}]";
    private static final String RESULTADOS_MULTI = "[{\"id\":74455,\"res\":["
            + "{\"localidade\":\"355030\",\"res\":{\"2017\":\"Não\"},\"notas\":{\"2017\":null}},"
            + "{\"localidade\":\"330455\",\"res\":{\"2017\":\"Sim\"},\"notas\":{\"2017\":null}}]}]";
    // Envelope de ranking: id do indicador como texto (coagido a int), unidade proporcional (classe P, com
    // proporcao e sufixo) e colocações onde o empate (#3 e #4) compartilha o mesmo ranking.
    private static final String RANKING = "[{\"indicador\":\"74457\",\"periodo\":\"2017\",\"contexto\":\"BR\","
            + "\"unidade\":{\"id\":\"óbitos\",\"classe\":\"P\",\"multiplicador\":1,\"proporcao\":100000,"
            + "\"sufixo\":\"habitantes\"},\"res\":["
            + "{\"#\":1,\"ranking\":1,\"localidade\":\"260420\",\"res\":\"88\"},"
            + "{\"#\":2,\"ranking\":2,\"localidade\":\"351990\",\"res\":\"87\"},"
            + "{\"#\":3,\"ranking\":3,\"localidade\":\"231020\",\"res\":\"85\"},"
            + "{\"#\":4,\"ranking\":3,\"localidade\":\"292910\",\"res\":\"85\"}]}]";

    private HttpServer servidor;
    private PesquisasApi api;
    private volatile URI ultimaUri;

    @BeforeEach
    void preparar() throws IOException {
        Map<String, String> rotas = Map.ofEntries(
                Map.entry(BASE, "[" + PESQUISA_1 + "]"),
                Map.entry(BASE + "/1", PESQUISA_1),
                Map.entry(BASE + "/99999", ERRO_500),
                Map.entry(BASE + "/1/periodos", "[" + PERIODO_2017 + "]"),
                Map.entry(BASE + "/1/periodos/2017/indicadores", INDICADORES),
                Map.entry(BASE + "/1/periodos/2017/indicadores/74455/resultados/N6[3550308]", RESULTADOS),
                Map.entry(BASE + "/1/periodos/2017/indicadores/74455/resultados/N6", RESULTADOS),
                Map.entry(BASE + "/1/periodos/2017/indicadores/74455/resultados/N6[3550308,3304557]", RESULTADOS_MULTI),
                Map.entry(BASE + "/46/periodos/2017-2018/indicadores", INDICADORES),
                Map.entry(BASE + "/1/periodos/2017-2018/indicadores/74455/resultados/N1", RESULTADOS),
                Map.entry(BASE + "/1/periodos/2017/indicadores/74457/ranking", RANKING));

        this.servidor = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        this.servidor.createContext("/", this.despachar(rotas));
        this.servidor.start();
        String base = "http://localhost:" + this.servidor.getAddress().getPort();
        IbgeClientConfig config = IbgeClientConfig.builder()
                .urlBase(base)
                .vazaoPorSegundo(0.0)
                .maxTentativas(1)
                .build();
        this.api = IbgeClient.comConfig(config).pesquisas();
    }

    @AfterEach
    void encerrar() {
        if (this.servidor != null) {
            this.servidor.stop(0);
        }
    }

    @Test
    @CobreRota({RotaIbge.PESQUISAS_LISTAR, RotaIbge.PESQUISAS_BUSCAR})
    @DisplayName("Catálogo e busca: a pesquisa 1 (MUNIC) com os seus períodos embutidos")
    void pesquisas() {
        List<Pesquisa> catalogo = this.api.listarPesquisas();
        Assertions.assertEquals(1, catalogo.size());
        Assertions.assertEquals(1, catalogo.get(0).id());
        Assertions.assertEquals("10", catalogo.get(0).contexto());
        Assertions.assertEquals(1, catalogo.get(0).periodos().size());
        Assertions.assertEquals("2017", catalogo.get(0).periodos().get(0).periodo());

        Pesquisa p = this.api.buscarPesquisa(1).orElseThrow();
        Assertions.assertEquals("MUNIC - Perfil dos Municípios", p.nome());
        Assertions.assertEquals(1, p.periodos().get(0).versao());
        Assertions.assertTrue(p.periodos().get(0).fonte().contains("IBGE, MUNIC 2017"));
    }

    @Test
    @DisplayName("Pesquisa inexistente: o IBGE responde 500, propagado como IbgeServerException")
    void buscarPesquisaInexistente() {
        Assertions.assertThrows(IbgeServerException.class, () -> this.api.buscarPesquisa(99999));
    }

    @Test
    @CobreRota(RotaIbge.PESQUISAS_PERIODOS)
    @DisplayName("Períodos: código, versão e data de publicação")
    void periodos() {
        var periodos = this.api.listarPeriodos(1);
        Assertions.assertEquals(1, periodos.size());
        Assertions.assertEquals("2017", periodos.get(0).periodo());
        Assertions.assertEquals(1, periodos.get(0).versao());
        Assertions.assertEquals("08/01/2016 12:13:06", periodos.get(0).publicacao());
    }

    @Test
    @CobreRota(RotaIbge.PESQUISAS_INDICADORES)
    @DisplayName("Indicadores: árvore recursiva (pai com classe nula, folha com classe e nota); período na URI")
    void indicadores() {
        List<Indicador> arvore = this.api.listarIndicadores(1, "2017");
        Assertions.assertEquals(1, arvore.size());

        Indicador raiz = arvore.get(0);
        Assertions.assertEquals(74454, raiz.id());
        Assertions.assertEquals("1", raiz.posicao());
        Assertions.assertNull(raiz.classe(), "o nó agrupador tem classe nula");
        Assertions.assertEquals(1, raiz.children().size());

        Indicador folha = raiz.children().get(0);
        Assertions.assertEquals(74455, folha.id());
        Assertions.assertEquals("1.1", folha.posicao());
        Assertions.assertEquals("I", folha.classe());
        Assertions.assertEquals(1, folha.nota().size(), "a nota é agrupada por período");
        Assertions.assertEquals("2017", folha.nota().get(0).periodo());
        Assertions.assertEquals(
                List.of("nota do indicador"), folha.nota().get(0).notas());
        Assertions.assertTrue(folha.children().isEmpty());

        Assertions.assertNotNull(folha.unidade(), "a folha tem unidade de medida");
        Assertions.assertEquals("%", folha.unidade().id());
        Assertions.assertEquals("N", folha.unidade().classe());
        Assertions.assertEquals(1, folha.unidade().multiplicador());
        Assertions.assertNull(raiz.unidade(), "o nó agrupador não tem unidade");

        Assertions.assertEquals(1, folha.fonte().size(), "a fonte é agrupada por período");
        Assertions.assertEquals("2017", folha.fonte().get(0).periodo());
        Assertions.assertEquals(
                List.of("fonte do indicador"), folha.fonte().get(0).fontes());
        Assertions.assertTrue(raiz.fonte().isEmpty(), "o nó agrupador não tem fonte");

        Assertions.assertTrue(this.ultimaUri.getRawPath().endsWith("/1/periodos/2017/indicadores"));
    }

    @Test
    @CobreRota(RotaIbge.PESQUISAS_RESULTADOS)
    @DisplayName("Resultados: achatados por localidade, valor e nota (nula); colchetes codificados na URI")
    void resultados() {
        List<ResultadoLocalidade> resultados = this.api.consultarResultados(1, "2017", 74455, "N6", 3550308);
        Assertions.assertEquals(1, resultados.size());

        ResultadoLocalidade r = resultados.get(0);
        Assertions.assertEquals("355030", r.localidade());
        Assertions.assertEquals("Não", r.valores().get("2017"));
        Assertions.assertTrue(r.notas().containsKey("2017"), "a chave da nota está presente");
        Assertions.assertNull(r.notas().get("2017"), "o valor da nota é nulo");
        Assertions.assertTrue(
                this.ultimaUri.getRawPath().endsWith("/resultados/N6%5B3550308%5D"), "colchetes codificados");

        // Sem códigos: o nível inteiro, sem colchetes.
        this.api.consultarResultados(1, "2017", 74455, "N6");
        Assertions.assertTrue(this.ultimaUri.getRawPath().endsWith("/resultados/N6"));
    }

    @Test
    @DisplayName("Resultados com várias localidades: vírgula percent-codificada e mais de um resultado")
    void resultadosMultiplasLocalidades() {
        List<ResultadoLocalidade> r = this.api.consultarResultados(1, "2017", 74455, "N6", 3550308, 3304557);
        Assertions.assertEquals(2, r.size());
        Assertions.assertTrue(
                this.ultimaUri.getRawPath().endsWith("/resultados/N6%5B3550308%2C3304557%5D"), "vírgula codificada");
    }

    @Test
    @CobreRota(RotaIbge.PESQUISAS_RANKING)
    @DisplayName("Ranking: colocações ordenadas (empate compartilha ranking), unidade proporcional e período na URI")
    void ranking() {
        RankingPesquisa ranking = this.api.consultarRanking(1, "2017", 74457).orElseThrow();
        Assertions.assertEquals(74457, ranking.indicador(), "o id do indicador vem como texto no fio, coagido a int");
        Assertions.assertEquals("2017", ranking.periodo());
        Assertions.assertEquals("BR", ranking.contexto());
        Assertions.assertEquals(4, ranking.colocacoes().size());

        ColocacaoRanking primeiro = ranking.colocacoes().get(0);
        Assertions.assertEquals(1, primeiro.posicao());
        Assertions.assertEquals(1, primeiro.ranking());
        Assertions.assertEquals("260420", primeiro.localidade());
        Assertions.assertEquals("88", primeiro.valor());

        // Empate: a 4ª colocação ocupa a posição 4, mas compartilha o ranking 3 com a 3ª.
        ColocacaoRanking empatada = ranking.colocacoes().get(3);
        Assertions.assertEquals(4, empatada.posicao());
        Assertions.assertEquals(3, empatada.ranking());

        // Unidade proporcional (classe P): proporcao e sufixo são preservados.
        Assertions.assertEquals("P", ranking.unidade().classe());
        Assertions.assertEquals(100000, ranking.unidade().proporcao());
        Assertions.assertEquals("habitantes", ranking.unidade().sufixo());

        Assertions.assertThrows(
                UnsupportedOperationException.class, () -> ranking.colocacoes().add(null));
        Assertions.assertTrue(this.ultimaUri.getRawPath().endsWith("/1/periodos/2017/indicadores/74457/ranking"));
    }

    @Test
    @DisplayName("Período com hífen (intervalo) é aceito, não rejeitado, e vai ao caminho")
    void periodoComHifen() {
        Assertions.assertFalse(
                this.api.listarIndicadores(46, "2017-2018").isEmpty(), "um intervalo é um período válido");
        Assertions.assertTrue(this.ultimaUri.getRawPath().endsWith("/46/periodos/2017-2018/indicadores"));

        this.api.consultarResultados(1, "2017-2018", 74455, "N1");
        Assertions.assertTrue(this.ultimaUri.getRawPath().contains("/periodos/2017-2018/"), "o hífen vai no caminho");
    }

    @Test
    @DisplayName("Coleções devolvidas são imutáveis")
    void imutabilidade() {
        List<Pesquisa> catalogo = this.api.listarPesquisas();
        Assertions.assertThrows(UnsupportedOperationException.class, () -> catalogo.add(null));

        Indicador raiz = this.api.listarIndicadores(1, "2017").get(0);
        Assertions.assertThrows(
                UnsupportedOperationException.class, () -> raiz.children().add(null));
        Indicador folha = raiz.children().get(0);
        Assertions.assertThrows(
                UnsupportedOperationException.class, () -> folha.nota().add(null));
        Assertions.assertThrows(
                UnsupportedOperationException.class,
                () -> folha.nota().get(0).notas().add("x"));
        Assertions.assertThrows(
                UnsupportedOperationException.class, () -> folha.fonte().add(null));

        ResultadoLocalidade r =
                this.api.consultarResultados(1, "2017", 74455, "N6", 3550308).get(0);
        Assertions.assertThrows(
                UnsupportedOperationException.class, () -> r.valores().put("x", "y"));
        Assertions.assertThrows(
                UnsupportedOperationException.class, () -> r.notas().put("x", "y"));
    }

    @Test
    @DisplayName("Validação local: códigos positivos; período/nível não nulos, em branco ou com injeção")
    void validacaoLocal() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> this.api.buscarPesquisa(0));
        Assertions.assertThrows(IllegalArgumentException.class, () -> this.api.listarPeriodos(-1));
        Assertions.assertThrows(NullPointerException.class, () -> this.api.listarIndicadores(1, null));
        Assertions.assertThrows(IllegalArgumentException.class, () -> this.api.listarIndicadores(1, "   "));
        Assertions.assertThrows(IllegalArgumentException.class, () -> this.api.listarIndicadores(1, "20/17"));
        Assertions.assertThrows(IllegalArgumentException.class, () -> this.api.consultarResultados(1, "2017", 0, "N6"));
        Assertions.assertThrows(
                IllegalArgumentException.class, () -> this.api.consultarResultados(1, "2017", 74455, "N6/x"));
        Assertions.assertThrows(
                IllegalArgumentException.class, () -> this.api.consultarResultados(1, "2017", 74455, "N6", 0));
        // guardas também em consultarResultados: nível nulo/branco, período nulo; e pesquisa não-positiva
        // nos dois métodos que a recebem como String de caminho.
        Assertions.assertThrows(NullPointerException.class, () -> this.api.consultarResultados(1, "2017", 74455, null));
        Assertions.assertThrows(
                IllegalArgumentException.class, () -> this.api.consultarResultados(1, "2017", 74455, "   "));
        Assertions.assertThrows(NullPointerException.class, () -> this.api.consultarResultados(1, null, 74455, "N6"));
        Assertions.assertThrows(IllegalArgumentException.class, () -> this.api.listarIndicadores(0, "2017"));
        Assertions.assertThrows(
                IllegalArgumentException.class, () -> this.api.consultarResultados(0, "2017", 74455, "N6"));
        // mesmas guardas no ranking: pesquisa e indicador positivos, período não nulo.
        Assertions.assertThrows(IllegalArgumentException.class, () -> this.api.consultarRanking(0, "2017", 74457));
        Assertions.assertThrows(IllegalArgumentException.class, () -> this.api.consultarRanking(1, "2017", 0));
        Assertions.assertThrows(NullPointerException.class, () -> this.api.consultarRanking(1, null, 74457));
    }

    private HttpHandler despachar(Map<String, String> rotas) {
        return exchange -> {
            URI uri = exchange.getRequestURI();
            this.ultimaUri = uri;
            String corpo = rotas.get(uri.getPath());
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
