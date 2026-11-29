package solutions.held.ibge.model.localidades;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Região geográfica imediata (divisão regional de 2017), conforme a API de Localidades do IBGE.
 *
 * <p>É devolvida diretamente pelos endpoints {@code /regioes-imediatas} e também aparece aninhada
 * dentro de {@link Municipio}, ao lado da {@link Microrregiao} (a divisão clássica). Dentro do
 * município a chave JSON é {@code regiao-imediata} (com hífen); a região intermediária vem sempre sob
 * a chave {@code regiao-intermediaria} — ambas mapeadas aqui via {@link JsonProperty}.</p>
 *
 * @param id código numérico da região imediata
 * @param nome nome da região imediata
 * @param regiaoIntermediaria região intermediária a que a região imediata pertence
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public record RegiaoImediata(
        Integer id,
        String nome,
        @JsonProperty("regiao-intermediaria") RegiaoIntermediaria regiaoIntermediaria) {}
