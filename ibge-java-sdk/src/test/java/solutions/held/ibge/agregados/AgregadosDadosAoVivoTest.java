package solutions.held.ibge.agregados;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import solutions.held.ibge.IbgeClient;
import solutions.held.ibge.exception.IbgeServerException;
import solutions.held.ibge.model.agregados.EstadoValor;
import solutions.held.ibge.model.agregados.Observacao;
import solutions.held.ibge.suporte.CobreRota;
import solutions.held.ibge.suporte.RequerIbge;
import solutions.held.ibge.suporte.RotaIbge;

/**
 * Testes contra o endpoint de dados <strong>real</strong> do SIDRA. Usa o IPCA {@code 1419} (série
 * congelada) para asserções exatas e dois sentinelas reais: o IPCA ainda não medido no município de São
 * Paulo em 2012 ({@code "..."}, indisponível) e a soja não plantada em São Paulo na PAM {@code 1612}
 * ({@code "-"}, zero absoluto).
 *
 * @author Guilherme A. Held
 * @since 30/11/2026
 */
class AgregadosDadosAoVivoTest {

    private AgregadosApi api;

    @BeforeEach
    void preparar() {
        this.api = IbgeClient.criar().agregados();
    }

    @Test
    @RequerIbge
    @CobreRota(RotaIbge.AGREGADOS_DADOS)
    @DisplayName("Dados ao vivo: IPCA 1419, variável 63, Brasil, janeiro/2012 = 0,56%")
    void dadosBrasil() {
        List<Observacao> obs = this.api.listarObservacoes(
                ConsultaDados.doAgregado(1419).variavel(63).periodos("201201").nivel("N1"));
        Assertions.assertEquals(1, obs.size());

        Observacao o = obs.get(0);
        Assertions.assertEquals(63, o.variavelId());
        Assertions.assertEquals("%", o.unidade());
        Assertions.assertEquals("201201", o.periodo());
        Assertions.assertEquals("Brasil", o.localidade().nome());
        Assertions.assertEquals("N1", o.localidade().nivel().id());
        Assertions.assertEquals(EstadoValor.PRESENTE, o.valor().estado());
        Assertions.assertEquals(0, new BigDecimal("0.56").compareTo(o.valor().valor()));
    }

    @Test
    @RequerIbge
    @CobreRota(RotaIbge.AGREGADOS_DADOS)
    @DisplayName("Últimos N ao vivo: ultimosPeriodos(6) traz no máximo os 6 períodos mais recentes")
    void ultimosPeriodosAoVivo() {
        List<Observacao> obs = this.api.listarObservacoes(
                ConsultaDados.doAgregado(1419).variavel(63).ultimosPeriodos(6).nivel("N1"));
        Assertions.assertFalse(obs.isEmpty());
        long periodos = obs.stream().map(Observacao::periodo).distinct().count();
        Assertions.assertTrue(periodos >= 1 && periodos <= 6, "no máximo os últimos 6 períodos; veio " + periodos);
    }

    @Test
    @RequerIbge
    @DisplayName("Sentinela '...' ao vivo: IPCA não medido no município de SP em 201201 é indisponível")
    void sentinelaIndisponivel() {
        List<Observacao> obs = this.api.listarObservacoes(
                ConsultaDados.doAgregado(1419).variavel(63).periodos("201201").localidades("N6", 3550308));
        Assertions.assertEquals(1, obs.size());
        Assertions.assertEquals(EstadoValor.INDISPONIVEL, obs.get(0).valor().estado());
        Assertions.assertTrue(obs.get(0).valor().ausente());
    }

    @Test
    @RequerIbge
    @DisplayName("Sentinela '-' ao vivo: soja não plantada em SP (PAM 1612) é zero absoluto")
    void sentinelaZeroAbsoluto() {
        List<Observacao> obs = this.api.listarObservacoes(ConsultaDados.doAgregado(1612)
                .variavel(109)
                .periodos("2021")
                .localidades("N6", 3550308)
                .classificacao(81, 2713));
        Assertions.assertFalse(obs.isEmpty());
        Observacao o = obs.get(0);
        Assertions.assertEquals(EstadoValor.ZERO_ABSOLUTO, o.valor().estado());
        Assertions.assertTrue(o.valor().presente(), "zero absoluto é um número utilizável");
        Assertions.assertEquals(0, BigDecimal.ZERO.compareTo(o.valor().valor()));
    }

    @Test
    @RequerIbge
    @CobreRota(RotaIbge.AGREGADOS_DADOS_FLAT)
    @DisplayName("Visão flat ao vivo: cabeçalho seguido da linha, com a coluna V do valor")
    void dadosFlat() {
        List<Map<String, Object>> flat = this.api.obterDadosFlat(
                ConsultaDados.doAgregado(1419).variavel(63).periodos("201201").nivel("N1"));
        Assertions.assertEquals(2, flat.size(), "cabeçalho + uma linha");
        Assertions.assertEquals("Valor", flat.get(0).get("V"));
        Assertions.assertEquals("0.56", flat.get(1).get("V"));
    }

    @Test
    @RequerIbge
    @DisplayName("Consulta inválida (nível que o agregado não publica) propaga 500 como IbgeServerException")
    void consultaInvalida() {
        Assertions.assertThrows(
                IbgeServerException.class,
                () -> this.api.listarObservacoes(ConsultaDados.doAgregado(1419)
                        .variavel(63)
                        .periodos("201201")
                        .localidades("N3", 33)));
    }

    @Test
    @RequerIbge
    @CobreRota(RotaIbge.AGREGADOS_DADOS)
    @DisplayName("variaveisPadrao() ao vivo (1712): allxp exclui as variáveis percentuais auto-geradas")
    void variaveisPadraoAoVivo() {
        List<Observacao> padrao = this.api.listarObservacoes(ConsultaDados.doAgregado(1712)
                .variaveisPadrao()
                .ultimosPeriodos(1)
                .nivel("N1"));
        Assertions.assertFalse(padrao.isEmpty());
        Assertions.assertTrue(
                padrao.stream().noneMatch(o -> o.variavelId() == 1000215 || o.variavelId() == 1000216),
                "allxp não traz as variáveis percentuais 1000215/1000216 do 1712");
    }

    @Test
    @RequerIbge
    @CobreRota(RotaIbge.AGREGADOS_DADOS)
    @DisplayName("localidadesNoContexto() ao vivo (6579): N6[N3[35]] traz os 645 municípios de SP")
    void localidadesContextuaisAoVivo() {
        List<Observacao> obs =
                this.api.listarObservacoes(ConsultaDados.doAgregado(6579).localidadesNoContexto("N6", "N3", 35));
        long municipios = obs.stream().map(o -> o.localidade().id()).distinct().count();
        Assertions.assertEquals(645, municipios, "SP tem 645 municípios");
        Assertions.assertTrue(
                obs.stream().allMatch(o -> o.localidade().id().startsWith("35")), "todo município de SP começa com 35");
    }
}
