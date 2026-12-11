package solutions.held.ibge.model.metadados;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import java.time.LocalDate;
import java.util.List;

/**
 * Metadados completos de uma pesquisa (operação estatística) em um período pesquisado.
 *
 * <p>Resultado de {@link solutions.held.ibge.metadados.MetadadosApi#buscarMetadados(String, int)} (e
 * variantes): a identificação da pesquisa (código, nome, sigla, tipo, área), a sua situação e
 * periodicidade, os endereços externos (SIDRA e, quando há relação com a CNAE, CONCLA), as classificações
 * temáticas e as {@link OcorrenciaPesquisa ocorrências} — estas com o detalhamento metodológico da
 * operação no período.</p>
 *
 * <p>Os campos de texto vêm em pares bilíngues (português e inglês, sufixo {@code Ingles}); a versão em
 * inglês é frequentemente nula. As datas usam {@link LocalDate} ({@code null} quando ausentes, como a
 * {@link #dataDesativacao()} de uma pesquisa ativa).</p>
 *
 * @param codigo o código da pesquisa (por exemplo, {@code "AC"})
 * @param nome o nome da pesquisa, em português
 * @param nomeIngles o nome da pesquisa, em inglês; frequentemente nulo
 * @param situacao a situação (por exemplo, {@code "Ativa"})
 * @param situacaoIngles a situação, em inglês
 * @param categoria a categoria da operação ({@code "Estrutural"}, {@code "Conjuntural"} ou {@code "Especial"})
 * @param categoriaIngles a categoria, em inglês
 * @param tipo o tipo de operação estatística (por exemplo, {@code "Pesquisa de empresas"})
 * @param tipoIngles o tipo, em inglês
 * @param area a área temática da operação
 * @param sigla a sigla da pesquisa (por exemplo, {@code "PAIC"})
 * @param dataInicio a data de início da pesquisa; {@code null} quando ausente
 * @param dataDesativacao a data de desativação; {@code null} quando a pesquisa não foi desativada
 * @param urlSidra a URL dos dados no SIDRA; pode ser nula
 * @param urlConcla a URL dos dados na CONCLA (relação com a CNAE); frequentemente nula
 * @param periodicidadeColeta a periodicidade de coleta (por exemplo, {@code "Anual"})
 * @param periodicidadeColetaIngles a periodicidade de coleta, em inglês
 * @param periodicidadeDivulgacao a periodicidade de divulgação
 * @param periodicidadeDivulgacaoIngles a periodicidade de divulgação, em inglês
 * @param classificacoesTematicas os temas e domínios estatísticos da pesquisa; nunca nula
 * @param ocorrenciasPesquisa as ocorrências da pesquisa no período, com o detalhe metodológico; nunca nula
 * @author Guilherme A. Held
 * @since 11/12/2026
 */
public record Metadado(
        String codigo,
        String nome,
        @JsonProperty("nome_ingles") String nomeIngles,
        String situacao,
        @JsonProperty("situacao_ingles") String situacaoIngles,
        String categoria,
        @JsonProperty("categoria_ingles") String categoriaIngles,
        String tipo,
        @JsonProperty("tipo_ingles") String tipoIngles,
        String area,
        String sigla,

        @JsonProperty("data_inicio") @JsonDeserialize(using = DataBrDeserializer.class)
        LocalDate dataInicio,

        @JsonProperty("data_desativacao") @JsonDeserialize(using = DataBrDeserializer.class)
        LocalDate dataDesativacao,

        @JsonProperty("url_sidra") String urlSidra,
        @JsonProperty("url_concla") String urlConcla,
        @JsonProperty("periodicidade_coleta") String periodicidadeColeta,
        @JsonProperty("periodicidade_coleta_ingles") String periodicidadeColetaIngles,
        @JsonProperty("periodicidade_divulgacao") String periodicidadeDivulgacao,
        @JsonProperty("periodicidade_divulgacao_ingles") String periodicidadeDivulgacaoIngles,
        @JsonProperty("classificacoes_tematicas") List<ClassificacaoTematica> classificacoesTematicas,
        @JsonProperty("ocorrencias_pesquisa") List<OcorrenciaPesquisa> ocorrenciasPesquisa) {

    /**
     * Protege as listas: cópias imutáveis, tratando {@code null} como listas vazias.
     */
    public Metadado {
        classificacoesTematicas = classificacoesTematicas == null ? List.of() : List.copyOf(classificacoesTematicas);
        ocorrenciasPesquisa = ocorrenciasPesquisa == null ? List.of() : List.copyOf(ocorrenciasPesquisa);
    }
}
