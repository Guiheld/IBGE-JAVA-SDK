package solutions.held.ibge.agregados;

import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import solutions.held.ibge.IbgeClient;
import solutions.held.ibge.model.agregados.LocalidadeAgregado;
import solutions.held.ibge.model.agregados.MetadadosAgregado;
import solutions.held.ibge.model.agregados.PeriodoAgregado;
import solutions.held.ibge.model.agregados.PesquisaAgregados;
import solutions.held.ibge.suporte.CobreRota;
import solutions.held.ibge.suporte.RequerIbge;
import solutions.held.ibge.suporte.RotaIbge;

/**
 * Testes contra os endpoints <strong>reais</strong> da sub-API de Agregados (SIDRA). Usa o agregado
 * estável do IPCA {@code 1419} (série mensal a partir de {@code 201201}) e asserções de forma no catálogo
 * completo.
 *
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
class AgregadosApiAoVivoTest {

    private static final int IPCA_1419 = 1419;

    private AgregadosApi api;

    @BeforeEach
    void preparar() {
        this.api = IbgeClient.criar().agregados();
    }

    @Test
    @RequerIbge
    @CobreRota(RotaIbge.AGREGADOS_LISTAR)
    @DisplayName("Catálogo ao vivo: muitas pesquisas e o agregado 1419 presente")
    void catalogo() {
        List<PesquisaAgregados> catalogo = this.api.listarAgregados();
        Assertions.assertTrue(catalogo.size() > 20, "o IBGE cataloga dezenas de pesquisas");
        Assertions.assertTrue(
                catalogo.stream().flatMap(p -> p.agregados().stream()).anyMatch(a -> a.id() == IPCA_1419),
                "o agregado 1419 (IPCA) está no catálogo");
    }

    @Test
    @RequerIbge
    @CobreRota(RotaIbge.AGREGADOS_FILTROS)
    @DisplayName("Catálogo filtrado ao vivo: por assunto devolve menos pesquisas que o completo")
    void catalogoFiltrado() {
        int completo = this.api.listarAgregados().size();
        List<PesquisaAgregados> filtrado =
                this.api.listarAgregados(FiltroAgregados.criar().assunto(70));
        Assertions.assertFalse(filtrado.isEmpty(), "o assunto 70 (abate de animais) tem agregados");
        Assertions.assertTrue(filtrado.size() < completo, "o filtro reduz o catálogo completo");
    }

    @Test
    @RequerIbge
    @CobreRota(RotaIbge.AGREGADOS_METADADOS)
    @DisplayName("Metadados ao vivo do IPCA 1419: periodicidade, variáveis, classificações e níveis")
    void metadados() {
        MetadadosAgregado m = this.api.buscarMetadados(IPCA_1419).orElseThrow();
        Assertions.assertEquals(IPCA_1419, m.id());
        Assertions.assertEquals("mensal", m.periodicidade().frequencia());
        Assertions.assertEquals(201201, m.periodicidade().inicio());
        Assertions.assertEquals(201912, m.periodicidade().fim(), "1419 é uma série histórica congelada");
        Assertions.assertFalse(m.variaveis().isEmpty());
        Assertions.assertTrue(
                m.variaveis().stream().anyMatch(v -> v.nome().contains("IPCA")), "há uma variável do IPCA");
        Assertions.assertFalse(m.classificacoes().isEmpty());
        Assertions.assertTrue(
                m.nivelTerritorial().getOrDefault("Administrativo", List.of()).contains("N1"),
                "o agregado atende ao nível Brasil (N1)");
    }

    @Test
    @RequerIbge
    @CobreRota(RotaIbge.AGREGADOS_PERIODOS)
    @DisplayName("Períodos ao vivo: a série começa em janeiro de 2012")
    void periodos() {
        List<PeriodoAgregado> periodos = this.api.listarPeriodos(IPCA_1419);
        Assertions.assertFalse(periodos.isEmpty());
        Assertions.assertEquals("201201", periodos.get(0).id());
        Assertions.assertFalse(periodos.get(0).literals().isEmpty());
    }

    @Test
    @RequerIbge
    @CobreRota(RotaIbge.AGREGADOS_LOCALIDADES)
    @DisplayName("Localidades ao vivo: Brasil (N1), municípios (N6) e nível inexistente vazio")
    void localidades() {
        List<LocalidadeAgregado> brasil = this.api.listarLocalidades(IPCA_1419, "N1");
        Assertions.assertEquals(1, brasil.size());
        Assertions.assertEquals("1", brasil.get(0).id());
        Assertions.assertEquals("Brasil", brasil.get(0).nome());
        Assertions.assertEquals("N1", brasil.get(0).nivel().id());

        List<LocalidadeAgregado> municipios = this.api.listarLocalidades(IPCA_1419, "N6");
        Assertions.assertFalse(municipios.isEmpty());
        Assertions.assertTrue(
                municipios.stream().allMatch(l -> "N6".equals(l.nivel().id())));

        Assertions.assertTrue(this.api.listarLocalidades(IPCA_1419, "N999").isEmpty());
    }

    @Test
    @RequerIbge
    @CobreRota(RotaIbge.AGREGADOS_LOCALIDADES)
    @DisplayName("Localidades multi-nível ao vivo: N1|N3 traz Brasil e as UFs numa só chamada")
    void localidadesMultiNivel() {
        List<LocalidadeAgregado> loc = this.api.listarLocalidades(1712, "N1", "N3");
        Assertions.assertFalse(loc.isEmpty());
        Assertions.assertTrue(loc.stream().anyMatch(l -> "N1".equals(l.nivel().id())), "tem Brasil (N1)");
        Assertions.assertTrue(loc.stream().anyMatch(l -> "N3".equals(l.nivel().id())), "tem as UFs (N3)");
    }
}
