import java.util.List;
import solutions.held.ibge.IbgeClient;
import solutions.held.ibge.model.pesquisas.Indicador;
import solutions.held.ibge.model.pesquisas.Pesquisa;
import solutions.held.ibge.model.pesquisas.RankingPesquisa;
import solutions.held.ibge.model.pesquisas.ResultadoLocalidade;

/**
 * Exemplo de uso da sub-API de Pesquisas: o catálogo, uma pesquisa com seus períodos, a árvore de
 * indicadores de um período, os resultados de um indicador por localidade e o ranking das localidades por
 * um indicador. Usa a MUNIC (pesquisa {@code 1}), período {@code 2017} e os indicadores {@code 74455} (no
 * município de São Paulo) e {@code 74457} (ranque dos municípios).
 *
 * @author Guilherme A. Held
 * @since 04/12/2026
 */
public final class ExemploPesquisas {

    private ExemploPesquisas() {}

    /**
     * Executa o exemplo.
     *
     * @param args não utilizados
     * @since 04/12/2026
     */
    public static void main(String[] args) {
        IbgeClient ibge = IbgeClient.criar();

        System.out.println("== Catálogo de pesquisas ==");
        List<Pesquisa> catalogo = ibge.pesquisas().listarPesquisas();
        System.out.println("Total de pesquisas: " + catalogo.size());

        System.out.println();
        System.out.println("== Pesquisa 1 (MUNIC) e seus períodos ==");
        Pesquisa munic = ibge.pesquisas().buscarPesquisa(1).orElseThrow();
        System.out.printf("%d - %s%n", munic.id(), munic.nome());
        System.out.printf("  %d períodos; mais recentes: %s%n", munic.periodos().size(), munic.periodos().stream()
                .skip(Math.max(0, munic.periodos().size() - 3))
                .map(p -> p.periodo())
                .toList());

        System.out.println();
        System.out.println("== Indicadores de topo (MUNIC 2017) ==");
        List<Indicador> indicadores = ibge.pesquisas().listarIndicadores(1, "2017");
        System.out.println("Indicadores de topo: " + indicadores.size());
        indicadores.stream()
                .limit(3)
                .forEach(i -> System.out.printf("  %s  %s (%d sub-indicadores)%n", i.posicao(), i.indicador(), i.children()
                        .size()));

        System.out.println();
        System.out.println("== Resultado do indicador 74455 no município de São Paulo ==");
        List<ResultadoLocalidade> resultados = ibge.pesquisas().consultarResultados(1, "2017", 74455, "N6", 3550308);
        resultados.forEach(r -> r.valores()
                .forEach((periodo, valor) ->
                        System.out.printf("  localidade %s, %s = %s%n", r.localidade(), periodo, valor)));

        System.out.println();
        System.out.println("== Ranking dos municípios pelo indicador 74457 (MUNIC 2017) ==");
        RankingPesquisa ranking = ibge.pesquisas().consultarRanking(1, "2017", 74457).orElseThrow();
        System.out.printf("Localidades ranqueadas: %d (contexto %s)%n", ranking.colocacoes().size(), ranking.contexto());
        ranking.colocacoes().stream()
                .limit(5)
                .forEach(c -> System.out.printf(
                        "  posição %d (ranking %d): localidade %s = %s%n",
                        c.posicao(), c.ranking(), c.localidade(), c.valor()));
    }
}
