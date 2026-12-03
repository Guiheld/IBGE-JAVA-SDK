package solutions.held.ibge.spring;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import solutions.held.ibge.IbgeClient;
import solutions.held.ibge.IbgeClientConfig;

/**
 * Testes da auto-configuração do starter, com {@link ApplicationContextRunner} (sem subir um aplicativo
 * real) — cobrindo: os beans padrão (com os valores de fábrica); todas as propriedades {@code ibge.*}
 * aplicadas (inclusive durações no formato do Spring); o customizador vencendo a propriedade e a ordem
 * entre vários customizadores (@Order); o bean do próprio aplicativo (cliente e configuração) sendo
 * respeitado e consumido; uma propriedade inválida falhando a inicialização; e o arquivo de registro.
 *
 * @author Guilherme A. Held
 * @since 03/12/2026
 */
class IbgeAutoConfiguracaoTest {

    private static final String RECURSO_IMPORTS =
            "/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports";
    private static final String AUTO_CONFIG = "solutions.held.ibge.spring.IbgeAutoConfiguration";

    private final ApplicationContextRunner runner =
            new ApplicationContextRunner().withConfiguration(AutoConfigurations.of(IbgeAutoConfiguration.class));

    @Test
    @DisplayName("Por padrão, cria o cliente e a configuração com os valores de fábrica")
    void criaClienteEConfigPorPadrao() {
        this.runner.run(contexto -> {
            assertThat(contexto).hasSingleBean(IbgeClient.class);
            assertThat(contexto).hasSingleBean(IbgeClientConfig.class);
            IbgeClientConfig config = contexto.getBean(IbgeClientConfig.class);
            assertThat(config.maxTentativas()).isEqualTo(3);
            assertThat(config.vazaoPorSegundo()).isEqualTo(3.0);
            assertThat(config.userAgent()).startsWith("IBGE-JAVA-SDK/");
        });
    }

    @Test
    @DisplayName("Todas as propriedades ibge.* declaradas são aplicadas (durações no formato do Spring)")
    void aplicaTodasAsPropriedades() {
        this.runner
                .withPropertyValues(
                        "ibge.url-base=http://exemplo.test",
                        "ibge.timeout-conexao=5s",
                        "ibge.timeout-resposta=45s",
                        "ibge.max-tentativas=7",
                        "ibge.backoff-inicial=250ms",
                        "ibge.backoff-maximo=20s",
                        "ibge.multiplicador-backoff=3.0",
                        "ibge.vazao-por-segundo=1.5",
                        "ibge.user-agent=meu/1.0")
                .run(contexto -> {
                    IbgeClientConfig config = contexto.getBean(IbgeClientConfig.class);
                    assertThat(config.urlBase()).isEqualTo("http://exemplo.test");
                    assertThat(config.timeoutConexao()).isEqualTo(Duration.ofSeconds(5));
                    assertThat(config.timeoutResposta()).isEqualTo(Duration.ofSeconds(45));
                    assertThat(config.maxTentativas()).isEqualTo(7);
                    assertThat(config.backoffInicial()).isEqualTo(Duration.ofMillis(250));
                    assertThat(config.backoffMaximo()).isEqualTo(Duration.ofSeconds(20));
                    assertThat(config.multiplicadorBackoff()).isEqualTo(3.0);
                    assertThat(config.vazaoPorSegundo()).isEqualTo(1.5);
                    assertThat(config.userAgent()).isEqualTo("meu/1.0");
                });
    }

    @Test
    @DisplayName("O customizador é aplicado após as propriedades e tem a palavra final")
    void customizadorTemAPalavraFinal() {
        IbgeClientConfigCustomizer customizador = builder -> builder.maxTentativas(9);
        this.runner
                .withPropertyValues("ibge.max-tentativas=7")
                .withBean(IbgeClientConfigCustomizer.class, () -> customizador)
                .run(contexto -> assertThat(
                                contexto.getBean(IbgeClientConfig.class).maxTentativas())
                        .isEqualTo(9));
    }

    @Test
    @DisplayName("Entre vários customizadores, a ordem (@Order) é respeitada: o último vence")
    void ordemEntreCustomizadores() {
        this.runner
                .withPropertyValues("ibge.max-tentativas=7")
                .withUserConfiguration(DoisCustomizadores.class)
                .run(contexto -> assertThat(
                                contexto.getBean(IbgeClientConfig.class).maxTentativas())
                        .isEqualTo(2));
    }

    @Test
    @DisplayName("Um IbgeClient do próprio aplicativo é respeitado (ConditionalOnMissingBean)")
    void respeitaClienteDoUsuario() {
        IbgeClient proprio = IbgeClient.criar();
        this.runner
                .withBean("ibgeProprio", IbgeClient.class, () -> proprio)
                .run(contexto -> assertThat(contexto.getBean(IbgeClient.class)).isSameAs(proprio));
    }

    @Test
    @DisplayName("Uma IbgeClientConfig do próprio aplicativo é respeitada e consumida pelo cliente auto")
    void configDoUsuarioEhConsumida() {
        IbgeClientConfig propria =
                IbgeClientConfig.builder().urlBase("http://meu.test").build();
        this.runner
                .withBean("configPropria", IbgeClientConfig.class, () -> propria)
                .run(contexto -> {
                    assertThat(contexto).hasSingleBean(IbgeClientConfig.class);
                    assertThat(contexto.getBean(IbgeClientConfig.class)).isSameAs(propria);
                    assertThat(contexto.getBean(IbgeClient.class).config().urlBase())
                            .isEqualTo("http://meu.test");
                });
    }

    @Test
    @DisplayName("Propriedade inválida (max-tentativas=0) falha a inicialização do contexto")
    void propriedadeInvalidaFalha() {
        this.runner
                .withPropertyValues("ibge.max-tentativas=0")
                .run(contexto -> assertThat(contexto).hasFailed());
    }

    @Test
    @DisplayName("O arquivo AutoConfiguration.imports registra a auto-configuração (descoberta real do Boot)")
    void registradaNoImports() throws Exception {
        try (InputStream entrada = getClass().getResourceAsStream(RECURSO_IMPORTS)) {
            assertThat(entrada)
                    .as("o arquivo de registro deve estar no classpath")
                    .isNotNull();
            List<String> linhasAtivas = new String(entrada.readAllBytes(), StandardCharsets.UTF_8)
                    .lines()
                    .map(String::strip)
                    .filter(linha -> !linha.isEmpty() && !linha.startsWith("#"))
                    .toList();
            assertThat(linhasAtivas).containsExactly(AUTO_CONFIG);
        }
    }

    @Configuration
    static class DoisCustomizadores {

        @Bean
        @Order(1)
        IbgeClientConfigCustomizer primeiro() {
            return builder -> builder.maxTentativas(1);
        }

        @Bean
        @Order(2)
        IbgeClientConfigCustomizer segundo() {
            return builder -> builder.maxTentativas(2);
        }
    }
}
