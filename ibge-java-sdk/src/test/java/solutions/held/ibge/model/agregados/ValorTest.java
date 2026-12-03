package solutions.held.ibge.model.agregados;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Testes do value-object {@link Valor}: a interpretação do texto cru do SIDRA em número ou sentinela — com
 * destaque para o {@code "-"} (zero absoluto, presente) contra as ausências ({@code ".."}, {@code "..."},
 * {@code "X"}) e contra um número negativo (que não é o sentinela).
 *
 * @author Guilherme A. Held
 * @since 30/11/2026
 */
class ValorTest {

    @Test
    @DisplayName("'-' é zero absoluto (presente); número e negativo são presentes; '..'/'...'/'X' são ausências")
    void interpretacao() {
        Valor zero = Valor.de("-");
        Assertions.assertEquals(EstadoValor.ZERO_ABSOLUTO, zero.estado());
        Assertions.assertTrue(zero.presente(), "o traço é zero de verdade, não ausência");
        Assertions.assertEquals(0, BigDecimal.ZERO.compareTo(zero.valor()));
        Assertions.assertEquals(
                0, BigDecimal.ZERO.compareTo(zero.comoBigDecimal().orElseThrow()));

        Valor numero = Valor.de("0.56");
        Assertions.assertEquals(EstadoValor.PRESENTE, numero.estado());
        Assertions.assertEquals(0, new BigDecimal("0.56").compareTo(numero.valor()));
        Assertions.assertEquals("0.56", numero.bruto());

        Valor negativo = Valor.de("-0.04");
        Assertions.assertEquals(EstadoValor.PRESENTE, negativo.estado(), "um negativo não é o sentinela '-'");
        Assertions.assertEquals(0, new BigDecimal("-0.04").compareTo(negativo.valor()));

        Assertions.assertEquals(EstadoValor.NAO_APLICAVEL, Valor.de("..").estado());
        Assertions.assertEquals(EstadoValor.INDISPONIVEL, Valor.de("...").estado());
        Assertions.assertEquals(EstadoValor.SIGILOSO, Valor.de("X").estado());
        for (Valor ausente : List.of(Valor.de(".."), Valor.de("..."), Valor.de("X"))) {
            Assertions.assertTrue(ausente.ausente());
            Assertions.assertFalse(ausente.presente());
            Assertions.assertTrue(ausente.comoBigDecimal().isEmpty());
            Assertions.assertNull(ausente.valor());
        }

        Valor desconhecido = Valor.de("?!");
        Assertions.assertEquals(EstadoValor.DESCONHECIDO, desconhecido.estado());
        Assertions.assertTrue(desconhecido.ausente());
        Assertions.assertEquals("?!", desconhecido.bruto());

        // Casa sobre o texto com strip, mas preserva o bruto.
        Valor comEspaco = Valor.de("  -  ");
        Assertions.assertEquals(EstadoValor.ZERO_ABSOLUTO, comEspaco.estado());
        Assertions.assertEquals("  -  ", comEspaco.bruto());

        Assertions.assertThrows(NullPointerException.class, () -> Valor.de(null));
    }
}
