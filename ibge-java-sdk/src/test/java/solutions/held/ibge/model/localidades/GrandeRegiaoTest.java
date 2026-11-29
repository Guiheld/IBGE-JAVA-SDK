package solutions.held.ibge.model.localidades;

import java.util.Optional;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Testes offline do enum {@link GrandeRegiao}.
 *
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
class GrandeRegiaoTest {

    @Test
    @DisplayName("Tem exatamente 5 grandes regiões")
    void cinco() {
        Assertions.assertEquals(5, GrandeRegiao.values().length);
    }

    @Test
    @DisplayName("Códigos e siglas conhecidos")
    void dadosConhecidos() {
        Assertions.assertEquals(3, GrandeRegiao.SUDESTE.codigo());
        Assertions.assertEquals("SE", GrandeRegiao.SUDESTE.sigla());
        Assertions.assertEquals("Centro-Oeste", GrandeRegiao.CENTRO_OESTE.nome());
    }

    @Test
    @DisplayName("Resolve por código e por sigla; desconhecido vira vazio")
    void resolucao() {
        Assertions.assertEquals(Optional.of(GrandeRegiao.SUDESTE), GrandeRegiao.fromCodigo(3));
        Assertions.assertEquals(Optional.of(GrandeRegiao.NORTE), GrandeRegiao.fromSigla("n"));
        Assertions.assertTrue(GrandeRegiao.fromCodigo(9).isEmpty());
        Assertions.assertTrue(GrandeRegiao.fromSigla(null).isEmpty());
    }
}
