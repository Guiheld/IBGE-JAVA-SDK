package solutions.held.ibge.model.metadados;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Período pesquisado com metadados associados.
 *
 * <p>Resultado de {@link solutions.held.ibge.metadados.MetadadosApi#listarPeriodos(String)}: identifica um
 * período pelo qual se pode buscar os metadados da pesquisa. O {@link #mes()} é {@code 0} para pesquisas
 * anuais (estruturais); para conjunturais, é a ordem do mês no ano (1 a 12). A {@link #ordemPeriodo()}
 * desempata mais de uma publicação no mesmo período ({@code 0} é a mais recente).</p>
 *
 * @param ano o ano com metadados associados
 * @param mes o mês (1 a 12) nas pesquisas conjunturais; {@code 0} nas anuais
 * @param ordemPeriodo a ordem de publicação no período ({@code 0} é a mais recente)
 * @param nomeOcorrencia o nome da ocorrência (por exemplo, "Pesquisa Anual da Indústria da Construção - 2024")
 * @param nomeOcorrenciaIngles o nome da ocorrência, em inglês; frequentemente nulo
 * @author Guilherme A. Held
 * @since 11/12/2026
 */
public record PeriodoMetadado(
        int ano,
        int mes,
        @JsonProperty("ordem_periodo") int ordemPeriodo,
        @JsonProperty("nome_ocorrencia") String nomeOcorrencia,
        @JsonProperty("nome_ocorrencia_ingles") String nomeOcorrenciaIngles) {}
