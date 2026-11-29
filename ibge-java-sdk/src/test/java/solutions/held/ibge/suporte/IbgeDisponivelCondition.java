package solutions.held.ibge.suporte;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import org.junit.jupiter.api.extension.ConditionEvaluationResult;
import org.junit.jupiter.api.extension.ExecutionCondition;
import org.junit.jupiter.api.extension.ExtensionContext;

/**
 * Condição JUnit 5 que verifica, uma única vez por execução, se o serviço de dados do IBGE está no
 * ar.
 *
 * <p>Quando não está, os testes anotados com {@link RequerIbge} são <strong>pulados</strong>
 * (abortados como <em>skipped</em>), nunca marcados como falha — o serviço do IBGE fica
 * indisponível com alguma frequência e isso não deve pintar o CI de vermelho. O resultado do
 * <em>health-check</em> é memorizado para não repetir a sondagem a cada teste.</p>
 *
 * @author Guilherme A. Held
 * @since 28/11/2026
 */
public final class IbgeDisponivelCondition implements ExecutionCondition {

    private static final String URL_HEALTH = "https://servicodados.ibge.gov.br/api/v1/localidades/regioes";

    private static volatile Boolean disponivel;

    @Override
    public ConditionEvaluationResult evaluateExecutionCondition(ExtensionContext context) {
        if (verificar()) {
            return ConditionEvaluationResult.enabled("IBGE disponível");
        }
        return ConditionEvaluationResult.disabled("IBGE indisponível — teste ao vivo pulado");
    }

    private static boolean verificar() {
        Boolean cache = disponivel;
        if (cache != null) {
            return cache;
        }
        synchronized (IbgeDisponivelCondition.class) {
            if (disponivel == null) {
                disponivel = sondar();
            }
            return disponivel;
        }
    }

    private static boolean sondar() {
        try {
            HttpClient cliente = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(10))
                    .build();
            HttpRequest requisicao = HttpRequest.newBuilder(URI.create(URL_HEALTH))
                    .header("User-Agent", "ibge-java-sdk-tests/health-check")
                    .timeout(Duration.ofSeconds(15))
                    .GET()
                    .build();
            HttpResponse<Void> resposta = cliente.send(requisicao, HttpResponse.BodyHandlers.discarding());
            return resposta.statusCode() >= 200 && resposta.statusCode() < 300;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        } catch (Exception e) {
            return false;
        }
    }
}
