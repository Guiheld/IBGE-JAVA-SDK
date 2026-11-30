package solutions.held.ibge.model.agregados;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Metadados completos de um agregado estatístico: o que ele mede e como seus dados podem ser recortados.
 *
 * <p>
 *     Reúne a identificação (código, nome, pesquisa, assunto), a {@link Periodicidade}, os níveis
 *     territoriais disponíveis ({@link #nivelTerritorial()}), as {@link Variavel variáveis} medidas e as
 *     {@link Classificacao classificações} de desagregação. É a estrutura que orienta a montagem de uma
 *     consulta de dados.
 * </p>
 *
 * <p>
 *     {@link #nivelTerritorial()} é um mapa do tipo de nível ({@code "Administrativo"}, {@code "Especial"}
 *     ou {@code "IBGE"}) para os códigos de nível suportados (por exemplo, {@code ["N1", "N6", "N7"]}).
 * </p>
 *
 * @param id código numérico do agregado
 * @param nome nome do agregado
 * @param url URL do agregado no portal do IBGE
 * @param pesquisa nome da pesquisa de origem
 * @param assunto assunto do agregado
 * @param periodicidade periodicidade e intervalo coberto
 * @param nivelTerritorial níveis territoriais disponíveis, por tipo de nível; nunca nulo
 * @param variaveis variáveis medidas; nunca nula
 * @param classificacoes classificações de desagregação; nunca nula
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public record MetadadosAgregado(
        int id,
        String nome,
        @JsonProperty("URL") String url,
        String pesquisa,
        String assunto,
        Periodicidade periodicidade,
        Map<String, List<String>> nivelTerritorial,
        List<Variavel> variaveis,
        List<Classificacao> classificacoes) {

    /**
     * Protege as coleções: faz cópias imutáveis, tratando {@code null} como vazio. O mapa de níveis
     * territoriais é copiado em profundidade (também as listas internas), preservando a ordem de inserção.
     */
    public MetadadosAgregado {
        variaveis = variaveis == null ? List.of() : List.copyOf(variaveis);
        classificacoes = classificacoes == null ? List.of() : List.copyOf(classificacoes);
        if (nivelTerritorial == null) {
            nivelTerritorial = Map.of();
        } else {
            Map<String, List<String>> copia = new LinkedHashMap<>();
            nivelTerritorial.forEach(
                    (tipo, niveis) -> copia.put(tipo, niveis == null ? List.of() : List.copyOf(niveis)));
            nivelTerritorial = Collections.unmodifiableMap(copia);
        }
    }
}
