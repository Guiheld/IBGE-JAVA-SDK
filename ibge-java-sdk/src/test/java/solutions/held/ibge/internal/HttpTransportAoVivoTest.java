package solutions.held.ibge.internal;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import solutions.held.ibge.IbgeClientConfig;
import solutions.held.ibge.suporte.RequerIbge;

/**
 * Teste de fumaça contra o endpoint <strong>real</strong> do IBGE, exercendo o transporte ponta a ponta
 * contra {@code /api/v1/localidades/regioes} (dado estável: as cinco grandes regiões).
 *
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
class HttpTransportAoVivoTest {

    @Test
    @RequerIbge
    @DisplayName("Lista as cinco regiões do Brasil")
    void listaRegioes() {
        IbgeClientConfig config = IbgeClientConfig.padrao();
        HttpTransport transporte = new HttpTransport(config);

        List<JsonNode> regioes =
                transporte.obterLista(config.urlBase() + "/api/v1/localidades/regioes", JsonNode.class);

        Assertions.assertEquals(5, regioes.size(), "o Brasil tem cinco grandes regiões");

        Set<String> siglas =
                regioes.stream().map(no -> no.get("sigla").asText()).collect(Collectors.toSet());
        Assertions.assertEquals(Set.of("N", "NE", "SE", "S", "CO"), siglas);

        JsonNode norte = regioes.stream()
                .filter(no -> no.get("id").asInt() == 1)
                .findFirst()
                .orElseThrow();
        Assertions.assertEquals("Norte", norte.get("nome").asText());
    }
}
