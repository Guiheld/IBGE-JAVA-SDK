/**
 * Auto-configuração Spring Boot para a IBGE-JAVA-SDK.
 *
 * <p>Expõe um {@link solutions.held.ibge.IbgeClient} pronto para injeção, configurável por propriedades
 * {@code ibge.*} ({@link solutions.held.ibge.spring.IbgeProperties}) no {@code application.yml}, com um
 * gancho {@link solutions.held.ibge.spring.IbgeClientConfigCustomizer} para o que não cabe em
 * propriedade. A {@link solutions.held.ibge.spring.IbgeAutoConfiguration} é registrada por
 * {@code AutoConfiguration.imports} e só age quando a SDK está no classpath, cedendo a beans do próprio
 * aplicativo.</p>
 *
 * @author Guilherme A. Held
 * @since 28/11/2026
 */
package solutions.held.ibge.spring;
