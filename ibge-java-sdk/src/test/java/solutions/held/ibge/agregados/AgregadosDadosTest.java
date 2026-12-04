package solutions.held.ibge.agregados;

import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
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
import solutions.held.ibge.model.agregados.CategoriaSelecionada;
import solutions.held.ibge.model.agregados.EstadoValor;
import solutions.held.ibge.model.agregados.Observacao;
import solutions.held.ibge.suporte.CobreRota;
import solutions.held.ibge.suporte.RotaIbge;

/**
 * Testes offline do endpoint de dados do SIDRA, com um servidor local devolvendo a estrutura canônica do
 * IBGE — cobrindo o achatamento em {@link Observacao}, a interpretação de todos os sentinelas pelo caminho
 * de achatamento ({@code "-"}&rarr;zero, {@code ".."}/{@code "..."}/{@code "X"}&rarr;ausência, célula nula
 * e rótulo desconhecido), múltiplas classificações numa observação, a visão tabular {@code flat}, o 500
 * traduzido para exceção, a imutabilidade e as validações locais — e, capturando a URI, que o caminho
 * (pipes {@code %7C}, intervalo {@code de-ate}, {@code /variaveis/all}) e os parâmetros ({@code localidades}
 * com níveis e recortes por {@code |}/vírgula codificados, {@code classificacao}, {@code view}) são montados
 * como esperado.
 *
 * @author Guilherme A. Held
 * @since 30/11/2026
 */
class AgregadosDadosTest {

    private static final String DADOS = "[{\"id\":\"63\",\"variavel\":\"IPCA - Variação mensal\",\"unidade\":\"%\","
            + "\"resultados\":[{\"classificacoes\":[{\"id\":\"315\","
            + "\"nome\":\"Geral, grupo, subgrupo, item e subitem\",\"categoria\":{\"7169\":\"Índice geral\"}}],"
            + "\"series\":[{\"localidade\":{\"id\":\"1\",\"nivel\":{\"id\":\"N1\",\"nome\":\"Brasil\"},"
            + "\"nome\":\"Brasil\"},\"serie\":{\"201201\":\"0.56\",\"201202\":\"-\"}},"
            + "{\"localidade\":{\"id\":\"3550308\",\"nivel\":{\"id\":\"N6\",\"nome\":\"Município\"},"
            + "\"nome\":\"São Paulo (SP)\"},\"serie\":{\"201201\":\"...\",\"201202\":\"...\"}}]}]}]";

    // Agregado 2000: uma série com todos os sentinelas, uma célula JSON null e um rótulo desconhecido.
    private static final String DADOS_SENTINELAS = "[{\"id\":\"63\",\"variavel\":\"V\",\"unidade\":\"u\","
            + "\"resultados\":[{\"classificacoes\":[{\"id\":\"315\",\"nome\":\"C\",\"categoria\":{\"7169\":\"cat\"}}],"
            + "\"series\":[{\"localidade\":{\"id\":\"1\",\"nivel\":{\"id\":\"N1\",\"nome\":\"Brasil\"},"
            + "\"nome\":\"Brasil\"},\"serie\":{\"1\":\"-\",\"2\":\"..\",\"3\":\"...\",\"4\":\"X\",\"5\":null,"
            + "\"6\":\"?!\",\"7\":\"12.3\"}}]}]}]";

    // Agregado 2001: um resultado com DUAS classificações (observação cross-classificada).
    private static final String DADOS_MULTICLASS = "[{\"id\":\"109\",\"variavel\":\"Area\",\"unidade\":\"ha\","
            + "\"resultados\":[{\"classificacoes\":[{\"id\":\"81\",\"nome\":\"Produto\","
            + "\"categoria\":{\"2713\":\"Soja\"}},{\"id\":\"82\",\"nome\":\"Cor\",\"categoria\":{\"999\":\"Verde\"}}],"
            + "\"series\":[{\"localidade\":{\"id\":\"1\",\"nivel\":{\"id\":\"N1\",\"nome\":\"Brasil\"},"
            + "\"nome\":\"Brasil\"},\"serie\":{\"2021\":\"100\"}}]}]}]";

    // Agregado 2002: uma variável sem resultados (série vazia).
    private static final String DADOS_VAZIO =
            "[{\"id\":\"63\",\"variavel\":\"V\",\"unidade\":\"u\",\"resultados\":[]}]";

    private static final String FLAT = "[{\"NC\":\"Nível Territorial (Código)\",\"V\":\"Valor\","
            + "\"D2C\":\"Mês (Código)\"},{\"NC\":\"1\",\"V\":\"0.56\",\"D2C\":\"201201\"}]";

    private HttpServer servidor;
    private AgregadosApi api;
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
        this.api = IbgeClient.comConfig(config).agregados();
    }

    @AfterEach
    void encerrar() {
        if (this.servidor != null) {
            this.servidor.stop(0);
        }
    }

    @Test
    @CobreRota(RotaIbge.AGREGADOS_DADOS)
    @DisplayName("Achatamento: 1 variável × 1 classificação × 2 localidades × 2 períodos = 4 observações")
    void listarObservacoes() {
        List<Observacao> obs = this.api.listarObservacoes(ConsultaDados.doAgregado(1419)
                .variavel(63)
                .periodos("201201", "201202")
                .nivel("N1")
                .localidades("N6", 3550308)
                .classificacao(315, 7169));
        Assertions.assertEquals(4, obs.size());

        Observacao brasilJan = observacao(obs, "1", "201201");
        Assertions.assertEquals(63, brasilJan.variavelId());
        Assertions.assertEquals("IPCA - Variação mensal", brasilJan.variavel());
        Assertions.assertEquals("%", brasilJan.unidade());
        Assertions.assertEquals("Brasil", brasilJan.localidade().nome());
        Assertions.assertEquals("N1", brasilJan.localidade().nivel().id());
        Assertions.assertEquals(EstadoValor.PRESENTE, brasilJan.valor().estado());
        Assertions.assertEquals(
                0, new BigDecimal("0.56").compareTo(brasilJan.valor().valor()));
        Assertions.assertEquals("0.56", brasilJan.valor().bruto(), "o texto bruto é preservado");
        Assertions.assertEquals(1, brasilJan.classificacoes().size());
        Assertions.assertEquals(315, brasilJan.classificacoes().get(0).classificacao());
        Assertions.assertEquals(7169, brasilJan.classificacoes().get(0).categoria());
        Assertions.assertEquals(
                "Índice geral", brasilJan.classificacoes().get(0).categoriaNome());

        Observacao brasilFev = observacao(obs, "1", "201202");
        Assertions.assertEquals(EstadoValor.ZERO_ABSOLUTO, brasilFev.valor().estado(), "'-' vira zero absoluto");
        Assertions.assertTrue(brasilFev.valor().presente());
        Assertions.assertEquals(0, BigDecimal.ZERO.compareTo(brasilFev.valor().valor()));

        Observacao spJan = observacao(obs, "3550308", "201201");
        Assertions.assertEquals(EstadoValor.INDISPONIVEL, spJan.valor().estado(), "'...' é ausência");
        Assertions.assertTrue(spJan.valor().ausente());
    }

    @Test
    @DisplayName("Todos os sentinelas pelo achatamento, inclusive célula JSON null (degrada sem quebrar)")
    void sentinelasPeloAchatamento() {
        List<Observacao> obs = this.api.listarObservacoes(
                ConsultaDados.doAgregado(2000).variavel(63).nivel("N1"));
        Assertions.assertEquals(7, obs.size());

        Assertions.assertEquals(
                EstadoValor.ZERO_ABSOLUTO, porPeriodo(obs, "1").valor().estado());
        Assertions.assertTrue(porPeriodo(obs, "1").valor().presente(), "zero absoluto é presente");
        Assertions.assertEquals(
                EstadoValor.NAO_APLICAVEL, porPeriodo(obs, "2").valor().estado());
        Assertions.assertEquals(
                EstadoValor.INDISPONIVEL, porPeriodo(obs, "3").valor().estado());
        Assertions.assertEquals(
                EstadoValor.SIGILOSO, porPeriodo(obs, "4").valor().estado());
        // Célula JSON null: degrada para ausência (DESCONHECIDO), sem derrubar o achatamento inteiro.
        Assertions.assertEquals(
                EstadoValor.DESCONHECIDO, porPeriodo(obs, "5").valor().estado());
        Assertions.assertTrue(porPeriodo(obs, "5").valor().ausente());
        Assertions.assertEquals(
                EstadoValor.DESCONHECIDO, porPeriodo(obs, "6").valor().estado());
        Assertions.assertEquals("?!", porPeriodo(obs, "6").valor().bruto());
        Assertions.assertEquals(
                EstadoValor.PRESENTE, porPeriodo(obs, "7").valor().estado());
        Assertions.assertEquals(
                0, new BigDecimal("12.3").compareTo(porPeriodo(obs, "7").valor().valor()));

        for (String ausente : List.of("2", "3", "4", "5")) {
            Assertions.assertTrue(porPeriodo(obs, ausente).valor().ausente(), "ausência sem número: " + ausente);
        }
    }

    @Test
    @DisplayName("Múltiplas classificações numa observação são preservadas, em ordem")
    void multiplasClassificacoes() {
        List<Observacao> obs = this.api.listarObservacoes(
                ConsultaDados.doAgregado(2001).variavel(109).periodos("2021").nivel("N1"));
        Assertions.assertEquals(1, obs.size());
        List<CategoriaSelecionada> classificacoes = obs.get(0).classificacoes();
        Assertions.assertEquals(2, classificacoes.size());
        Assertions.assertEquals(81, classificacoes.get(0).classificacao());
        Assertions.assertEquals(2713, classificacoes.get(0).categoria());
        Assertions.assertEquals(82, classificacoes.get(1).classificacao());
        Assertions.assertEquals(999, classificacoes.get(1).categoria());
        Assertions.assertEquals("Verde", classificacoes.get(1).categoriaNome());
    }

    @Test
    @DisplayName("Variável com resultados vazios não quebra o achatamento")
    void resultadosVazios() {
        Assertions.assertTrue(this.api
                .listarObservacoes(ConsultaDados.doAgregado(2002).variavel(63).nivel("N1"))
                .isEmpty());
    }

    @Test
    @DisplayName("Consulta inválida offline: HTTP 500 vira IbgeServerException (sem depender da rede)")
    void erro500() {
        Assertions.assertThrows(
                IbgeServerException.class,
                () -> this.api.listarObservacoes(
                        ConsultaDados.doAgregado(500).variavel(63).nivel("N1")));
    }

    @Test
    @DisplayName("URI: caminho /periodos/<p|p>/variaveis/<v> e parâmetros localidades/classificacao")
    void montagemDaUri() {
        this.api.listarObservacoes(ConsultaDados.doAgregado(1419)
                .variavel(63)
                .periodos("201201", "201202")
                .localidades("N6", 3550308)
                .classificacao(315, 7169));
        Assertions.assertTrue(
                this.ultimaUri.getRawPath().endsWith("/api/v3/agregados/1419/periodos/201201%7C201202/variaveis/63"),
                "pipe de lista vai percent-codificado no caminho");
        String query = this.ultimaUri.getRawQuery();
        Assertions.assertTrue(query.contains("localidades=N6%5B3550308%5D"), "colchetes codificados");
        Assertions.assertTrue(query.contains("classificacao=315%5B7169%5D"));
        Assertions.assertFalse(query.contains("view="), "sem view na visão canônica");
    }

    @Test
    @DisplayName("URI: joins múltiplos (variáveis, nível+recorte, vírgula) e classificacao sem categorias = [all]")
    void montagemDeJoins() {
        this.api.listarObservacoes(ConsultaDados.doAgregado(1419)
                .variavel(63, 66)
                .nivel("N1")
                .localidades("N6", 3550308, 3304557)
                .classificacao(315));
        String rawPath = this.ultimaUri.getRawPath();
        String query = this.ultimaUri.getRawQuery();
        Assertions.assertTrue(rawPath.endsWith("/variaveis/63%7C66"), "variáveis juntas por | no caminho");
        Assertions.assertTrue(
                query.contains("localidades=N1%7CN6%5B3550308%2C3304557%5D"),
                "nível e recorte juntos por | ; códigos por vírgula; colchetes codificados");
        Assertions.assertTrue(query.contains("classificacao=315%5Ball%5D"), "sem categorias vira [all]");
    }

    @Test
    @DisplayName("Períodos e intervalo são mutuamente exclusivos: a última chamada vence")
    void periodosEIntervaloExclusivos() {
        this.api.listarObservacoes(ConsultaDados.doAgregado(1419)
                .variavel(63)
                .periodos("201201")
                .intervaloDePeriodos("201201", "201203")
                .nivel("N1"));
        Assertions.assertTrue(
                this.ultimaUri.getRawPath().contains("/periodos/201201-201203/"), "o intervalo substitui a lista");

        this.api.listarObservacoes(ConsultaDados.doAgregado(1419)
                .variavel(63)
                .intervaloDePeriodos("201201", "201203")
                .periodos("201202")
                .nivel("N1"));
        Assertions.assertTrue(
                this.ultimaUri.getRawPath().contains("/periodos/201202/variaveis/"), "a lista substitui o intervalo");
    }

    @Test
    @CobreRota(RotaIbge.AGREGADOS_DADOS)
    @DisplayName("Últimos N períodos: caminho /periodos/-N, exclusivo com lista e intervalo")
    void ultimosPeriodos() {
        this.api.listarObservacoes(
                ConsultaDados.doAgregado(1419).variavel(63).ultimosPeriodos(6).nivel("N1"));
        Assertions.assertTrue(
                this.ultimaUri.getRawPath().endsWith("/agregados/1419/periodos/-6/variaveis/63"),
                "últimos N vira /periodos/-N");

        this.api.listarObservacoes(ConsultaDados.doAgregado(1419)
                .variavel(63)
                .periodos("201201")
                .ultimosPeriodos(6)
                .nivel("N1"));
        Assertions.assertTrue(
                this.ultimaUri.getRawPath().contains("/periodos/-6/"), "ultimosPeriodos substitui a lista");

        this.api.listarObservacoes(ConsultaDados.doAgregado(1419)
                .variavel(63)
                .ultimosPeriodos(6)
                .periodos("201202")
                .nivel("N1"));
        Assertions.assertTrue(
                this.ultimaUri.getRawPath().contains("/periodos/201202/variaveis/"),
                "a lista substitui ultimosPeriodos");

        this.api.listarObservacoes(ConsultaDados.doAgregado(1419)
                .variavel(63)
                .intervaloDePeriodos("201201", "201203")
                .ultimosPeriodos(6)
                .nivel("N1"));
        Assertions.assertTrue(
                this.ultimaUri.getRawPath().contains("/periodos/-6/"), "ultimosPeriodos substitui o intervalo");

        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> ConsultaDados.doAgregado(1419).ultimosPeriodos(0));
        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> ConsultaDados.doAgregado(1419).ultimosPeriodos(-1));
    }

    @Test
    @DisplayName("Sem períodos e sem variáveis: caminho /variaveis/all, nível inteiro em localidades")
    void padroesDeCaminho() {
        this.api.listarObservacoes(ConsultaDados.doAgregado(1419).nivel("N1"));
        Assertions.assertTrue(this.ultimaUri.getRawPath().endsWith("/agregados/1419/variaveis/all"));
        Assertions.assertFalse(this.ultimaUri.getRawPath().contains("/periodos/"), "sem períodos, sem o segmento");
        Assertions.assertTrue(this.ultimaUri.getRawQuery().contains("localidades=N1"));
    }

    @Test
    @CobreRota(RotaIbge.AGREGADOS_DADOS)
    @DisplayName("variaveisPadrao(): caminho /variaveis/allxp; sem ela o default é /variaveis/all")
    void variaveisPadrao() {
        this.api.listarObservacoes(
                ConsultaDados.doAgregado(1419).variaveisPadrao().nivel("N1"));
        Assertions.assertTrue(
                this.ultimaUri.getRawPath().endsWith("/agregados/1419/variaveis/allxp"),
                "variáveis padrão viram allxp");

        this.api.listarObservacoes(ConsultaDados.doAgregado(1419).nivel("N1"));
        Assertions.assertTrue(
                this.ultimaUri.getRawPath().endsWith("/variaveis/all"), "sem a chamada, o default segue all");

        this.api.listarObservacoes(
                ConsultaDados.doAgregado(1419).variavel(63).variaveisPadrao().nivel("N1"));
        Assertions.assertTrue(
                this.ultimaUri.getRawPath().endsWith("/variaveis/63"), "variável específica prevalece sobre allxp");
    }

    @Test
    @CobreRota(RotaIbge.AGREGADOS_DADOS)
    @DisplayName("localidadesNoContexto(): sintaxe N6[N3[...]] e contextos encadeados juntam com |")
    void localidadesContextuais() {
        this.api.listarObservacoes(ConsultaDados.doAgregado(1419).localidadesNoContexto("N6", "N3", 33, 35));
        Assertions.assertTrue(
                this.ultimaUri.getRawQuery().contains("localidades=N6%5BN3%5B33%2C35%5D%5D"),
                "contexto de um nível superior vira N6[N3[...]] codificado");

        this.api.listarObservacoes(ConsultaDados.doAgregado(1419)
                .localidadesNoContexto("N6", "N3", 35)
                .localidadesNoContexto("N6", "N2", 1));
        Assertions.assertTrue(
                this.ultimaUri.getRawQuery().contains("localidades=N6%5BN3%5B35%5D%5D%7CN6%5BN2%5B1%5D%5D"),
                "contextos encadeados juntam-se com | (equivale a N6[N3[35],N2[1]])");
    }

    @Test
    @CobreRota(RotaIbge.AGREGADOS_DADOS_FLAT)
    @DisplayName("Visão flat: devolve o cabeçalho seguido das linhas; view=flat na URI")
    void obterDadosFlat() {
        List<Map<String, Object>> flat = this.api.obterDadosFlat(
                ConsultaDados.doAgregado(1419).variavel(63).nivel("N1"));
        Assertions.assertEquals(2, flat.size());
        Assertions.assertEquals("Valor", flat.get(0).get("V"), "o elemento 0 é o cabeçalho");
        Assertions.assertEquals("0.56", flat.get(1).get("V"), "o elemento 1 é a linha de dados");
        Assertions.assertTrue(this.ultimaUri.getRawQuery().contains("view=flat"));
    }

    @Test
    @DisplayName("Coleções imutáveis e builder imutável (a base não é mutada pelos encadeamentos)")
    void imutabilidade() {
        List<Observacao> obs =
                this.api.listarObservacoes(ConsultaDados.doAgregado(1419).nivel("N1"));
        Assertions.assertThrows(UnsupportedOperationException.class, () -> obs.add(null));
        Assertions.assertThrows(
                UnsupportedOperationException.class,
                () -> obs.get(0).classificacoes().add(null));

        ConsultaDados base = ConsultaDados.doAgregado(1419).nivel("N1");
        base.variavel(63); // descartado: ConsultaDados é imutável
        this.api.listarObservacoes(base);
        Assertions.assertTrue(
                this.ultimaUri.getRawPath().endsWith("/variaveis/all"), "a base não ganhou a variável 63");
    }

    @Test
    @DisplayName("Validação local: agregado/variável/categoria/localidade positivos; período/nível; localidade exigida")
    void validacaoLocal() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> ConsultaDados.doAgregado(0));
        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> ConsultaDados.doAgregado(1419).variavel(-1));
        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> ConsultaDados.doAgregado(1419).periodos("20xx"));
        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> ConsultaDados.doAgregado(1419).nivel("N6/x"));
        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> ConsultaDados.doAgregado(1419).localidades("N6"),
                "sem códigos");
        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> ConsultaDados.doAgregado(1419).localidades("N6", 0),
                "código <= 0");
        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> ConsultaDados.doAgregado(1419).classificacao(0),
                "classificação");
        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> ConsultaDados.doAgregado(1419).classificacao(315, 0),
                "categoria <= 0");

        // localidades é obrigatório: o SIDRA responde 500 sem ele, então a SDK recusa antes da chamada.
        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> this.api.listarObservacoes(ConsultaDados.doAgregado(1419).variavel(63)));
        Assertions.assertThrows(NullPointerException.class, () -> this.api.listarObservacoes(null));

        // As mesmas guardas valem para o escape hatch flat (mesmo montador de URL).
        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> this.api.obterDadosFlat(ConsultaDados.doAgregado(1419).variavel(63)));
        Assertions.assertThrows(NullPointerException.class, () -> this.api.obterDadosFlat(null));
    }

    private static Observacao observacao(List<Observacao> obs, String localidadeId, String periodo) {
        return obs.stream()
                .filter(o ->
                        o.localidade().id().equals(localidadeId) && o.periodo().equals(periodo))
                .findFirst()
                .orElseThrow(() -> new AssertionError("observação ausente: " + localidadeId + "/" + periodo));
    }

    private static Observacao porPeriodo(List<Observacao> obs, String periodo) {
        return obs.stream()
                .filter(o -> o.periodo().equals(periodo))
                .findFirst()
                .orElseThrow(() -> new AssertionError("período ausente: " + periodo));
    }

    private HttpHandler despachar() {
        return exchange -> {
            URI uri = exchange.getRequestURI();
            this.ultimaUri = uri;
            String caminho = uri.getPath();
            String query = uri.getRawQuery() == null ? "" : uri.getRawQuery();
            int status = 200;
            String corpo;
            if (caminho.contains("/500/")) {
                status = 500;
                corpo = "{\"statusCode\":500,\"message\":\"Internal server error\"}";
            } else if (query.contains("view=flat")) {
                corpo = FLAT;
            } else if (caminho.contains("/2000/")) {
                corpo = DADOS_SENTINELAS;
            } else if (caminho.contains("/2001/")) {
                corpo = DADOS_MULTICLASS;
            } else if (caminho.contains("/2002/")) {
                corpo = DADOS_VAZIO;
            } else {
                corpo = DADOS;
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
