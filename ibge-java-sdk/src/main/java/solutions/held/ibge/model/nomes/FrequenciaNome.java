package solutions.held.ibge.model.nomes;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Série histórica de frequência de um nome, por década de nascimento.
 *
 * <p>Resultado de {@link solutions.held.ibge.nomes.NomesApi#buscarFrequencia(String)} (e variantes): a
 * API normaliza o nome consultado para maiúsculas e sem acentos ({@code "josé"} &rarr; {@code "JOSE"}), e
 * é essa forma normalizada que vem em {@link #nome()} — útil, sobretudo, para casar os resultados quando
 * vários nomes são consultados de uma vez (a ordem da resposta não acompanha a da consulta).</p>
 *
 * <p>Os campos {@link #sexo()} e {@link #localidade()} são o <em>eco</em> do recorte aplicado. Confie
 * neles com reservas: o IBGE por vezes devolve {@code sexo} nulo mesmo com o filtro ativo. O recorte de
 * uma consulta é o que você pediu, não o que a resposta ecoa.</p>
 *
 * @param nome o nome, normalizado pela API (maiúsculas, sem acentos)
 * @param sexo o sexo ecoado do recorte, ou {@code null} quando sem filtro (ou não ecoado); ver observação
 * @param localidade o código da localidade do recorte ({@code "BR"} para o Brasil, ou um código de UF ou
 *     município)
 * @param periodos a frequência por década, na ordem cronológica devolvida pela API; nunca nulo
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public record FrequenciaNome(
        String nome,
        Sexo sexo,
        String localidade,
        @JsonProperty("res") List<FrequenciaPeriodo> periodos) {

    /**
     * Protege a série: copia-a de forma imutável, tratando {@code null} como lista vazia.
     */
    public FrequenciaNome {
        periodos = periodos == null ? List.of() : List.copyOf(periodos);
    }
}
