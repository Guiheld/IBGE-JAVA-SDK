package solutions.held.ibge.suporte;

import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.platform.engine.TestSource;
import org.junit.platform.engine.TestTag;
import org.junit.platform.engine.discovery.DiscoverySelectors;
import org.junit.platform.engine.support.descriptor.MethodSource;
import org.junit.platform.launcher.Launcher;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.TestIdentifier;
import org.junit.platform.launcher.TestPlan;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;

/**
 * Meta-teste de completude: garante que toda rota catalogada em {@link RotaIbge} tenha ao menos um
 * teste offline e um teste ao vivo que a declarem via {@link CobreRota}.
 *
 * <p>Descobre (sem executar) todos os testes da SDK pelo {@code junit-platform-launcher}, lê a anotação
 * {@link CobreRota} de cada função de teste e classifica a cobertura pela presença da tag
 * {@code "ao-vivo"} (aplicada por {@link RequerIbge}). Falha listando as lacunas, materializando a
 * promessa de que nenhuma rota fica de fora.</p>
 *
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
class CoberturaDeRotasTest {

    private static final String TAG_AO_VIVO = "ao-vivo";

    @Test
    @DisplayName("Toda rota catalogada tem teste offline e ao vivo")
    void cobertura() {
        Map<RotaIbge, boolean[]> cobertura = new EnumMap<>(RotaIbge.class);
        for (RotaIbge rota : RotaIbge.values()) {
            cobertura.put(rota, new boolean[2]); // [0] = offline, [1] = ao vivo
        }

        Launcher launcher = LauncherFactory.create();
        LauncherDiscoveryRequest requisicao = LauncherDiscoveryRequestBuilder.request()
                .selectors(DiscoverySelectors.selectPackage("solutions.held.ibge"))
                .build();
        TestPlan plano = launcher.discover(requisicao);

        Deque<TestIdentifier> pilha = new ArrayDeque<>(plano.getRoots());
        while (!pilha.isEmpty()) {
            TestIdentifier identificador = pilha.pop();
            pilha.addAll(plano.getChildren(identificador));
            if (!identificador.isTest()) {
                continue;
            }
            Optional<CobreRota> anotacao =
                    lerCobreRota(identificador.getSource().orElse(null));
            if (anotacao.isEmpty()) {
                continue;
            }
            boolean aoVivo = identificador.getTags().contains(TestTag.create(TAG_AO_VIVO));
            for (RotaIbge rota : anotacao.get().value()) {
                cobertura.get(rota)[aoVivo ? 1 : 0] = true;
            }
        }

        List<String> lacunas = new ArrayList<>();
        cobertura.forEach((rota, marcas) -> {
            if (!marcas[0]) {
                lacunas.add(rota + " sem teste offline");
            }
            if (!marcas[1]) {
                lacunas.add(rota + " sem teste ao vivo");
            }
        });
        Assertions.assertTrue(lacunas.isEmpty(), "Rotas sem cobertura completa: " + lacunas);
    }

    private static Optional<CobreRota> lerCobreRota(TestSource fonte) {
        if (!(fonte instanceof MethodSource metodoFonte)) {
            return Optional.empty();
        }
        try {
            Method metodo = metodoFonte.getJavaMethod();
            return Optional.ofNullable(metodo.getAnnotation(CobreRota.class));
        } catch (RuntimeException e) {
            return Optional.empty();
        }
    }
}
