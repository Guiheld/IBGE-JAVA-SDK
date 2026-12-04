package solutions.held.ibge.localidades;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import solutions.held.ibge.IbgeClient;
import solutions.held.ibge.model.localidades.Estado;
import solutions.held.ibge.model.localidades.Mesorregiao;
import solutions.held.ibge.model.localidades.Microrregiao;
import solutions.held.ibge.model.localidades.Regiao;
import solutions.held.ibge.model.localidades.Uf;
import solutions.held.ibge.suporte.CobreRota;
import solutions.held.ibge.suporte.RequerIbge;
import solutions.held.ibge.suporte.RotaIbge;

/**
 * Testes contra os endpoints <strong>reais</strong> de Localidades do IBGE. Asserções exatas para
 * dados estáveis (as 5 regiões, as 27 UFs, São Paulo) e de forma para os volumosos (meso/microrregiões).
 *
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
class LocalidadesApiAoVivoTest {

    private LocalidadesApi api;

    @BeforeEach
    void preparar() {
        this.api = IbgeClient.criar().localidades();
    }

    @Test
    @RequerIbge
    @CobreRota(RotaIbge.REGIOES_LISTAR)
    @DisplayName("Lista as 5 grandes regiões")
    void listarRegioes() {
        List<Regiao> regioes = this.api.listarRegioes();
        Assertions.assertEquals(5, regioes.size());
        Set<String> siglas = regioes.stream().map(Regiao::sigla).collect(Collectors.toSet());
        Assertions.assertEquals(Set.of("N", "NE", "SE", "S", "CO"), siglas);
    }

    @Test
    @RequerIbge
    @CobreRota(RotaIbge.REGIOES_BUSCAR)
    @DisplayName("Busca a região Sudeste")
    void buscarRegiao() {
        Regiao sudeste = this.api.buscarRegiao(3).orElseThrow();
        Assertions.assertEquals("Sudeste", sudeste.nome());
        Assertions.assertTrue(this.api.buscarRegiao(99).isEmpty());
    }

    @Test
    @RequerIbge
    @CobreRota(RotaIbge.ESTADOS_LISTAR)
    @DisplayName("Lista as 27 UFs")
    void listarEstados() {
        List<Estado> estados = this.api.listarEstados();
        Assertions.assertEquals(27, estados.size());
        Estado sp = estados.stream()
                .filter(estado -> "SP".equals(estado.sigla()))
                .findFirst()
                .orElseThrow();
        Assertions.assertEquals("SE", sp.regiao().sigla());
    }

    @Test
    @RequerIbge
    @CobreRota(RotaIbge.ESTADOS_POR_ESCOPO)
    @DisplayName("Lista UFs por recorte (a região Sudeste tem 4 UFs)")
    void listarEstadosPorEscopo() {
        List<Estado> sudeste = this.api.listarEstados(Escopo.regiao(3));
        Assertions.assertEquals(4, sudeste.size());
        Assertions.assertTrue(
                sudeste.stream().allMatch(e -> "SE".equals(e.regiao().sigla())));
    }

    @Test
    @RequerIbge
    @CobreRota(RotaIbge.ESTADOS_BUSCAR)
    @DisplayName("Busca São Paulo por Uf e trata inexistente")
    void buscarEstado() {
        Estado sp = this.api.buscarEstado(Uf.SP).orElseThrow();
        Assertions.assertEquals(35, sp.id());
        Assertions.assertEquals("São Paulo", sp.nome());
        Assertions.assertTrue(this.api.buscarEstado(99).isEmpty());
    }

    @Test
    @RequerIbge
    @CobreRota(RotaIbge.MESORREGIOES_LISTAR)
    @DisplayName("Lista mesorregiões com aninhamento")
    void listarMesorregioes() {
        List<Mesorregiao> mesos = this.api.listarMesorregioes();
        Assertions.assertFalse(mesos.isEmpty());
        Mesorregiao primeira = mesos.get(0);
        Assertions.assertNotNull(primeira.uf());
        Assertions.assertNotNull(primeira.uf().regiao());
    }

    @Test
    @RequerIbge
    @CobreRota(RotaIbge.MESORREGIOES_BUSCAR)
    @DisplayName("Busca uma mesorregião real por id")
    void buscarMesorregiao() {
        int id = this.api.listarMesorregioes().get(0).id();
        Assertions.assertTrue(this.api.buscarMesorregiao(id).isPresent());
    }

    @Test
    @RequerIbge
    @CobreRota(RotaIbge.MESORREGIOES_POR_ESCOPO)
    @DisplayName("Lista mesorregiões por recorte (UF e região)")
    void listarMesorregioesPorEscopo() {
        List<Mesorregiao> doRio = this.api.listarMesorregioes(Escopo.uf(Uf.RJ));
        Assertions.assertFalse(doRio.isEmpty());
        Assertions.assertTrue(doRio.stream().allMatch(m -> "RJ".equals(m.uf().sigla())));
        Assertions.assertFalse(this.api.listarMesorregioes(Escopo.regiao(3)).isEmpty());
    }

    @Test
    @RequerIbge
    @CobreRota(RotaIbge.MICRORREGIOES_LISTAR)
    @DisplayName("Lista microrregiões com aninhamento completo")
    void listarMicrorregioes() {
        List<Microrregiao> micros = this.api.listarMicrorregioes();
        Assertions.assertFalse(micros.isEmpty());
        Microrregiao primeira = micros.get(0);
        Assertions.assertNotNull(primeira.mesorregiao());
        Assertions.assertNotNull(primeira.mesorregiao().uf());
    }

    @Test
    @RequerIbge
    @CobreRota(RotaIbge.MICRORREGIOES_BUSCAR)
    @DisplayName("Busca uma microrregião real por id")
    void buscarMicrorregiao() {
        int id = this.api.listarMicrorregioes().get(0).id();
        Assertions.assertTrue(this.api.buscarMicrorregiao(id).isPresent());
    }

    @Test
    @RequerIbge
    @CobreRota(RotaIbge.MICRORREGIOES_POR_ESCOPO)
    @DisplayName("Lista microrregiões por recorte (UF e mesorregião)")
    void listarMicrorregioesPorEscopo() {
        List<Microrregiao> doRio = this.api.listarMicrorregioes(Escopo.uf(Uf.RJ));
        Assertions.assertFalse(doRio.isEmpty());
        Assertions.assertTrue(
                doRio.stream().allMatch(m -> "RJ".equals(m.mesorregiao().uf().sigla())));

        int meso = doRio.get(0).mesorregiao().id();
        List<Microrregiao> daMeso = this.api.listarMicrorregioes(Escopo.mesorregiao(meso));
        Assertions.assertFalse(daMeso.isEmpty());
        Assertions.assertTrue(daMeso.stream().allMatch(m -> m.mesorregiao().id() == meso));
    }
}
