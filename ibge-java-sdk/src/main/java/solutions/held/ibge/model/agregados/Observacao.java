package solutions.held.ibge.model.agregados;

import java.util.List;

/**
 * Uma observação da série de dados de um agregado: o valor de uma variável, para uma localidade, em um
 * período, sob uma combinação de categorias de classificação.
 *
 * <p>
 *     É o retorno canônico de
 *     {@link solutions.held.ibge.agregados.AgregadosApi#listarObservacoes(solutions.held.ibge.agregados.ConsultaDados)}:
 *     a SDK <strong>achata</strong> a estrutura aninhada do SIDRA (variável &rarr; resultados &rarr;
 *     séries &rarr; mapa período&rarr;valor) numa lista plana, uma observação por célula. O {@link #valor()}
 *     já vem interpretado (número ou ausência) em {@link Valor}.
 * </p>
 *
 * @param variavelId código da variável (por exemplo, {@code 63})
 * @param variavel nome da variável (por exemplo, {@code "IPCA - Variação mensal"})
 * @param unidade unidade de medida da variável (por exemplo, {@code "%"})
 * @param classificacoes as categorias que situam a observação; vazia quando sem recorte de classificação
 * @param localidade a localidade da observação (com o seu nível territorial)
 * @param periodo o código do período (por exemplo, {@code "201201"})
 * @param valor o valor observado, já interpretado
 * @author Guilherme A. Held
 * @since 30/11/2026
 */
public record Observacao(
        int variavelId,
        String variavel,
        String unidade,
        List<CategoriaSelecionada> classificacoes,
        LocalidadeAgregado localidade,
        String periodo,
        Valor valor) {

    /**
     * Protege a lista de categorias: copia-a de forma imutável, tratando {@code null} como lista vazia.
     */
    public Observacao {
        classificacoes = classificacoes == null ? List.of() : List.copyOf(classificacoes);
    }
}
