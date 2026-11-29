package solutions.held.ibge.localidades;

/**
 * Critério de ordenação server-side ({@code orderBy}) das listagens de Localidades.
 *
 * <p>
 *     Corresponde ao parâmetro {@code orderBy} da API do IBGE. A ordenação é feita pelo servidor, com
 *     colação adequada ao português (acentos tratados como a letra-base — por exemplo, <em>África</em>
 *     ordena junto de <em>A</em>). É passado às sobrecargas de
 *     {@link LocalidadesApi#listarNivelado(RecursoNivelavel, OrdenacaoLocalidade)}.
 * </p>
 *
 * <p>
 *     Só há valor em expor a ordenação na projeção nivelada: nas listas tipadas, ordenar no cliente com
 *     um {@link java.util.Comparator} é mais flexível (qualquer campo, direção e colação) e torna o
 *     {@code orderBy} do servidor redundante; já no mapa plano da projeção nivelada, ordenar no cliente
 *     exigiria conhecer a chave exata de cada recurso, então a ordenação do servidor ganha utilidade. A
 *     API ignora em silêncio um {@code orderBy} desconhecido (devolve a ordem natural, sem erro); por
 *     isso este enum oferece apenas os critérios válidos.
 * </p>
 *
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public enum OrdenacaoLocalidade {

    /** Ordena pelo identificador numérico ({@code orderBy=id}). */
    POR_ID("id"),

    /** Ordena pelo nome ({@code orderBy=nome}). */
    POR_NOME("nome");

    private final String parametro;

    OrdenacaoLocalidade(String parametro) {
        this.parametro = parametro;
    }

    /**
     * Valor enviado no parâmetro {@code orderBy} da requisição.
     *
     * @return o valor do parâmetro {@code orderBy}
     * @since 29/11/2026
     */
    String parametro() {
        return this.parametro;
    }
}
