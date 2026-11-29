package solutions.held.ibge.internal;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Construtor de query string das requisições às APIs do IBGE.
 *
 * <p>
 *     Preserva a ordem de inserção, ignora valores nulos e aplica codificação percent (UTF-8) a nomes e
 *     valores. É de uso interno da SDK e não faz parte da API pública.
 * </p>
 *
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public final class QueryParams {

    private final Map<String, String> parametros = new LinkedHashMap<>();

    /**
     * Adiciona um parâmetro, ignorando valores nulos.
     *
     * @param nome nome do parâmetro
     * @param valor valor do parâmetro; quando {@code null}, nada é adicionado
     * @return este construtor
     * @since 29/11/2026
     */
    public QueryParams adicionar(String nome, Object valor) {
        if (valor != null) {
            this.parametros.put(nome, String.valueOf(valor));
        }
        return this;
    }

    /**
     * Indica se nenhum parâmetro foi adicionado.
     *
     * @return {@code true} quando não há parâmetros
     * @since 29/11/2026
     */
    public boolean vazio() {
        return this.parametros.isEmpty();
    }

    /**
     * Monta a query string correspondente, sem o caractere {@code ?} inicial, com nomes e valores já
     * codificados.
     *
     * @return a query string montada
     * @since 29/11/2026
     */
    public String paraQueryString() {
        StringBuilder stringBuilder = new StringBuilder();
        for (Map.Entry<String, String> entrada : this.parametros.entrySet()) {
            if (!stringBuilder.isEmpty()) {
                stringBuilder.append('&');
            }
            stringBuilder.append(codificar(entrada.getKey())).append('=').append(codificar(entrada.getValue()));
        }
        return stringBuilder.toString();
    }

    private static String codificar(String valor) {
        return URLEncoder.encode(valor, StandardCharsets.UTF_8);
    }
}
