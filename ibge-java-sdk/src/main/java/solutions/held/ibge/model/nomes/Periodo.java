package solutions.held.ibge.model.nomes;

import com.fasterxml.jackson.annotation.JsonCreator;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Intervalo de uma década na série histórica de frequência de um nome.
 *
 * <p>A API de Nomes rotula cada faixa da série em notação de intervalo semiaberto: {@code "[1990,2000["}
 * é a década de 1990 (de 1990 inclusive a 2000 exclusive). A primeira faixa, {@code "1930["}, é aberta à
 * esquerda e reúne todos os nascimentos <strong>anteriores</strong> a 1930 — nela, {@link #inicio()} é
 * {@code null} e {@link #anterior()} é {@code true}.</p>
 *
 * <p>O rótulo original é sempre preservado em {@link #original()}; {@code inicio} e {@code fim} são a
 * leitura numérica desse rótulo (ambos {@code null} caso a API introduza uma notação ainda não
 * reconhecida).</p>
 *
 * @param inicio primeiro ano do intervalo, inclusive; {@code null} na faixa aberta inicial
 * @param fim ano final do intervalo, exclusive; {@code null} apenas se o rótulo não puder ser lido
 * @param original o rótulo exatamente como veio da API (por exemplo, {@code "[1990,2000["}); nunca nulo
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public record Periodo(Integer inicio, Integer fim, String original) {

    private static final Pattern INTERVALO = Pattern.compile("\\[(\\d{4}),(\\d{4})\\[");
    private static final Pattern ABERTO_INICIAL = Pattern.compile("(\\d{4})\\[");

    /**
     * Garante que o rótulo original esteja presente.
     */
    public Periodo {
        Objects.requireNonNull(original, "original não pode ser nulo.");
    }

    /**
     * Interpreta o rótulo de período da API ({@code "[1990,2000["}, {@code "1930["}) no intervalo
     * correspondente. Rótulos não reconhecidos são preservados em {@link #original()} com
     * {@code inicio}/{@code fim} nulos, sem lançar exceção.
     *
     * @param texto o rótulo do período; não pode ser nulo
     * @return o período interpretado
     * @throws NullPointerException quando {@code texto} é nulo
     * @since 29/11/2026
     */
    @JsonCreator
    public static Periodo de(String texto) {
        Objects.requireNonNull(texto, "texto não pode ser nulo.");
        String limpo = texto.strip();
        Matcher intervalo = INTERVALO.matcher(limpo);
        if (intervalo.matches()) {
            return new Periodo(Integer.valueOf(intervalo.group(1)), Integer.valueOf(intervalo.group(2)), texto);
        }
        Matcher aberto = ABERTO_INICIAL.matcher(limpo);
        if (aberto.matches()) {
            return new Periodo(null, Integer.valueOf(aberto.group(1)), texto);
        }
        return new Periodo(null, null, texto);
    }

    /**
     * Indica se este é o intervalo aberto inicial (nascimentos anteriores a {@link #fim()}).
     *
     * @return {@code true} quando a faixa é aberta à esquerda
     * @since 29/11/2026
     */
    public boolean anterior() {
        return this.inicio == null && this.fim != null;
    }

    /**
     * Devolve o rótulo original do período.
     *
     * @return o rótulo original
     * @since 29/11/2026
     */
    @Override
    public String toString() {
        return this.original;
    }
}
