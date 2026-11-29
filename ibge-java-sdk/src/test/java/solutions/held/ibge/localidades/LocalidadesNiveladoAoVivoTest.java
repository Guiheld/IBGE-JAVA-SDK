package solutions.held.ibge.localidades;

import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import solutions.held.ibge.IbgeClient;
import solutions.held.ibge.model.localidades.LocalidadeNivelada;
import solutions.held.ibge.model.localidades.Uf;
import solutions.held.ibge.suporte.CobreRota;
import solutions.held.ibge.suporte.RequerIbge;
import solutions.held.ibge.suporte.RotaIbge;

/**
 * Testes contra os endpoints <strong>reais</strong> da projeção nivelada ({@code view=nivelado}) e da
 * ordenação server-side ({@code orderBy}) do IBGE. Usa dados estáveis (o primeiro município por nome é
 * "Abadia de Goiás"; o primeiro país por nome é "Afeganistão") e asserções de forma nas listas
 * completas, além de confirmar ao vivo o estouro de {@code int} dos identificadores de subdistrito.
 *
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
class LocalidadesNiveladoAoVivoTest {

    private LocalidadesApi api;

    @BeforeEach
    void preparar() {
        this.api = IbgeClient.criar().localidades();
    }

    @Test
    @RequerIbge
    @CobreRota({RotaIbge.LOCALIDADES_VIEW_NIVELADO, RotaIbge.LOCALIDADES_ORDER_BY})
    @DisplayName("Projeção nivelada ao vivo: municípios ordenados, estados, países e recorte por UF")
    void nivelado() {
        List<LocalidadeNivelada> municipios =
                this.api.listarNivelado(RecursoNivelavel.MUNICIPIOS, OrdenacaoLocalidade.POR_NOME);
        Assertions.assertTrue(municipios.size() > 5000, "o Brasil tem ~5570 municípios");
        LocalidadeNivelada primeiro = municipios.get(0);
        Assertions.assertEquals(
                "Abadia de Goiás", primeiro.texto("municipio-nome").orElseThrow());
        Assertions.assertEquals(5200050, primeiro.inteiro("municipio-id").orElseThrow());
        Assertions.assertEquals("GO", primeiro.texto("UF-sigla").orElseThrow());
        Assertions.assertEquals("Centro-Oeste", primeiro.texto("regiao-nome").orElseThrow());

        List<LocalidadeNivelada> estados = this.api.listarNivelado(RecursoNivelavel.ESTADOS);
        Assertions.assertEquals(27, estados.size());
        Assertions.assertTrue(estados.stream()
                .allMatch(e -> e.texto("UF-sigla").isPresent()
                        && e.texto("regiao-nome").isPresent()));

        List<LocalidadeNivelada> paises =
                this.api.listarNivelado(RecursoNivelavel.PAISES, OrdenacaoLocalidade.POR_NOME);
        Assertions.assertTrue(paises.size() > 150, "a classificação tem ~193 países");
        Assertions.assertEquals("Afeganistão", paises.get(0).texto("pais-nome").orElseThrow());
        Assertions.assertEquals("AF", paises.get(0).texto("pais-ISO-ALPHA-2").orElseThrow());

        List<LocalidadeNivelada> doRio = this.api.listarNivelado(RecursoNivelavel.MUNICIPIOS, Escopo.uf(Uf.RJ));
        Assertions.assertFalse(doRio.isEmpty());
        Assertions.assertTrue(
                doRio.stream().allMatch(m -> "RJ".equals(m.texto("UF-sigla").orElse(null))));
    }

    @Test
    @RequerIbge
    @CobreRota(RotaIbge.LOCALIDADES_VIEW_NIVELADO)
    @DisplayName("Subdistrito nivelado ao vivo: id de 11 dígitos exige longo()")
    void subdistritoNivelado() {
        LocalidadeNivelada sd =
                this.api.listarNivelado(RecursoNivelavel.SUBDISTRITOS).get(0);
        Assertions.assertTrue(sd.longo("subdistrito-id").orElseThrow() > Integer.MAX_VALUE);
        Assertions.assertTrue(sd.inteiro("subdistrito-id").isEmpty(), "id de subdistrito não cabe em int");
        Assertions.assertTrue(sd.texto("UF-sigla").isPresent());
    }
}
