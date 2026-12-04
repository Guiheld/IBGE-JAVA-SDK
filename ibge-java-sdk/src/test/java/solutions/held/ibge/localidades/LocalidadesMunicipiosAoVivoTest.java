package solutions.held.ibge.localidades;

import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import solutions.held.ibge.IbgeClient;
import solutions.held.ibge.model.localidades.Distrito;
import solutions.held.ibge.model.localidades.Municipio;
import solutions.held.ibge.model.localidades.Subdistrito;
import solutions.held.ibge.model.localidades.Uf;
import solutions.held.ibge.suporte.CobreRota;
import solutions.held.ibge.suporte.RequerIbge;
import solutions.held.ibge.suporte.RotaIbge;

/**
 * Testes contra os endpoints <strong>reais</strong> de municípios, distritos e subdistritos do IBGE.
 * Usa recortes pequenos (Roraima, Rio de Janeiro) nas listas por escopo e asserções de forma nas
 * listas completas (volumosas).
 *
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
class LocalidadesMunicipiosAoVivoTest {

    private LocalidadesApi api;

    @BeforeEach
    void preparar() {
        this.api = IbgeClient.criar().localidades();
    }

    @Test
    @RequerIbge
    @CobreRota({RotaIbge.MUNICIPIOS_LISTAR, RotaIbge.MUNICIPIOS_BUSCAR, RotaIbge.MUNICIPIOS_POR_ESCOPO})
    @DisplayName("Municípios: lista completa, busca por id e recorte por UF")
    void municipios() {
        List<Municipio> todos = this.api.listarMunicipios();
        Assertions.assertTrue(todos.size() > 5000, "o Brasil tem ~5570 municípios");

        Municipio sp = this.api.buscarMunicipio(3550308L).orElseThrow();
        Assertions.assertEquals("São Paulo", sp.nome());
        Assertions.assertEquals("SP", sp.microrregiao().mesorregiao().uf().sigla());
        Assertions.assertNotNull(sp.regiaoImediata().regiaoIntermediaria().uf());
        Assertions.assertTrue(this.api.buscarMunicipio(9999999L).isEmpty());

        List<Municipio> roraima = this.api.listarMunicipios(Escopo.uf(Uf.RR));
        Assertions.assertFalse(roraima.isEmpty());
        Assertions.assertTrue(roraima.stream()
                .allMatch(municipio ->
                        "RR".equals(municipio.microrregiao().mesorregiao().uf().sigla())));
    }

    @Test
    @RequerIbge
    @CobreRota({RotaIbge.DISTRITOS_LISTAR, RotaIbge.DISTRITOS_BUSCAR, RotaIbge.DISTRITOS_POR_ESCOPO})
    @DisplayName("Distritos: recorte por UF, busca por id e lista completa")
    void distritos() {
        List<Distrito> deRoraima = this.api.listarDistritos(Escopo.uf(Uf.RR));
        Assertions.assertFalse(deRoraima.isEmpty());
        Assertions.assertEquals(
                "RR",
                deRoraima.get(0).municipio().microrregiao().mesorregiao().uf().sigla());

        long id = deRoraima.get(0).id();
        Assertions.assertTrue(this.api.buscarDistrito(id).isPresent());

        Assertions.assertTrue(this.api.listarDistritos().size() > 9000, "o Brasil tem mais de 10 mil distritos");
    }

    @Test
    @RequerIbge
    @CobreRota({RotaIbge.SUBDISTRITOS_LISTAR, RotaIbge.SUBDISTRITOS_BUSCAR, RotaIbge.SUBDISTRITOS_POR_ESCOPO})
    @DisplayName("Subdistritos: recorte por UF, busca por id e lista completa")
    void subdistritos() {
        List<Subdistrito> doRio = this.api.listarSubdistritos(Escopo.uf(Uf.RJ));
        Assertions.assertFalse(doRio.isEmpty());

        long id = doRio.get(0).id();
        Subdistrito encontrado = this.api.buscarSubdistrito(id).orElseThrow();
        Assertions.assertNotNull(encontrado.distrito().municipio());

        Assertions.assertFalse(this.api.listarSubdistritos().isEmpty());
    }

    @Test
    @RequerIbge
    @CobreRota({RotaIbge.MUNICIPIOS_POR_ESCOPO, RotaIbge.DISTRITOS_POR_ESCOPO})
    @DisplayName("Municípios e distritos por recorte (região imediata)")
    void porRegiaoImediata() {
        Escopo imediata = Escopo.regiaoImediata(310055);
        List<Municipio> municipios = this.api.listarMunicipios(imediata);
        Assertions.assertFalse(municipios.isEmpty());
        Assertions.assertTrue(
                municipios.stream().allMatch(m -> m.regiaoImediata().id() == 310055));
        Assertions.assertFalse(this.api.listarDistritos(imediata).isEmpty());
    }
}
