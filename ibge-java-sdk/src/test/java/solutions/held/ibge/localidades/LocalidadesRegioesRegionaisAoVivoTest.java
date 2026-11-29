package solutions.held.ibge.localidades;

import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import solutions.held.ibge.IbgeClient;
import solutions.held.ibge.model.localidades.RegiaoImediata;
import solutions.held.ibge.model.localidades.RegiaoIntermediaria;
import solutions.held.ibge.model.localidades.Uf;
import solutions.held.ibge.suporte.CobreRota;
import solutions.held.ibge.suporte.RequerIbge;
import solutions.held.ibge.suporte.RotaIbge;

/**
 * Testes contra os endpoints <strong>reais</strong> das regiões intermediárias e imediatas do IBGE
 * (divisão regional de 2017). Usa o Rio de Janeiro (UF 33, região intermediária 3301) como recorte
 * estável e asserções de forma nas listas completas.
 *
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
class LocalidadesRegioesRegionaisAoVivoTest {

    private LocalidadesApi api;

    @BeforeEach
    void preparar() {
        this.api = IbgeClient.criar().localidades();
    }

    @Test
    @RequerIbge
    @CobreRota({
        RotaIbge.REGIOES_INTERMEDIARIAS_LISTAR,
        RotaIbge.REGIOES_INTERMEDIARIAS_BUSCAR,
        RotaIbge.REGIOES_INTERMEDIARIAS_POR_ESCOPO
    })
    @DisplayName("Regiões intermediárias: lista completa, busca por id e recorte por UF")
    void regioesIntermediarias() {
        List<RegiaoIntermediaria> todas = this.api.listarRegioesIntermediarias();
        Assertions.assertTrue(todas.size() > 100, "o Brasil tem 133 regiões intermediárias");

        RegiaoIntermediaria rj = this.api.buscarRegiaoIntermediaria(3301).orElseThrow();
        Assertions.assertEquals("Rio de Janeiro", rj.nome());
        Assertions.assertEquals("RJ", rj.uf().sigla());
        Assertions.assertTrue(this.api.buscarRegiaoIntermediaria(9999).isEmpty());

        List<RegiaoIntermediaria> doRio = this.api.listarRegioesIntermediarias(Escopo.uf(Uf.RJ));
        Assertions.assertFalse(doRio.isEmpty());
        Assertions.assertTrue(doRio.stream().allMatch(r -> "RJ".equals(r.uf().sigla())));
    }

    @Test
    @RequerIbge
    @CobreRota({
        RotaIbge.REGIOES_IMEDIATAS_LISTAR,
        RotaIbge.REGIOES_IMEDIATAS_BUSCAR,
        RotaIbge.REGIOES_IMEDIATAS_POR_ESCOPO
    })
    @DisplayName("Regiões imediatas: recorte por região intermediária, busca por id e lista completa")
    void regioesImediatas() {
        List<RegiaoImediata> daIntermediaria = this.api.listarRegioesImediatas(Escopo.regiaoIntermediaria(3301));
        Assertions.assertFalse(daIntermediaria.isEmpty());
        Assertions.assertTrue(
                daIntermediaria.stream().allMatch(r -> r.regiaoIntermediaria().id() == 3301));

        int id = daIntermediaria.get(0).id();
        RegiaoImediata encontrada = this.api.buscarRegiaoImediata(id).orElseThrow();
        Assertions.assertEquals("RJ", encontrada.regiaoIntermediaria().uf().sigla());

        Assertions.assertTrue(this.api.listarRegioesImediatas().size() > 400, "o Brasil tem 510 regiões imediatas");
    }
}
