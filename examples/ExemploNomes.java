import java.util.List;
import solutions.held.ibge.IbgeClient;
import solutions.held.ibge.model.localidades.Uf;
import solutions.held.ibge.model.nomes.Decada;
import solutions.held.ibge.model.nomes.FrequenciaNome;
import solutions.held.ibge.model.nomes.FrequenciaNomeLocalidade;
import solutions.held.ibge.model.nomes.RankingNome;
import solutions.held.ibge.model.nomes.Sexo;
import solutions.held.ibge.nomes.ConsultaNomes;

/**
 * Exemplo de uso da sub-API de Nomes (Censo): a série histórica de frequência de um nome por década, a
 * consulta de vários nomes de uma vez, a frequência agrupada por UF (proporção por 100 mil habitantes), o
 * ranking dos nomes mais frequentes e os recortes tipados por sexo, localidade e década.
 *
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public final class ExemploNomes {

    private ExemploNomes() {}

    /**
     * Executa o exemplo.
     *
     * @param args não utilizados
     * @since 29/11/2026
     */
    public static void main(String[] args) {
        IbgeClient ibge = IbgeClient.criar();

        System.out.println("== Frequência histórica de MARIA ==");
        FrequenciaNome maria = ibge.nomes().buscarFrequencia("maria").orElseThrow();
        System.out.printf("%s (localidade %s)%n", maria.nome(), maria.localidade());
        maria.periodos().forEach(p -> {
            String faixa = p.periodo().anterior() ? "antes de " + p.periodo().fim() : p.periodo().original();
            System.out.printf("    %-14s %,d%n", faixa, p.frequencia());
        });

        System.out.println();
        System.out.println("== Vários nomes de uma vez (a ordem da resposta não segue a consulta) ==");
        List<FrequenciaNome> series = ibge.nomes().listarFrequencias(List.of("maria", "jose", "ana"));
        series.forEach(f -> {
            long total = f.periodos().stream().mapToLong(p -> p.frequencia()).sum();
            System.out.printf("    %-8s total ~ %,d%n", f.nome(), total);
        });

        System.out.println();
        System.out.println("== MARIA por UF (5 maiores proporções por 100 mil hab.) ==");
        List<FrequenciaNomeLocalidade> porUf = ibge.nomes().listarFrequenciasPorUf("maria");
        porUf.stream()
                .limit(5)
                .forEach(l -> System.out.printf(
                        "    UF %s: %,d registros, proporção %.1f%n", l.localidade(), l.frequencia(), l.proporcao()));

        System.out.println();
        System.out.println("== Ranking nacional (top 5) ==");
        ibge.nomes().listarRanking().stream()
                .limit(5)
                .forEach(r -> System.out.printf("    %2d. %-10s %,d%n", r.ranking(), r.nome(), r.frequencia()));

        System.out.println();
        System.out.println("== Ranking feminino no Rio de Janeiro, década de 1990 (top 5) ==");
        ConsultaNomes recorte = ConsultaNomes.criar().naUf(Uf.RJ).comSexo(Sexo.FEMININO);
        List<RankingNome> recortado = ibge.nomes().listarRanking(Decada.DE_1990, recorte);
        recortado.stream()
                .limit(5)
                .forEach(r -> System.out.printf("    %2d. %-10s %,d%n", r.ranking(), r.nome(), r.frequencia()));

        System.out.println();
        System.out.println("== Validação local: a década é restrita às válidas (evita o 500) ==");
        System.out.println("    Decada.doAno(1987) -> " + Decada.doAno(1987).orElseThrow());
        System.out.println("    Decada.doAno(1850) -> " + Decada.doAno(1850));
    }
}
