package solutions.held.ibge.pesquisas;

import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import solutions.held.ibge.IbgeClient;
import solutions.held.ibge.model.pesquisas.ColocacaoRanking;
import solutions.held.ibge.model.pesquisas.Indicador;
import solutions.held.ibge.model.pesquisas.PeriodoPesquisa;
import solutions.held.ibge.model.pesquisas.Pesquisa;
import solutions.held.ibge.model.pesquisas.RankingPesquisa;
import solutions.held.ibge.model.pesquisas.ResultadoLocalidade;
import solutions.held.ibge.suporte.CobreRota;
import solutions.held.ibge.suporte.RequerIbge;
import solutions.held.ibge.suporte.RotaIbge;

/**
 * Testes contra os endpoints <strong>reais</strong> da sub-API de Pesquisas. Usa a MUNIC (pesquisa
 * {@code 1}), período {@code 2017} e o indicador {@code 74455} ("Estava em exercício do mandato de
 * prefeito… em 2016"), cujo resultado para o município de São Paulo ({@code 355030}) é um dado congelado
 * ({@code "Não"}).
 *
 * @author Guilherme A. Held
 * @since 04/12/2026
 */
class PesquisasApiAoVivoTest {

    private PesquisasApi api;

    @BeforeEach
    void preparar() {
        this.api = IbgeClient.criar().pesquisas();
    }

    @Test
    @RequerIbge
    @CobreRota({RotaIbge.PESQUISAS_LISTAR, RotaIbge.PESQUISAS_BUSCAR})
    @DisplayName("Catálogo ao vivo: dezenas de pesquisas, a MUNIC (1) presente e buscável")
    void catalogoEBusca() {
        List<Pesquisa> catalogo = this.api.listarPesquisas();
        Assertions.assertTrue(catalogo.size() > 10, "o IBGE cataloga dezenas de pesquisas");
        Assertions.assertTrue(catalogo.stream().anyMatch(p -> p.id() == 1), "a MUNIC (1) está no catálogo");

        Pesquisa munic = this.api.buscarPesquisa(1).orElseThrow();
        Assertions.assertEquals(1, munic.id());
        Assertions.assertTrue(munic.nome().contains("Perfil"));
        Assertions.assertFalse(munic.periodos().isEmpty());
    }

    @Test
    @RequerIbge
    @CobreRota(RotaIbge.PESQUISAS_PERIODOS)
    @DisplayName("Períodos ao vivo da MUNIC: 2017 está entre eles")
    void periodos() {
        List<PeriodoPesquisa> periodos = this.api.listarPeriodos(1);
        Assertions.assertFalse(periodos.isEmpty());
        Assertions.assertTrue(periodos.stream().anyMatch(p -> "2017".equals(p.periodo())));
    }

    @Test
    @RequerIbge
    @CobreRota(RotaIbge.PESQUISAS_INDICADORES)
    @DisplayName("Indicadores ao vivo (MUNIC 2017): árvore com nós que têm filhos")
    void indicadores() {
        List<Indicador> arvore = this.api.listarIndicadores(1, "2017");
        Assertions.assertFalse(arvore.isEmpty());
        Assertions.assertTrue(
                arvore.stream().anyMatch(i -> !i.children().isEmpty()), "há indicadores agrupadores com filhos");

        // Pega a deriva do fio do campo `nota`: achar um nó com nota não vazia e assertir a sua forma
        // (período + notas), não só que a árvore desserializou.
        Indicador comNota = acharComNota(arvore);
        Assertions.assertNotNull(comNota, "algum indicador tem nota agrupada por período");
        Assertions.assertFalse(comNota.nota().get(0).periodo().isBlank());
        Assertions.assertFalse(comNota.nota().get(0).notas().isEmpty());
    }

    @Test
    @RequerIbge
    @DisplayName("Período com hífen (POF 2017-2018) é aceito, e o indicador traz unidade de medida")
    void periodoComHifenEUnidade() {
        List<Indicador> arvore = this.api.listarIndicadores(46, "2017-2018");
        Assertions.assertFalse(arvore.isEmpty(), "o intervalo 2017-2018 da POF é aceito (bug do hífen corrigido)");

        Indicador comUnidade = acharComUnidade(arvore);
        Assertions.assertNotNull(comUnidade, "a POF tem indicadores com unidade de medida");
        Assertions.assertFalse(comUnidade.unidade().id().isBlank());
        Assertions.assertTrue(comUnidade.unidade().multiplicador() > 0);
    }

    private static Indicador acharComNota(List<Indicador> nos) {
        for (Indicador no : nos) {
            if (!no.nota().isEmpty()) {
                return no;
            }
            Indicador achado = acharComNota(no.children());
            if (achado != null) {
                return achado;
            }
        }
        return null;
    }

    private static Indicador acharComUnidade(List<Indicador> nos) {
        for (Indicador no : nos) {
            if (no.unidade() != null) {
                return no;
            }
            Indicador achado = acharComUnidade(no.children());
            if (achado != null) {
                return achado;
            }
        }
        return null;
    }

    @Test
    @RequerIbge
    @CobreRota(RotaIbge.PESQUISAS_RESULTADOS)
    @DisplayName("Resultados ao vivo: indicador 74455 em São Paulo (355030), 2017 = Não")
    void resultados() {
        List<ResultadoLocalidade> resultados = this.api.consultarResultados(1, "2017", 74455, "N6", 3550308);
        Assertions.assertEquals(1, resultados.size());

        ResultadoLocalidade sp = resultados.get(0);
        Assertions.assertEquals("355030", sp.localidade());
        Assertions.assertEquals("Não", sp.valores().get("2017"));
    }

    @Test
    @RequerIbge
    @CobreRota(RotaIbge.PESQUISAS_RANKING)
    @DisplayName("Ranking ao vivo (MUNIC 2017, indicador 74457): topo 260420 = 88; empates compartilham ranking")
    void ranking() {
        RankingPesquisa ranking = this.api.consultarRanking(1, "2017", 74457).orElseThrow();
        Assertions.assertEquals(74457, ranking.indicador());
        Assertions.assertEquals("2017", ranking.periodo());
        Assertions.assertTrue(ranking.colocacoes().size() > 1000, "o ranking cobre milhares de municípios");

        ColocacaoRanking topo = ranking.colocacoes().get(0);
        Assertions.assertEquals(1, topo.posicao());
        Assertions.assertEquals(1, topo.ranking());
        Assertions.assertEquals("260420", topo.localidade());
        Assertions.assertEquals("88", topo.valor());

        // Empate congelado: a 4ª colocação ocupa a posição 4 mas compartilha o ranking 3 com a 3ª.
        ColocacaoRanking empatada = ranking.colocacoes().get(3);
        Assertions.assertEquals(4, empatada.posicao());
        Assertions.assertEquals(3, empatada.ranking());
    }
}
