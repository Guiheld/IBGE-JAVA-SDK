package solutions.held.ibge.model.localidades;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Mesorregião geográfica, conforme a API de Localidades do IBGE.
 *
 * <p>É o eco fiel do recurso {@code /localidades/mesorregioes}, trazendo aninhada a unidade da
 * federação (e, dentro dela, a região). Note que a chave JSON do estado é {@code UF} em maiúsculas,
 * mapeada aqui para o componente {@code uf}.</p>
 *
 * @param id código numérico da mesorregião
 * @param nome nome da mesorregião
 * @param uf unidade da federação a que a mesorregião pertence
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public record Mesorregiao(
        Integer id, String nome, @JsonProperty("UF") Estado uf) {}
