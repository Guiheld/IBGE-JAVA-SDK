package solutions.held.ibge.model.localidades;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Região geográfica intermediária (divisão regional de 2017), conforme a API de Localidades do IBGE.
 *
 * <p>É devolvida diretamente pelos endpoints {@code /regioes-intermediarias} e também aparece aninhada
 * dentro de {@link RegiaoImediata} (e, por meio dela, de {@link Municipio}). A chave JSON do estado é
 * {@code UF} em maiúsculas, mapeada aqui para o componente {@code uf}.</p>
 *
 * @param id código numérico da região intermediária
 * @param nome nome da região intermediária
 * @param uf unidade da federação a que a região intermediária pertence
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public record RegiaoIntermediaria(
        Integer id, String nome, @JsonProperty("UF") Estado uf) {}
