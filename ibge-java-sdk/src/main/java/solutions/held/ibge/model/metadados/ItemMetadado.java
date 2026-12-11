package solutions.held.ibge.model.metadados;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Item nomeado e bilíngue de uma ocorrência de pesquisa — por exemplo, uma instituição responsável, um
 * período de referência, um tipo de dado ou uma técnica de coleta.
 *
 * @param nome o nome do item, em português
 * @param nomeIngles o nome do item, em inglês; frequentemente nulo
 * @author Guilherme A. Held
 * @since 11/12/2026
 */
public record ItemMetadado(
        String nome, @JsonProperty("nome_ingles") String nomeIngles) {}
