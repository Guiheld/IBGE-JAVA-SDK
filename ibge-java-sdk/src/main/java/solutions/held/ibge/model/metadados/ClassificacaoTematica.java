package solutions.held.ibge.model.metadados;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Classificação temática de uma pesquisa: o tema e o domínio estatístico a que ela pertence, com a
 * descrição do tema. Vem bilíngue (português e inglês).
 *
 * @param nome o nome do tema, em português (por exemplo, "Construção")
 * @param nomeIngles o nome do tema, em inglês; frequentemente nulo
 * @param descricao a descrição do tema, em português
 * @param descricaoIngles a descrição do tema, em inglês; frequentemente nula
 * @param dominio o domínio estatístico, em português (por exemplo, "Estatísticas econômicas")
 * @param dominioIngles o domínio estatístico, em inglês; frequentemente nulo
 * @author Guilherme A. Held
 * @since 11/12/2026
 */
public record ClassificacaoTematica(
        String nome,
        @JsonProperty("nome_ingles") String nomeIngles,
        String descricao,
        @JsonProperty("descricao_ingles") String descricaoIngles,
        String dominio,
        @JsonProperty("dominio_ingles") String dominioIngles) {}
