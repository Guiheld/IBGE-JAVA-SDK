package solutions.held.ibge.spring;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Propriedades de configuração da SDK do IBGE, sob o prefixo {@code ibge} no {@code application.yml} /
 * {@code application.properties}.
 *
 * <p>
 *     Todos os campos são opcionais: um campo não informado ({@code null}) mantém o padrão da SDK
 *     ({@link solutions.held.ibge.IbgeClientConfig}). As durações aceitam o formato do Spring
 *     ({@code 30s}, {@code 500ms}). O que não cabe em propriedade — um {@code HttpClient} próprio ou um
 *     {@code ObjectMapper} custom — vai por um {@link IbgeClientConfigCustomizer}.
 * </p>
 *
 * <p>
 *     Um valor <strong>em branco</strong> não é o mesmo que ausente: valores inválidos (por exemplo, uma
 *     url base ou um {@code user-agent} vazios, {@code max-tentativas} igual a 0 ou
 *     {@code multiplicador-backoff} menor que 1.0) são rejeitados na validação da configuração e
 *     <strong>falham a inicialização do contexto</strong>, em vez de recuar ao padrão.
 * </p>
 *
 * @param urlBase endereço base do serviço (padrão: {@code https://servicodados.ibge.gov.br})
 * @param timeoutConexao tempo limite de estabelecimento de conexão
 * @param timeoutResposta tempo limite de resposta por requisição
 * @param maxTentativas número máximo de tentativas por requisição (mínimo 1)
 * @param backoffInicial atraso inicial do backoff entre tentativas
 * @param backoffMaximo atraso máximo do backoff entre tentativas
 * @param multiplicadorBackoff multiplicador do backoff exponencial (mínimo 1.0)
 * @param vazaoPorSegundo vazão máxima de requisições por segundo (0 ou negativo desliga o limitador)
 * @param userAgent identificação enviada no cabeçalho {@code User-Agent}
 * @author Guilherme A. Held
 * @since 03/12/2026
 */
@ConfigurationProperties(prefix = "ibge")
public record IbgeProperties(
        String urlBase,
        Duration timeoutConexao,
        Duration timeoutResposta,
        Integer maxTentativas,
        Duration backoffInicial,
        Duration backoffMaximo,
        Double multiplicadorBackoff,
        Double vazaoPorSegundo,
        String userAgent) {}
