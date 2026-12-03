package solutions.held.ibge.spring;

import solutions.held.ibge.IbgeClientConfig;

/**
 * Gancho para ajustar a configuração da SDK do IBGE além do que as propriedades {@code ibge.*} cobrem.
 *
 * <p>
 *     Declare um bean deste tipo para personalizar o que não cabe numa propriedade — um
 *     {@link java.net.http.HttpClient} próprio (proxy, executor, configuração corporativa) ou um
 *     {@link com.fasterxml.jackson.databind.ObjectMapper} custom, por exemplo. Os customizadores são
 *     aplicados <strong>depois</strong> das propriedades, então têm a palavra final; quando há vários,
 *     a ordem segue {@link org.springframework.core.annotation.Order @Order}.
 * </p>
 *
 * <pre>{@code
 * @Bean
 * IbgeClientConfigCustomizer meuProxy() {
 *     return builder -> builder.httpClient(HttpClient.newBuilder().proxy(seletor).build());
 * }
 * }</pre>
 *
 * @author Guilherme A. Held
 * @since 03/12/2026
 */
@FunctionalInterface
public interface IbgeClientConfigCustomizer {

    /**
     * Ajusta o construtor da configuração antes de ela ser construída.
     *
     * @param builder o construtor de {@link IbgeClientConfig} a ajustar
     * @since 03/12/2026
     */
    void customize(IbgeClientConfig.Builder builder);
}
