package solutions.held.ibge.model.nomes;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Testes do enum {@link Decada}: o mapeamento de um ano de nascimento à sua década (a lógica de faixa que
 * justifica o enum — a década inexistente, antes de 1930 ou a partir de 2020, evita o {@code HTTP 500} do
 * IBGE) e os limites inclusivos de cada década.
 *
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
class DecadaTest {

    @Test
    @DisplayName("doAno mapeia o ano à década (com os limites) e rejeita fora da faixa; anoFinal fecha a década")
    void doAnoEAnoFinal() {
        Assertions.assertEquals(Decada.DE_1990, Decada.doAno(1995).orElseThrow());
        Assertions.assertEquals(Decada.DE_1930, Decada.doAno(1930).orElseThrow(), "limite inferior inclusivo");
        Assertions.assertEquals(Decada.DE_2010, Decada.doAno(2010).orElseThrow());
        Assertions.assertEquals(Decada.DE_2010, Decada.doAno(2019).orElseThrow(), "limite superior inclusivo");
        Assertions.assertTrue(Decada.doAno(1929).isEmpty(), "antes de 1930 não tem década publicada");
        Assertions.assertTrue(Decada.doAno(2020).isEmpty(), "2020+ não tem década publicada");

        Assertions.assertEquals(1990, Decada.DE_1990.anoInicial());
        Assertions.assertEquals(1999, Decada.DE_1990.anoFinal());
        Assertions.assertEquals(2019, Decada.DE_2010.anoFinal());
    }
}
