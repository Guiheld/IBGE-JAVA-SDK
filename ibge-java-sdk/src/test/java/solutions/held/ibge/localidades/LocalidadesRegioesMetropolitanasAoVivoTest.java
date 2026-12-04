package solutions.held.ibge.localidades;

import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import solutions.held.ibge.IbgeClient;
import solutions.held.ibge.model.localidades.AglomeracaoUrbana;
import solutions.held.ibge.model.localidades.PaisLocalidade;
import solutions.held.ibge.model.localidades.RegiaoIntegradaDesenvolvimento;
import solutions.held.ibge.model.localidades.RegiaoMetropolitana;
import solutions.held.ibge.model.localidades.Uf;
import solutions.held.ibge.suporte.CobreRota;
import solutions.held.ibge.suporte.RequerIbge;
import solutions.held.ibge.suporte.RotaIbge;

/**
 * Testes contra os endpoints <strong>reais</strong> das unidades regionais metropolitanas, aglomerações
 * urbanas, regiões integradas de desenvolvimento (RIDEs) e países do IBGE. Usa dados estáveis (RM de
 * Porto Velho {@code "00101"}, Brasil M49 76) e asserções de forma nas listas completas.
 *
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
class LocalidadesRegioesMetropolitanasAoVivoTest {

    private LocalidadesApi api;

    @BeforeEach
    void preparar() {
        this.api = IbgeClient.criar().localidades();
    }

    @Test
    @RequerIbge
    @CobreRota({
        RotaIbge.REGIOES_METROPOLITANAS_LISTAR,
        RotaIbge.REGIOES_METROPOLITANAS_BUSCAR,
        RotaIbge.REGIOES_METROPOLITANAS_POR_ESCOPO
    })
    @DisplayName("Regiões metropolitanas: lista completa, busca por id e recorte por UF")
    void regioesMetropolitanas() {
        List<RegiaoMetropolitana> todas = this.api.listarRegioesMetropolitanas();
        Assertions.assertTrue(todas.size() > 50, "o IBGE cataloga ~90 unidades regionais metropolitanas");

        RegiaoMetropolitana portoVelho =
                this.api.buscarRegiaoMetropolitana("00101").orElseThrow();
        Assertions.assertTrue(portoVelho.nome().contains("Porto Velho"));
        Assertions.assertEquals("RO", portoVelho.uf().sigla());
        Assertions.assertFalse(portoVelho.municipios().isEmpty());
        Assertions.assertTrue(this.api.buscarRegiaoMetropolitana("99999").isEmpty());

        List<RegiaoMetropolitana> deSaoPaulo = this.api.listarRegioesMetropolitanas(Escopo.uf(Uf.SP));
        Assertions.assertFalse(deSaoPaulo.isEmpty());
        Assertions.assertTrue(
                deSaoPaulo.stream().allMatch(rm -> "SP".equals(rm.uf().sigla())));
    }

    @Test
    @RequerIbge
    @CobreRota({RotaIbge.AGLOMERACOES_URBANAS_LISTAR, RotaIbge.AGLOMERACOES_URBANAS_BUSCAR})
    @DisplayName("Aglomerações urbanas: lista completa e busca por id com municípios")
    void aglomeracoesUrbanas() {
        List<AglomeracaoUrbana> todas = this.api.listarAglomeracoesUrbanas();
        Assertions.assertFalse(todas.isEmpty());

        String id = todas.get(0).id();
        AglomeracaoUrbana encontrada = this.api.buscarAglomeracaoUrbana(id).orElseThrow();
        Assertions.assertFalse(encontrada.municipios().isEmpty());
        Assertions.assertNotNull(encontrada.municipios().get(0).uf(), "município de aglomeração traz a UF");
        Assertions.assertTrue(this.api.buscarAglomeracaoUrbana("99999").isEmpty());
    }

    @Test
    @RequerIbge
    @CobreRota({RotaIbge.RIDE_LISTAR, RotaIbge.RIDE_BUSCAR})
    @DisplayName("RIDEs: lista completa e busca por id com municípios (cada um com a sua UF)")
    void regioesIntegradasDesenvolvimento() {
        List<RegiaoIntegradaDesenvolvimento> todas = this.api.listarRegioesIntegradasDesenvolvimento();
        Assertions.assertFalse(todas.isEmpty());

        String id = todas.get(0).id();
        RegiaoIntegradaDesenvolvimento encontrada =
                this.api.buscarRegiaoIntegradaDesenvolvimento(id).orElseThrow();
        Assertions.assertFalse(encontrada.municipios().isEmpty());
        Assertions.assertNotNull(encontrada.municipios().get(0).uf(), "município de RIDE traz a UF");
        Assertions.assertTrue(
                this.api.buscarRegiaoIntegradaDesenvolvimento("99999").isEmpty());
    }

    @Test
    @RequerIbge
    @CobreRota({RotaIbge.PAISES_LISTAR, RotaIbge.PAISES_BUSCAR})
    @DisplayName("Países: lista completa, busca por M49 e hierarquia mundial")
    void paises() {
        List<PaisLocalidade> todos = this.api.listarPaises();
        Assertions.assertTrue(todos.size() > 150, "a classificação tem ~193 países");

        PaisLocalidade brasil = this.api.buscarPais(76).orElseThrow();
        Assertions.assertEquals("Brasil", brasil.nome());
        Assertions.assertEquals("BR", brasil.id().isoAlpha2());
        Assertions.assertEquals(76, brasil.id().m49());
        Assertions.assertEquals("América", brasil.subRegiao().regiao().nome());
        Assertions.assertTrue(this.api.buscarPais(999).isEmpty());
    }
}
