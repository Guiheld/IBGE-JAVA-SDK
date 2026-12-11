package solutions.held.ibge.metadados;

import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import solutions.held.ibge.IbgeClient;
import solutions.held.ibge.IbgeClientConfig;
import solutions.held.ibge.model.metadados.Metadado;
import solutions.held.ibge.model.metadados.OcorrenciaPesquisa;
import solutions.held.ibge.model.metadados.PeriodoMetadado;
import solutions.held.ibge.model.metadados.PesquisaMetadado;
import solutions.held.ibge.suporte.CobreRota;
import solutions.held.ibge.suporte.RotaIbge;

/**
 * Testes offline da sub-API de Metadados, com um servidor local devolvendo a estrutura canônica do IBGE —
 * cobrindo a montagem dos caminhos ({@code /pesquisas}, {@code /pesquisas/{p}/periodos},
 * {@code /{p}/{ano}[/{mes}/{ordem}]}), o mapeamento snake_case, a data brasileira {@code dd/MM/yyyy} em
 * {@link LocalDate} (com vazio &rarr; null), as listas imutáveis e as validações locais.
 *
 * @author Guilherme A. Held
 * @since 11/12/2026
 */
class MetadadosApiTest {

    private static final String PESQUISAS =
            "[{\"codigo\":\"AC\",\"nome\":\"Pesquisa Anual da Indústria da Construção\",\"nome_ingles\":null,"
                    + "\"situacao\":\"Ativa\",\"categoria\":\"Estrutural\",\"periodicidade_coleta\":\"Anual\","
                    + "\"periodicidade_divulgacao\":\"Anual\",\"classificacoes_tematicas\":[{\"nome\":\"Construção\","
                    + "\"nome_ingles\":\"Construction\",\"descricao\":\"d\",\"descricao_ingles\":null,"
                    + "\"dominio\":\"Estatísticas econômicas\",\"dominio_ingles\":\"Economic statistics\"}]},"
                    + "{\"codigo\":\"AA\",\"nome\":\"PeNSE\",\"situacao\":\"Ativa\",\"categoria\":\"Especial\","
                    + "\"periodicidade_coleta\":\"Eventual\",\"periodicidade_divulgacao\":\"Eventual\","
                    + "\"classificacoes_tematicas\":[]}]";

    private static final String PERIODOS =
            "[{\"ano\":2002,\"mes\":0,\"ordem_periodo\":0,\"nome_ocorrencia\":\"PAIC - 2002\","
                    + "\"nome_ocorrencia_ingles\":null},{\"ano\":2024,\"mes\":0,\"ordem_periodo\":0,"
                    + "\"nome_ocorrencia\":\"PAIC - 2024\",\"nome_ocorrencia_ingles\":null}]";

    private static final String METADADO =
            "{\"codigo\":\"AC\",\"nome\":\"Pesquisa Anual da Indústria da Construção\",\"situacao\":\"Ativa\","
                    + "\"situacao_ingles\":\"Active\",\"categoria\":\"Estrutural\",\"categoria_ingles\":\"Structural\","
                    + "\"tipo\":\"Pesquisa de empresas\",\"area\":\"Estatísticos\",\"sigla\":\"PAIC\","
                    + "\"data_inicio\":\"01/01/1990\",\"data_desativacao\":\"\","
                    + "\"url_sidra\":\"https://sidra.ibge.gov.br/pesquisa/paic\",\"url_concla\":null,"
                    + "\"periodicidade_coleta\":\"Anual\",\"periodicidade_divulgacao\":\"Anual\","
                    + "\"classificacoes_tematicas\":[{\"nome\":\"Construção\",\"dominio\":\"Estatísticas econômicas\"}],"
                    + "\"ocorrencias_pesquisa\":[{\"sigla\":\"PAIC\",\"data_inicio_coleta\":\"\",\"objetivo\":\"obj\","
                    + "\"metodologia\":\"met\",\"instituicoes_responsaveis\":[{\"nome\":\"IBGE\",\"nome_ingles\":null}],"
                    + "\"instrumentos_coleta\":[{\"nome\":\"Questionário\",\"nome_ingles\":null,\"link\":\"http://x\"}],"
                    + "\"unidades_informante\":[],\"ocorrencias_variavel\":[],\"ano\":2003,\"mes\":0,"
                    + "\"ordem_periodo\":0,\"nome_ocorrencia\":\"PAIC - 2003\"}]}";

    private HttpServer servidor;
    private MetadadosApi api;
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
        this.api = IbgeClient.comConfig(config).metadados();
    }

    @AfterEach
    void encerrar() {
        if (this.servidor != null) {
            this.servidor.stop(0);
        }
    }

    @Test
    @CobreRota(RotaIbge.METADADOS_PESQUISAS)
    @DisplayName("listarPesquisas: catálogo com classificações temáticas; caminho /metadados/pesquisas")
    void listarPesquisas() {
        List<PesquisaMetadado> pesquisas = this.api.listarPesquisas();
        Assertions.assertEquals(2, pesquisas.size());
        Assertions.assertTrue(this.ultimaUri.getRawPath().endsWith("/api/v2/metadados/pesquisas"));

        PesquisaMetadado ac = pesquisas.get(0);
        Assertions.assertEquals("AC", ac.codigo());
        Assertions.assertEquals("Estrutural", ac.categoria());
        Assertions.assertEquals(1, ac.classificacoesTematicas().size());
        Assertions.assertEquals(
                "Construção", ac.classificacoesTematicas().get(0).nome());
        Assertions.assertTrue(pesquisas.get(1).classificacoesTematicas().isEmpty(), "lista ausente/null vira vazia");
    }

    @Test
    @CobreRota(RotaIbge.METADADOS_PERIODOS)
    @DisplayName("listarPeriodos: ordem_periodo mapeado; caminho /metadados/pesquisas/{p}/periodos")
    void listarPeriodos() {
        List<PeriodoMetadado> periodos = this.api.listarPeriodos("AC");
        Assertions.assertEquals(2, periodos.size());
        Assertions.assertTrue(this.ultimaUri.getRawPath().endsWith("/api/v2/metadados/pesquisas/AC/periodos"));
        Assertions.assertEquals(2002, periodos.get(0).ano());
        Assertions.assertEquals(0, periodos.get(0).ordemPeriodo());
        Assertions.assertEquals("PAIC - 2002", periodos.get(0).nomeOcorrencia());
    }

    @Test
    @CobreRota(RotaIbge.METADADOS_DETALHE)
    @DisplayName("buscarMetadados: objeto único; data BR→LocalDate (vazio→null); ocorrências e listas")
    void buscarMetadados() {
        Metadado m = this.api.buscarMetadados("AC", 2003).orElseThrow();
        Assertions.assertTrue(this.ultimaUri.getRawPath().endsWith("/api/v2/metadados/AC/2003"));
        Assertions.assertEquals("PAIC", m.sigla());
        Assertions.assertEquals("Pesquisa de empresas", m.tipo());
        Assertions.assertEquals(LocalDate.of(1990, 1, 1), m.dataInicio(), "data dd/MM/yyyy vira LocalDate");
        Assertions.assertNull(m.dataDesativacao(), "data vazia vira null");
        Assertions.assertEquals(1, m.classificacoesTematicas().size());
        Assertions.assertEquals(1, m.ocorrenciasPesquisa().size());

        OcorrenciaPesquisa occ = m.ocorrenciasPesquisa().get(0);
        Assertions.assertEquals("obj", occ.objetivo());
        Assertions.assertNull(occ.dataInicioColeta(), "data de coleta vazia vira null");
        Assertions.assertEquals("IBGE", occ.instituicoesResponsaveis().get(0).nome());
        Assertions.assertEquals("http://x", occ.instrumentosColeta().get(0).link());
        Assertions.assertEquals(2003, occ.ano());
        Assertions.assertTrue(occ.unidadesInformante().isEmpty(), "lista vazia preservada");
        Assertions.assertTrue(occ.periodosReferencia().isEmpty(), "lista ausente/null vira vazia");
    }

    @Test
    @DisplayName("buscarMetadados com mês e ordem: caminho /metadados/{p}/{ano}/{mes}/{ordem}")
    void buscarMetadadosComMesEOrdem() {
        this.api.buscarMetadados("AC", 2003, 0, 0);
        Assertions.assertTrue(this.ultimaUri.getRawPath().endsWith("/api/v2/metadados/AC/2003/0/0"));
    }

    @Test
    @DisplayName("Validação local: pesquisa alfanumérica e não em branco; ano positivo; mês/ordem não negativos")
    void validacaoLocal() {
        Assertions.assertThrows(NullPointerException.class, () -> this.api.listarPeriodos(null));
        Assertions.assertThrows(IllegalArgumentException.class, () -> this.api.listarPeriodos("  "));
        Assertions.assertThrows(
                IllegalArgumentException.class, () -> this.api.buscarMetadados("A/C", 2003), "não alfanumérico");
        Assertions.assertThrows(IllegalArgumentException.class, () -> this.api.buscarMetadados("AC", 0), "ano <= 0");
        Assertions.assertThrows(
                IllegalArgumentException.class, () -> this.api.buscarMetadados("AC", 2003, -1, 0), "mês < 0");
        Assertions.assertThrows(
                IllegalArgumentException.class, () -> this.api.buscarMetadados("AC", 2003, 0, -1), "ordem < 0");
    }

    private HttpHandler despachar() {
        return exchange -> {
            URI uri = exchange.getRequestURI();
            this.ultimaUri = uri;
            String caminho = uri.getPath();
            String corpo;
            if (caminho.endsWith("/pesquisas")) {
                corpo = PESQUISAS;
            } else if (caminho.endsWith("/periodos")) {
                corpo = PERIODOS;
            } else {
                corpo = METADADO;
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
