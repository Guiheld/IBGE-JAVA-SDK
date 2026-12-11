package solutions.held.ibge.metadados;

import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import solutions.held.ibge.IbgeClient;
import solutions.held.ibge.model.metadados.Metadado;
import solutions.held.ibge.model.metadados.PeriodoMetadado;
import solutions.held.ibge.model.metadados.PesquisaMetadado;
import solutions.held.ibge.suporte.CobreRota;
import solutions.held.ibge.suporte.RequerIbge;
import solutions.held.ibge.suporte.RotaIbge;

/**
 * Testes contra os endpoints <strong>reais</strong> da sub-API de Metadados. Usa a PAIC (código
 * {@code "AC"}, Pesquisa Anual da Indústria da Construção), cujos metadados são estáveis, para asserções
 * exatas. A API de metadados responde {@code HTTP 520} de forma intermitente; a camada de resiliência da
 * SDK (novas tentativas em 5xx) é quem o absorve.
 *
 * @author Guilherme A. Held
 * @since 11/12/2026
 */
class MetadadosApiAoVivoTest {

    private MetadadosApi api;

    @BeforeEach
    void preparar() {
        this.api = IbgeClient.criar().metadados();
    }

    @Test
    @RequerIbge
    @CobreRota(RotaIbge.METADADOS_PESQUISAS)
    @DisplayName("Pesquisas ao vivo: catálogo não vazio; PAIC (AC) presente com classificações temáticas")
    void listarPesquisas() {
        List<PesquisaMetadado> pesquisas = this.api.listarPesquisas();
        Assertions.assertFalse(pesquisas.isEmpty());
        PesquisaMetadado ac = pesquisas.stream()
                .filter(p -> "AC".equals(p.codigo()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("a pesquisa AC deveria estar no catálogo"));
        Assertions.assertNotNull(ac.nome());
        Assertions.assertFalse(ac.classificacoesTematicas().isEmpty(), "a PAIC tem classificação temática");
    }

    @Test
    @RequerIbge
    @CobreRota(RotaIbge.METADADOS_PERIODOS)
    @DisplayName("Períodos ao vivo da PAIC (AC): não vazio, anos plausíveis")
    void listarPeriodos() {
        List<PeriodoMetadado> periodos = this.api.listarPeriodos("AC");
        Assertions.assertFalse(periodos.isEmpty());
        Assertions.assertTrue(
                periodos.stream().allMatch(p -> p.ano() >= 1990 && p.ano() <= 2100), "anos num intervalo plausível");
    }

    @Test
    @RequerIbge
    @CobreRota(RotaIbge.METADADOS_DETALHE)
    @DisplayName("Metadados ao vivo da PAIC (AC/2003): sigla PAIC, data de início e ocorrência presentes")
    void buscarMetadados() {
        Metadado m = this.api.buscarMetadados("AC", 2003).orElseThrow();
        Assertions.assertEquals("AC", m.codigo());
        Assertions.assertEquals("PAIC", m.sigla());
        Assertions.assertNotNull(m.dataInicio(), "a PAIC tem data de início");
        Assertions.assertFalse(m.classificacoesTematicas().isEmpty());
        Assertions.assertFalse(m.ocorrenciasPesquisa().isEmpty(), "o período traz ao menos uma ocorrência");
    }
}
