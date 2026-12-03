package solutions.held.ibge.model.agregados;

import com.fasterxml.jackson.annotation.JsonCreator;
import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;

/**
 * Um valor observado na série de dados de um agregado, com o seu {@link EstadoValor}.
 *
 * <p>
 *     O SIDRA devolve cada célula da série como texto: ora um número ({@code "0.56"}), ora um sentinela de
 *     situação especial. Este tipo interpreta o texto cru uma única vez e expõe o resultado de forma
 *     segura: {@link #valor()} é o número quando há um ({@code null} nas ausências), {@link #estado()}
 *     diz qual é o caso e {@link #bruto()} preserva o texto original.
 * </p>
 *
 * <p>
 *     Atenção ao sentinela {@code "-"}: ele é <strong>zero absoluto</strong> (o fenômeno vale zero), então
 *     {@link #valor()} é {@link BigDecimal#ZERO} e {@link #presente()} é {@code true} — somá-lo como se
 *     fosse ausência estaria errado. Já {@code ".."}, {@code "..."} e {@code "X"} são ausências de fato
 *     ({@link #valor()} nulo, {@link #presente()} falso).
 * </p>
 *
 * @param valor o número, ou {@code null} quando ausente; é {@link BigDecimal#ZERO} no zero absoluto
 * @param estado o estado que classifica a célula
 * @param bruto o texto exatamente como veio da API; nunca nulo
 * @author Guilherme A. Held
 * @since 30/11/2026
 */
public record Valor(BigDecimal valor, EstadoValor estado, String bruto) {

    /**
     * Garante estado e texto bruto presentes.
     */
    public Valor {
        Objects.requireNonNull(estado, "estado não pode ser nulo.");
        Objects.requireNonNull(bruto, "bruto não pode ser nulo.");
    }

    /**
     * Interpreta o texto cru de uma célula do SIDRA no valor e estado correspondentes. Rótulos não
     * reconhecidos viram {@link EstadoValor#DESCONHECIDO} com o bruto preservado, sem lançar exceção.
     *
     * @param bruto o texto da célula (por exemplo, {@code "0.56"}, {@code "-"}, {@code "..."}); não nulo
     * @return o valor interpretado
     * @throws NullPointerException quando {@code bruto} é nulo
     * @since 30/11/2026
     */
    @JsonCreator
    public static Valor de(String bruto) {
        Objects.requireNonNull(bruto, "bruto não pode ser nulo.");
        String texto = bruto.strip();
        return switch (texto) {
            case "-" -> new Valor(BigDecimal.ZERO, EstadoValor.ZERO_ABSOLUTO, bruto);
            case ".." -> new Valor(null, EstadoValor.NAO_APLICAVEL, bruto);
            case "..." -> new Valor(null, EstadoValor.INDISPONIVEL, bruto);
            case "X", "x" -> new Valor(null, EstadoValor.SIGILOSO, bruto);
            default -> interpretarNumero(texto, bruto);
        };
    }

    private static Valor interpretarNumero(String texto, String bruto) {
        try {
            return new Valor(new BigDecimal(texto), EstadoValor.PRESENTE, bruto);
        } catch (NumberFormatException e) {
            return new Valor(null, EstadoValor.DESCONHECIDO, bruto);
        }
    }

    /**
     * Indica se há um número utilizável (inclui o zero absoluto do sentinela {@code "-"}).
     *
     * @return {@code true} quando {@link #valor()} não é nulo
     * @since 30/11/2026
     */
    public boolean presente() {
        return this.valor != null;
    }

    /**
     * Indica se o valor é uma ausência ({@code ".."}, {@code "..."}, {@code "X"} ou rótulo desconhecido).
     *
     * @return {@code true} quando não há número
     * @since 30/11/2026
     */
    public boolean ausente() {
        return this.valor == null;
    }

    /**
     * Devolve o número como {@link Optional}, vazio quando ausente.
     *
     * @return o número, ou vazio
     * @since 30/11/2026
     */
    public Optional<BigDecimal> comoBigDecimal() {
        return Optional.ofNullable(this.valor);
    }
}
