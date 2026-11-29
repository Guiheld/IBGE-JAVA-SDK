package solutions.held.ibge;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.http.HttpClient;
import java.time.Duration;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import solutions.held.ibge.exception.ErroIbge;

/**
 * Testes offline da {@link IbgeClientConfig} e de seu {@link IbgeClientConfig.Builder}.
 *
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
class IbgeClientConfigTest {

    @Test
    @DisplayName("Padrões esperados")
    void padroes() {
        IbgeClientConfig config = IbgeClientConfig.padrao();

        Assertions.assertEquals(IbgeClientConfig.URL_BASE_PADRAO, config.urlBase());
        Assertions.assertEquals(Duration.ofSeconds(10), config.timeoutConexao());
        Assertions.assertEquals(Duration.ofSeconds(30), config.timeoutResposta());
        Assertions.assertEquals(3, config.maxTentativas());
        Assertions.assertEquals(2.0, config.multiplicadorBackoff());
        Assertions.assertEquals(IbgeClientConfig.VAZAO_PADRAO_POR_SEGUNDO, config.vazaoPorSegundo());
        Assertions.assertTrue(config.httpClient().isEmpty());
        Assertions.assertNotNull(config.objectMapper());
    }

    @Test
    @DisplayName("User-Agent traz a versão injetada pelo build (não 'dev')")
    void userAgentComVersao() {
        String userAgent = IbgeClientConfig.padrao().userAgent();

        Assertions.assertTrue(userAgent.startsWith("IBGE-JAVA-SDK/"), userAgent);
        Assertions.assertNotEquals(
                "IBGE-JAVA-SDK/dev", userAgent, "o resource filtering do Maven deve injetar a versão");
    }

    @Test
    @DisplayName("O mapper padrão tolera campos desconhecidos")
    void mapperToleranteACamposDesconhecidos() throws Exception {
        ObjectMapper mapper = IbgeClientConfig.mapperPadrao();

        ErroIbge erro =
                mapper.readValue("{\"statusCode\":400,\"message\":\"x\",\"desconhecido\":true}", ErroIbge.class);

        Assertions.assertEquals(400, erro.statusCode());
        Assertions.assertEquals("x", erro.message());
    }

    @Test
    @DisplayName("HttpClient fornecido fica disponível")
    void httpClientFornecido() {
        HttpClient cliente = HttpClient.newHttpClient();

        IbgeClientConfig config = IbgeClientConfig.builder().httpClient(cliente).build();

        Assertions.assertTrue(config.httpClient().isPresent());
        Assertions.assertSame(cliente, config.httpClient().orElseThrow());
    }

    @Test
    @DisplayName("Validações do build rejeitam parâmetros inválidos")
    void validacoes() {
        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> IbgeClientConfig.builder().urlBase("  ").build());
        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> IbgeClientConfig.builder().maxTentativas(0).build());
        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> IbgeClientConfig.builder().multiplicadorBackoff(0.5).build());
        Assertions.assertThrows(
                NullPointerException.class,
                () -> IbgeClientConfig.builder().timeoutConexao(null).build());
    }
}
