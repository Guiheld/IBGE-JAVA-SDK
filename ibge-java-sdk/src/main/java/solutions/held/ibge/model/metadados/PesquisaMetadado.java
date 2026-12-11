package solutions.held.ibge.model.metadados;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Pesquisa (operação estatística) do catálogo da base de metadados do IBGE.
 *
 * <p>Resultado de {@link solutions.held.ibge.metadados.MetadadosApi#listarPesquisas()}: a identificação da
 * pesquisa, a sua situação e periodicidade, e as suas classificações temáticas. Para os metadados
 * completos de um período, use
 * {@link solutions.held.ibge.metadados.MetadadosApi#buscarMetadados(String, int)}.</p>
 *
 * @param codigo o código da pesquisa na base de metadados (por exemplo, {@code "AC"})
 * @param nome o nome da pesquisa, em português
 * @param nomeIngles o nome da pesquisa, em inglês; frequentemente nulo
 * @param situacao a situação da pesquisa (por exemplo, {@code "Ativa"})
 * @param categoria a categoria da operação ({@code "Estrutural"}, {@code "Conjuntural"} ou {@code "Especial"})
 * @param periodicidadeColeta a periodicidade de coleta (por exemplo, {@code "Anual"})
 * @param periodicidadeDivulgacao a periodicidade de divulgação
 * @param classificacoesTematicas os temas e domínios estatísticos da pesquisa; nunca nula
 * @author Guilherme A. Held
 * @since 11/12/2026
 */
public record PesquisaMetadado(
        String codigo,
        String nome,
        @JsonProperty("nome_ingles") String nomeIngles,
        String situacao,
        String categoria,
        @JsonProperty("periodicidade_coleta") String periodicidadeColeta,
        @JsonProperty("periodicidade_divulgacao") String periodicidadeDivulgacao,
        @JsonProperty("classificacoes_tematicas") List<ClassificacaoTematica> classificacoesTematicas) {

    /**
     * Protege a lista de classificações: cópia imutável, tratando {@code null} como lista vazia.
     */
    public PesquisaMetadado {
        classificacoesTematicas = classificacoesTematicas == null ? List.of() : List.copyOf(classificacoesTematicas);
    }
}
