package solutions.held.ibge.spring;

import java.util.function.Consumer;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import solutions.held.ibge.IbgeClient;
import solutions.held.ibge.IbgeClientConfig;

/**
 * Auto-configuração Spring Boot da SDK de dados públicos do IBGE.
 *
 * <p>
 *     Monta um {@link IbgeClientConfig} a partir das propriedades {@code ibge.*}
 *     ({@link IbgeProperties}) e dos {@link IbgeClientConfigCustomizer} declarados (aplicados por último,
 *     têm a palavra final), e expõe um {@link IbgeClient} pronto para injeção. Ambos os beans são
 *     {@link ConditionalOnMissingBean}, então o aplicativo pode fornecer os seus e sobrepor os padrões.
 * </p>
 *
 * @author Guilherme A. Held
 * @since 03/12/2026
 */
@AutoConfiguration
@ConditionalOnClass(IbgeClient.class)
@EnableConfigurationProperties(IbgeProperties.class)
public class IbgeAutoConfiguration {

    /**
     * Constrói a configuração da SDK a partir das propriedades e dos customizadores.
     *
     * @param propriedades as propriedades {@code ibge.*}
     * @param customizadores os customizadores declarados (aplicados após as propriedades)
     * @return a configuração montada
     * @since 03/12/2026
     */
    @Bean
    @ConditionalOnMissingBean
    public IbgeClientConfig ibgeClientConfig(
            IbgeProperties propriedades, ObjectProvider<IbgeClientConfigCustomizer> customizadores) {
        IbgeClientConfig.Builder builder = IbgeClientConfig.builder();
        aplicar(propriedades.urlBase(), builder::urlBase);
        aplicar(propriedades.timeoutConexao(), builder::timeoutConexao);
        aplicar(propriedades.timeoutResposta(), builder::timeoutResposta);
        aplicar(propriedades.maxTentativas(), builder::maxTentativas);
        aplicar(propriedades.backoffInicial(), builder::backoffInicial);
        aplicar(propriedades.backoffMaximo(), builder::backoffMaximo);
        aplicar(propriedades.multiplicadorBackoff(), builder::multiplicadorBackoff);
        aplicar(propriedades.vazaoPorSegundo(), builder::vazaoPorSegundo);
        aplicar(propriedades.userAgent(), builder::userAgent);
        customizadores.orderedStream().forEach(customizador -> customizador.customize(builder));
        return builder.build();
    }

    /**
     * Cria o cliente da SDK a partir da configuração.
     *
     * @param config a configuração da SDK
     * @return o cliente pronto para injeção
     * @since 03/12/2026
     */
    @Bean
    @ConditionalOnMissingBean
    public IbgeClient ibgeClient(IbgeClientConfig config) {
        return IbgeClient.comConfig(config);
    }

    private static <T> void aplicar(T valor, Consumer<T> ajuste) {
        if (valor != null) {
            ajuste.accept(valor);
        }
    }
}
