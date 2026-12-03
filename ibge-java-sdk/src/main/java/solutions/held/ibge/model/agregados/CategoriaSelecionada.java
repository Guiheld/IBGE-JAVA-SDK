package solutions.held.ibge.model.agregados;

/**
 * A categoria de uma classificação à qual uma {@link Observacao} se refere.
 *
 * <p>Quando a consulta de dados recorta por classificações (por exemplo, a classificação 315 "Geral,
 * grupo, subgrupo…" na categoria 7169 "Índice geral"), cada observação carrega a combinação de categorias
 * que a situa. Uma observação sem recorte de classificação traz uma lista vazia.</p>
 *
 * @param classificacao código da classificação (por exemplo, {@code 315})
 * @param classificacaoNome nome da classificação
 * @param categoria código da categoria selecionada (por exemplo, {@code 7169})
 * @param categoriaNome nome da categoria selecionada
 * @author Guilherme A. Held
 * @since 30/11/2026
 */
public record CategoriaSelecionada(int classificacao, String classificacaoNome, int categoria, String categoriaNome) {}
