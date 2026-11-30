package solutions.held.ibge.nomes;

import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import solutions.held.ibge.IbgeClient;
import solutions.held.ibge.IbgeClientConfig;
import solutions.held.ibge.model.localidades.Uf;
import solutions.held.ibge.model.nomes.Decada;
import solutions.held.ibge.model.nomes.FrequenciaNome;
import solutions.held.ibge.model.nomes.FrequenciaNomeLocalidade;
import solutions.held.ibge.model.nomes.Periodo;
import solutions.held.ibge.model.nomes.RankingNome;
import solutions.held.ibge.model.nomes.Sexo;
import solutions.held.ibge.suporte.CobreRota;
import solutions.held.ibge.suporte.RotaIbge;

/**
 * Testes offline da sub-API de Nomes, com um servidor local devolvendo respostas canônicas do IBGE —
 * cobrindo a série de frequência (com o parse do {@link Periodo}, inclusive a faixa aberta inicial), a
 * consulta de vários nomes (cujo resultado é casado por nome, pois a ordem não acompanha a consulta), a
 * frequência agrupada por UF (achatada), o ranking (com o eco de recorte descartado), a imutabilidade das
 * coleções e as validações locais — e, capturando a URI, que sexo, localidade, década e {@code groupBy}
 * são de fato enviados e que o nome é percent-codificado no caminho.
 *
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
class NomesApiTest {

    private static final String BASE = "/api/v2/censos/nomes";

    private static final String FREQ_MARIA = "[{\"nome\":\"MARIA\",\"sexo\":null,\"localidade\":\"BR\","
            + "\"res\":[{\"periodo\":\"1930[\",\"frequencia\":336477},"
            + "{\"periodo\":\"[1990,2000[\",\"frequencia\":544296}]}]";

    private static final String FREQ_MULTI = "[{\"nome\":\"JOSE\",\"sexo\":\"F\",\"localidade\":\"BR\","
            + "\"res\":[{\"periodo\":\"[1990,2000[\",\"frequencia\":431536}]},"
            + "{\"nome\":\"MARIA\",\"sexo\":\"F\",\"localidade\":\"BR\","
            + "\"res\":[{\"periodo\":\"[1990,2000[\",\"frequencia\":544296}]}]";

    // Entrecala duas UFs com res vazio/nulo entre as válidas: o achatamento deve descartá-las sem bagunçar
    // a ordem das demais (o groupBy ao vivo nunca produz esse caso, então só o offline o cobre).
    private static final String FREQ_UF = "[{\"localidade\":\"33\","
            + "\"res\":[{\"populacao\":16000000,\"frequencia\":752021,\"proporcao\":4700.13}]},"
            + "{\"localidade\":\"11\",\"res\":[]},"
            + "{\"localidade\":\"35\",\"res\":[{\"populacao\":41262199,\"frequencia\":2143232,"
            + "\"proporcao\":5194.18}]},"
            + "{\"localidade\":\"53\",\"res\":null}]";

    private static final String FREQ_JOAO = "[{\"nome\":\"JOAO\",\"sexo\":\"M\",\"localidade\":\"BR\","
            + "\"res\":[{\"periodo\":\"[1990,2000[\",\"frequencia\":273960}]}]";

    private static final String RANKING = "[{\"localidade\":\"33\",\"sexo\":null,"
            + "\"res\":[{\"nome\":\"ANA\",\"frequencia\":44284,\"ranking\":1},"
            + "{\"nome\":\"MARIA\",\"frequencia\":27944,\"ranking\":2}]}]";

    private HttpServer servidor;
    private NomesApi api;
    private volatile URI ultimaUri;

    @BeforeEach
    void preparar() throws IOException {
        this.servidor = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        this.servidor.createContext("/", this.despachar());
        this.servidor.start();
        String base = "http://localhost:" + this.servidor.getAddress().getPort();
        IbgeClientConfig config = IbgeClientConfig.builder()
                .urlBase(base)
                .vazaoPorSegundo(0.0)
                .maxTentativas(1)
                .build();
        this.api = IbgeClient.comConfig(config).nomes();
    }

    @AfterEach
    void encerrar() {
        if (this.servidor != null) {
            this.servidor.stop(0);
        }
    }

    @Test
    @CobreRota(RotaIbge.NOMES_FREQUENCIA)
    @DisplayName("Frequência: série por década, com a faixa aberta inicial e recorte na URI")
    void buscarFrequencia() {
        FrequenciaNome maria = this.api
                .buscarFrequencia("maria", ConsultaNomes.criar().naUf(Uf.RJ).comSexo(Sexo.FEMININO))
                .orElseThrow();
        Assertions.assertEquals("MARIA", maria.nome());
        Assertions.assertEquals("BR", maria.localidade());
        Assertions.assertNull(maria.sexo(), "o eco cru (null) é devolvido — o sexo NÃO é deduzido do recorte");
        Assertions.assertEquals(2, maria.periodos().size());

        Periodo anterior = maria.periodos().get(0).periodo();
        Assertions.assertTrue(anterior.anterior(), "\"1930[\" é a faixa aberta inicial");
        Assertions.assertNull(anterior.inicio());
        Assertions.assertEquals(1930, anterior.fim());
        Assertions.assertEquals(336477L, maria.periodos().get(0).frequencia());

        Periodo decada = maria.periodos().get(1).periodo();
        Assertions.assertFalse(decada.anterior());
        Assertions.assertEquals(1990, decada.inicio());
        Assertions.assertEquals(2000, decada.fim());
        Assertions.assertEquals("[1990,2000[", decada.original());

        List<String> parametros = parametrosDe(this.ultimaUri);
        Assertions.assertTrue(parametros.contains("localidade=33"), "a UF vira localidade=33");
        Assertions.assertTrue(parametros.contains("sexo=F"));
    }

    @Test
    @DisplayName("Nome inexistente vira Optional vazio; nome acentuado é percent-codificado no caminho")
    void buscarFrequenciaAusenteEAcento() {
        Assertions.assertTrue(this.api.buscarFrequencia("xyz").isEmpty(), "sem registros é vazio");

        Assertions.assertTrue(this.api.buscarFrequencia("José").isEmpty());
        Assertions.assertTrue(
                this.ultimaUri.getRawPath().endsWith("/Jos%C3%A9"), "o acento é codificado em UTF-8 no caminho");
    }

    @Test
    @DisplayName("Vários nomes: resultado casado por nome (a ordem não acompanha a consulta) e sexo do enum")
    void listarFrequencias() {
        List<FrequenciaNome> series = this.api.listarFrequencias(
                List.of("maria", "jose"), ConsultaNomes.criar().comSexo(Sexo.FEMININO));
        Assertions.assertEquals(2, series.size());

        FrequenciaNome maria = series.stream()
                .filter(f -> f.nome().equals("MARIA"))
                .findFirst()
                .orElseThrow();
        FrequenciaNome jose =
                series.stream().filter(f -> f.nome().equals("JOSE")).findFirst().orElseThrow();
        Assertions.assertEquals(Sexo.FEMININO, maria.sexo(), "o eco \"F\" vira o enum");
        Assertions.assertEquals(544296L, maria.periodos().get(0).frequencia());
        Assertions.assertEquals(431536L, jose.periodos().get(0).frequencia());

        Assertions.assertTrue(
                this.ultimaUri.getRawPath().endsWith("/maria%7Cjose"),
                "os nomes vão juntos no caminho, com o separador percent-codificado");
    }

    @Test
    @CobreRota(RotaIbge.NOMES_FREQUENCIA_POR_UF)
    @DisplayName("Frequência por UF: detalhe achatado, ordem preservada e groupBy=UF na URI")
    void listarFrequenciasPorUf() {
        List<FrequenciaNomeLocalidade> porUf = this.api.listarFrequenciasPorUf("maria", Sexo.FEMININO);
        Assertions.assertEquals(2, porUf.size(), "as duas UFs com res vazio/nulo são descartadas");

        FrequenciaNomeLocalidade rj = porUf.get(0);
        Assertions.assertEquals("33", rj.localidade());
        Assertions.assertEquals(16000000L, rj.populacao());
        Assertions.assertEquals(752021L, rj.frequencia());
        Assertions.assertEquals(4700.13, rj.proporcao(), 0.0001);
        Assertions.assertEquals("35", porUf.get(1).localidade(), "a ordem das válidas é preservada após o filtro");
        Assertions.assertTrue(
                porUf.stream()
                        .noneMatch(l ->
                                l.localidade().equals("11") || l.localidade().equals("53")),
                "nenhuma UF de res vazio/nulo sobra");

        Assertions.assertTrue(this.ultimaUri.getRawPath().endsWith("/maria"), "o nome vai no caminho");
        List<String> parametros = parametrosDe(this.ultimaUri);
        Assertions.assertTrue(parametros.contains("groupBy=UF"));
        Assertions.assertTrue(parametros.contains("sexo=F"));
    }

    @Test
    @CobreRota(RotaIbge.NOMES_RANKING)
    @DisplayName("Ranking: lista ordenada por posição; década, localidade e sexo na URI")
    void listarRanking() {
        List<RankingNome> ranking = this.api.listarRanking(
                Decada.DE_1990, ConsultaNomes.criar().naUf(Uf.RJ).comSexo(Sexo.FEMININO));
        Assertions.assertEquals(2, ranking.size());
        Assertions.assertEquals("ANA", ranking.get(0).nome());
        Assertions.assertEquals(44284L, ranking.get(0).frequencia());
        Assertions.assertEquals(1, ranking.get(0).ranking());
        Assertions.assertEquals("MARIA", ranking.get(1).nome());
        Assertions.assertEquals(2, ranking.get(1).ranking());

        List<String> parametros = parametrosDe(this.ultimaUri);
        Assertions.assertTrue(parametros.contains("decada=1990"), "DE_1990 vira decada=1990");
        Assertions.assertTrue(parametros.contains("localidade=33"));
        Assertions.assertTrue(parametros.contains("sexo=F"));
    }

    @Test
    @DisplayName("Sexo masculino: enviado como sexo=M e lido de volta no eco \"M\"")
    void sexoMasculino() {
        FrequenciaNome joao = this.api
                .buscarFrequencia("joao", ConsultaNomes.criar().comSexo(Sexo.MASCULINO))
                .orElseThrow();
        Assertions.assertEquals(Sexo.MASCULINO, joao.sexo(), "o eco \"M\" vira MASCULINO");
        Assertions.assertTrue(parametrosDe(this.ultimaUri).contains("sexo=M"), "MASCULINO vira sexo=M");
    }

    @Test
    @DisplayName("Recorte por município: vira localidade=<id> e a última chamada de localidade vence")
    void recorteMunicipio() {
        this.api.listarRanking(ConsultaNomes.criar().naUf(Uf.RJ).noMunicipio(3304557));
        List<String> parametros = parametrosDe(this.ultimaUri);
        Assertions.assertTrue(parametros.contains("localidade=3304557"), "o município vence a UF (última chamada)");
        Assertions.assertFalse(parametros.contains("localidade=33"), "a UF anterior não permanece");
    }

    @Test
    @DisplayName("Ranking sem recorte: consulta vazia não acrescenta query")
    void listarRankingSemRecorte() {
        List<RankingNome> ranking = this.api.listarRanking();
        Assertions.assertEquals(2, ranking.size());
        Assertions.assertNull(this.ultimaUri.getRawQuery(), "sem recorte, a URL do ranking não tem query");
    }

    @Test
    @DisplayName("Coleções devolvidas são imutáveis")
    void imutabilidade() {
        List<RankingNome> ranking = this.api.listarRanking();
        Assertions.assertThrows(UnsupportedOperationException.class, () -> ranking.add(null));

        List<FrequenciaNomeLocalidade> porUf = this.api.listarFrequenciasPorUf("maria");
        Assertions.assertThrows(UnsupportedOperationException.class, () -> porUf.add(null));

        List<FrequenciaNome> series = this.api.listarFrequencias(List.of("maria", "jose"));
        Assertions.assertThrows(
                UnsupportedOperationException.class,
                () -> series.get(0).periodos().add(null));
    }

    @Test
    @DisplayName("Parse de Periodo: intervalo, faixa aberta, rótulo desconhecido e nulo")
    void parsePeriodo() {
        Periodo intervalo = Periodo.de("[1990,2000[");
        Assertions.assertEquals(1990, intervalo.inicio());
        Assertions.assertEquals(2000, intervalo.fim());
        Assertions.assertFalse(intervalo.anterior());
        Assertions.assertEquals("[1990,2000[", intervalo.toString());

        Periodo aberto = Periodo.de("1930[");
        Assertions.assertNull(aberto.inicio());
        Assertions.assertEquals(1930, aberto.fim());
        Assertions.assertTrue(aberto.anterior());

        Periodo desconhecido = Periodo.de("sei la");
        Assertions.assertNull(desconhecido.inicio());
        Assertions.assertNull(desconhecido.fim());
        Assertions.assertFalse(desconhecido.anterior());
        Assertions.assertEquals("sei la", desconhecido.original());

        // O parse casa sobre o rótulo com strip, mas preserva o original cru (com espaços).
        Periodo comEspaco = Periodo.de("  1930[  ");
        Assertions.assertTrue(comEspaco.anterior());
        Assertions.assertEquals(1930, comEspaco.fim());
        Assertions.assertEquals("  1930[  ", comEspaco.original());

        Assertions.assertThrows(NullPointerException.class, () -> Periodo.de(null));
    }

    @Test
    @DisplayName("Validação local: nome nulo/branco/não-letras e injeção de caminho; lista vazia; recorte")
    void validacaoLocal() {
        Assertions.assertThrows(NullPointerException.class, () -> this.api.buscarFrequencia(null));
        Assertions.assertThrows(IllegalArgumentException.class, () -> this.api.buscarFrequencia("   "));
        // Caracteres fora de letras são recusados antes da chamada (barra, pipe → sem injeção/multi-nome).
        Assertions.assertThrows(IllegalArgumentException.class, () -> this.api.buscarFrequencia("ma/ria"));
        Assertions.assertThrows(IllegalArgumentException.class, () -> this.api.buscarFrequencia("maria|jose"));
        Assertions.assertThrows(IllegalArgumentException.class, () -> this.api.listarFrequencias(List.of()));
        Assertions.assertThrows(NullPointerException.class, () -> this.api.listarFrequencias(null));
        Assertions.assertThrows(
                NullPointerException.class, () -> this.api.listarFrequencias(Arrays.asList("maria", null)));
        Assertions.assertThrows(NullPointerException.class, () -> this.api.buscarFrequencia("maria", null));
        Assertions.assertThrows(NullPointerException.class, () -> this.api.listarFrequencias(List.of("maria"), null));

        Assertions.assertThrows(NullPointerException.class, () -> this.api.listarFrequenciasPorUf("maria", null));
        Assertions.assertThrows(NullPointerException.class, () -> this.api.listarRanking((ConsultaNomes) null));
        Assertions.assertThrows(NullPointerException.class, () -> this.api.listarRanking((Decada) null));

        Assertions.assertThrows(
                IllegalArgumentException.class, () -> ConsultaNomes.criar().noMunicipio(0));
        Assertions.assertThrows(
                NullPointerException.class, () -> ConsultaNomes.criar().naUf(null));
        Assertions.assertThrows(
                NullPointerException.class, () -> ConsultaNomes.criar().comSexo(null));
    }

    private static List<String> parametrosDe(URI uri) {
        String query = uri.getRawQuery();
        return query == null || query.isEmpty() ? List.of() : List.of(query.split("&"));
    }

    private HttpHandler despachar() {
        return exchange -> {
            URI uri = exchange.getRequestURI();
            this.ultimaUri = uri;
            String caminho = uri.getPath();
            String query = uri.getRawQuery() == null ? "" : uri.getRawQuery();
            String corpo;
            if (caminho.equals(BASE + "/ranking")) {
                corpo = RANKING;
            } else if (!caminho.startsWith(BASE + "/")) {
                exchange.sendResponseHeaders(404, -1);
                exchange.close();
                return;
            } else if (query.contains("groupBy")) {
                corpo = FREQ_UF;
            } else if (caminho.equals(BASE + "/maria|jose")) {
                corpo = FREQ_MULTI;
            } else if (caminho.equals(BASE + "/maria")) {
                corpo = FREQ_MARIA;
            } else if (caminho.equals(BASE + "/joao")) {
                corpo = FREQ_JOAO;
            } else {
                corpo = "[]";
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
