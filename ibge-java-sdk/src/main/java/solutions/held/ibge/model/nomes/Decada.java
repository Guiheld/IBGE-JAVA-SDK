package solutions.held.ibge.model.nomes;

import java.util.Optional;

/**
 * As décadas de nascimento cobertas pelo ranking de nomes do Censo, como identificadores tipados.
 *
 * <p>O ranking da API de Nomes ({@link solutions.held.ibge.nomes.NomesApi#listarRanking(Decada)}) pode ser
 * recortado por década de nascimento. O IBGE publica as décadas de <strong>1930 a 2010</strong>; cada
 * constante representa o intervalo semiaberto {@code [anoInicial, anoInicial + 10)} (por exemplo,
 * {@link #DE_1990} cobre os nascimentos de 1990 a 1999).</p>
 *
 * <p>O tipo existe para conter o quirk da API: uma década fora da faixa pode devolver lista vazia
 * ({@code 1920}, {@code 2020}) ou, pior, {@code HTTP 500} ({@code 1800}). Restringir a escolha às décadas
 * válidas evita o erro antes mesmo da requisição.</p>
 *
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public enum Decada {
    DE_1930(1930),
    DE_1940(1940),
    DE_1950(1950),
    DE_1960(1960),
    DE_1970(1970),
    DE_1980(1980),
    DE_1990(1990),
    DE_2000(2000),
    DE_2010(2010);

    private final int anoInicial;

    Decada(int anoInicial) {
        this.anoInicial = anoInicial;
    }

    /**
     * Devolve o primeiro ano da década (por exemplo, {@code 1990} para {@link #DE_1990}). É também o valor
     * enviado no parâmetro {@code decada} da API.
     *
     * @return o ano inicial da década
     * @since 29/11/2026
     */
    public int anoInicial() {
        return this.anoInicial;
    }

    /**
     * Devolve o último ano da década, inclusive (por exemplo, {@code 1999} para {@link #DE_1990}).
     *
     * @return o ano final da década
     * @since 29/11/2026
     */
    public int anoFinal() {
        return this.anoInicial + 9;
    }

    /**
     * Encontra a década que contém um dado ano de nascimento.
     *
     * @param ano ano de nascimento (por exemplo, {@code 1995})
     * @return a década correspondente, ou vazio quando o ano está fora da faixa publicada (antes de 1930 ou
     *     a partir de 2020)
     * @since 29/11/2026
     */
    public static Optional<Decada> doAno(int ano) {
        for (Decada decada : values()) {
            if (ano >= decada.anoInicial && ano <= decada.anoFinal()) {
                return Optional.of(decada);
            }
        }
        return Optional.empty();
    }
}
