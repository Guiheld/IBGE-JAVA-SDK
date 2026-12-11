package solutions.held.ibge.model.metadados;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Instrumento de coleta de uma ocorrência de pesquisa (por exemplo, um questionário), com o link para o
 * documento quando disponível.
 *
 * @param nome o nome do instrumento, em português
 * @param nomeIngles o nome do instrumento, em inglês; frequentemente nulo
 * @param link a URL do instrumento de coleta, quando disponível
 * @author Guilherme A. Held
 * @since 11/12/2026
 */
public record InstrumentoColeta(
        String nome, @JsonProperty("nome_ingles") String nomeIngles, String link) {}
