package solutions.held.ibge.nomes;

import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import solutions.held.ibge.IbgeClient;
import solutions.held.ibge.model.localidades.Uf;
import solutions.held.ibge.model.nomes.Decada;
import solutions.held.ibge.model.nomes.FrequenciaNome;
import solutions.held.ibge.model.nomes.FrequenciaNomeLocalidade;
import solutions.held.ibge.model.nomes.FrequenciaPeriodo;
import solutions.held.ibge.model.nomes.RankingNome;
import solutions.held.ibge.model.nomes.Sexo;
import solutions.held.ibge.suporte.CobreRota;
import solutions.held.ibge.suporte.RequerIbge;
import solutions.held.ibge.suporte.RotaIbge;

/**
 * Testes contra os endpoints <strong>reais</strong> da sub-API de Nomes (Censo). Usa dados congelados do
 * Censo 2010 — o nome MARIA (1º do ranking nacional) e suas frequências históricas — para asserções
 * exatas, além de verificar a normalização de acento, o recorte de fato aplicado (sexo/localidade) e a
 * independência de ordem na consulta de vários nomes.
 *
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
class NomesApiAoVivoTest {

    private NomesApi api;

    @BeforeEach
    void preparar() {
        this.api = IbgeClient.criar().nomes();
    }

    @Test
    @RequerIbge
    @CobreRota(RotaIbge.NOMES_FREQUENCIA)
    @DisplayName("Frequência ao vivo de MARIA: faixa aberta inicial e década de 2000")
    void frequenciaMaria() {
        FrequenciaNome maria = this.api.buscarFrequencia("maria").orElseThrow();
        Assertions.assertEquals("MARIA", maria.nome());
        Assertions.assertEquals("BR", maria.localidade());

        Assertions.assertEquals(336477L, frequenciaNo(maria, "1930["), "nascidas antes de 1930");
        Assertions.assertEquals(1111301L, frequenciaNo(maria, "[2000,2010["), "década de 2000");
        Assertions.assertTrue(maria.periodos().get(0).periodo().anterior(), "a série começa pela faixa aberta");
    }

    @Test
    @RequerIbge
    @DisplayName("Acento normalizado e recorte (sexo/UF) de fato aplicado à série")
    void frequenciaRecorteEAcento() {
        Assertions.assertEquals(
                "JOSE", this.api.buscarFrequencia("josé").orElseThrow().nome(), "o acento é normalizado");

        FrequenciaNome mulheres = this.api
                .buscarFrequencia("maria", ConsultaNomes.criar().comSexo(Sexo.FEMININO))
                .orElseThrow();
        Assertions.assertEquals(334948L, frequenciaNo(mulheres, "1930["), "só MARIA do sexo feminino");

        FrequenciaNome noRio = this.api
                .buscarFrequencia("maria", ConsultaNomes.criar().naUf(Uf.RJ))
                .orElseThrow();
        Assertions.assertEquals("33", noRio.localidade());
        Assertions.assertEquals(32516L, frequenciaNo(noRio, "1930["), "MARIA no Rio, antes de 1930");
    }

    @Test
    @RequerIbge
    @DisplayName("Vários nomes de uma vez: ambos presentes, casados por nome")
    void variosNomes() {
        List<FrequenciaNome> series = this.api.listarFrequencias(List.of("maria", "jose"));
        Assertions.assertEquals(2, series.size());
        Assertions.assertTrue(series.stream().anyMatch(f -> f.nome().equals("MARIA")));
        Assertions.assertTrue(series.stream().anyMatch(f -> f.nome().equals("JOSE")));
    }

    @Test
    @RequerIbge
    @CobreRota(RotaIbge.NOMES_FREQUENCIA_POR_UF)
    @DisplayName("Frequência por UF: as 27 unidades, ordenadas pela proporção")
    void frequenciaPorUf() {
        List<FrequenciaNomeLocalidade> porUf = this.api.listarFrequenciasPorUf("maria");
        Assertions.assertEquals(27, porUf.size(), "as 27 unidades da federação");

        FrequenciaNomeLocalidade topo = porUf.get(0);
        Assertions.assertEquals("22", topo.localidade(), "o Piauí tem a maior proporção de MARIA");
        Assertions.assertTrue(topo.populacao() > 0);
        Assertions.assertTrue(topo.frequencia() > 0);
        Assertions.assertTrue(topo.proporcao() > porUf.get(porUf.size() - 1).proporcao(), "ordenado por proporção");
    }

    @Test
    @RequerIbge
    @CobreRota(RotaIbge.NOMES_RANKING)
    @DisplayName("Ranking nacional: MARIA em 1º, JOSE em 2º")
    void ranking() {
        List<RankingNome> ranking = this.api.listarRanking();
        Assertions.assertEquals(20, ranking.size(), "o IBGE devolve os 20 primeiros");
        Assertions.assertEquals("MARIA", ranking.get(0).nome());
        Assertions.assertEquals(1, ranking.get(0).ranking());
        Assertions.assertEquals(11734129L, ranking.get(0).frequencia());
        Assertions.assertEquals("JOSE", ranking.get(1).nome());
        Assertions.assertEquals(2, ranking.get(1).ranking());
    }

    @Test
    @RequerIbge
    @DisplayName("Ranking recortado: década, UF e sexo")
    void rankingRecortado() {
        Assertions.assertEquals(
                336477L, this.api.listarRanking(Decada.DE_1930).get(0).frequencia(), "MARIA, 1ª na década de 1930");

        List<RankingNome> noRio = this.api.listarRanking(ConsultaNomes.criar().naUf(Uf.RJ));
        Assertions.assertEquals("MARIA", noRio.get(0).nome());
        Assertions.assertEquals(752021L, noRio.get(0).frequencia(), "MARIA, 1ª no Rio de Janeiro");

        List<RankingNome> mulheres =
                this.api.listarRanking(ConsultaNomes.criar().comSexo(Sexo.FEMININO));
        Assertions.assertEquals("MARIA", mulheres.get(0).nome());
        Assertions.assertTrue(
                mulheres.stream().anyMatch(r -> r.nome().equals("ANA")), "ANA está entre os nomes femininos");

        // Sobrecarga combinada (década + recorte) de ponta a ponta contra a API real.
        List<RankingNome> combinado =
                this.api.listarRanking(Decada.DE_1990, ConsultaNomes.criar().naUf(Uf.RJ));
        Assertions.assertEquals(20, combinado.size(), "a sobrecarga combinada responde o top 20");
        Assertions.assertEquals(1, combinado.get(0).ranking());
    }

    private static long frequenciaNo(FrequenciaNome frequencia, String periodo) {
        return frequencia.periodos().stream()
                .filter(p -> p.periodo().original().equals(periodo))
                .map(FrequenciaPeriodo::frequencia)
                .findFirst()
                .orElseThrow(() -> new AssertionError("período ausente: " + periodo));
    }
}
