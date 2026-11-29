package solutions.held.ibge.model.localidades;

import java.util.Optional;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Testes offline do enum {@link Uf}.
 *
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
class UfTest {

    @Test
    @DisplayName("Tem exatamente 27 unidades da federação")
    void vinteSete() {
        Assertions.assertEquals(27, Uf.values().length);
    }

    @Test
    @DisplayName("Códigos, siglas e regiões conhecidos")
    void dadosConhecidos() {
        Assertions.assertEquals(35, Uf.SP.codigo());
        Assertions.assertEquals("SP", Uf.SP.sigla());
        Assertions.assertEquals("São Paulo", Uf.SP.nome());
        Assertions.assertEquals(GrandeRegiao.SUDESTE, Uf.SP.regiao());
        Assertions.assertEquals(GrandeRegiao.SUL, Uf.PR.regiao());
        Assertions.assertEquals(53, Uf.DF.codigo());
    }

    @Test
    @DisplayName("Resolve por código e por sigla; desconhecido vira vazio")
    void resolucao() {
        Assertions.assertEquals(Optional.of(Uf.SP), Uf.fromCodigo(35));
        Assertions.assertEquals(Optional.of(Uf.PR), Uf.fromSigla("pr"));
        Assertions.assertTrue(Uf.fromCodigo(99).isEmpty());
        Assertions.assertTrue(Uf.fromSigla("ZZ").isEmpty());
        Assertions.assertTrue(Uf.fromSigla(null).isEmpty());
    }
}
