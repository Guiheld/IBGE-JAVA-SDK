package solutions.held.ibge.internal;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Testes offline do {@link QueryParams}.
 *
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
class QueryParamsTest {

    @Test
    @DisplayName("Começa vazio e deixa de estar ao adicionar")
    void vazio() {
        QueryParams params = new QueryParams();
        Assertions.assertTrue(params.vazio());

        params.adicionar("a", 1);
        Assertions.assertFalse(params.vazio());
    }

    @Test
    @DisplayName("Ignora valores nulos")
    void ignoraNulos() {
        QueryParams params = new QueryParams().adicionar("a", null).adicionar("b", 2);

        Assertions.assertEquals("b=2", params.paraQueryString());
    }

    @Test
    @DisplayName("Preserva a ordem de inserção")
    void preservaOrdem() {
        QueryParams params = new QueryParams().adicionar("primeiro", 1).adicionar("segundo", 2);

        Assertions.assertEquals("primeiro=1&segundo=2", params.paraQueryString());
    }

    @Test
    @DisplayName("Codifica nomes e valores")
    void codifica() {
        QueryParams params = new QueryParams().adicionar("q", "a b/ç");

        Assertions.assertEquals("q=a+b%2F%C3%A7", params.paraQueryString());
    }
}
