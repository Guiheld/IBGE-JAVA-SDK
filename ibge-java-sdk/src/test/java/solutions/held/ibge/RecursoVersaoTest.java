package solutions.held.ibge;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStream;
import java.util.Properties;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Valida que o <em>resource filtering</em> do Maven injetou a versão real em
 * {@code /ibge-java-sdk.properties} — base do User-Agent dinâmico. Teste offline (sem rede).
 *
 * @author Guilherme A. Held
 * @since 28/11/2026
 */
class RecursoVersaoTest {

    @Test
    @DisplayName("ibge-java-sdk.properties tem versão resolvida (sem placeholder ${...})")
    void versaoResolvida() throws Exception {
        Properties props = new Properties();
        try (InputStream in = getClass().getResourceAsStream("/ibge-java-sdk.properties")) {
            assertNotNull(in, "recurso /ibge-java-sdk.properties não encontrado no classpath");
            props.load(in);
        }
        String versao = props.getProperty("version");
        assertAll(
                () -> assertNotNull(versao, "propriedade 'version' ausente"),
                () -> assertFalse(versao.isBlank(), "propriedade 'version' em branco"),
                () -> assertFalse(versao.contains("${"), "version não foi filtrada: " + versao),
                () -> assertFalse(
                        versao.equals("dev"), "version caiu no fallback 'dev' (o resource filtering não rodou)"),
                () -> assertTrue(
                        versao.matches("\\d+\\.\\d+\\.\\d+.*"),
                        "version não parece um semver MAJOR.MINOR.PATCH: " + versao));
    }
}
