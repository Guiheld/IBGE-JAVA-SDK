import java.util.List;
import solutions.held.ibge.IbgeClient;
import solutions.held.ibge.model.agregados.LocalidadeAgregado;
import solutions.held.ibge.model.agregados.MetadadosAgregado;
import solutions.held.ibge.model.agregados.PeriodoAgregado;
import solutions.held.ibge.model.agregados.PesquisaAgregados;

/**
 * Exemplo de uso da sub-API de Agregados (SIDRA): o catálogo de agregados agrupados por pesquisa, os
 * metadados de um agregado (periodicidade, níveis territoriais, variáveis e classificações), os períodos
 * de referência e as localidades por nível. Usa o agregado {@code 1419} (IPCA).
 *
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public final class ExemploAgregados {

    private static final int IPCA = 1419;

    private ExemploAgregados() {}

    /**
     * Executa o exemplo.
     *
     * @param args não utilizados
     * @since 29/11/2026
     */
    public static void main(String[] args) {
        IbgeClient ibge = IbgeClient.criar();

        System.out.println("== Catálogo de agregados (resumo) ==");
        List<PesquisaAgregados> catalogo = ibge.agregados().listarAgregados();
        long totalAgregados =
                catalogo.stream().mapToLong(p -> p.agregados().size()).sum();
        System.out.printf("Pesquisas: %d | agregados: %d%n", catalogo.size(), totalAgregados);
        catalogo.stream()
                .flatMap(p -> p.agregados().stream())
                .filter(a -> a.id() == IPCA)
                .findFirst()
                .ifPresent(a -> System.out.printf("Agregado %d = %s%n", a.id(), a.nome()));

        System.out.println();
        System.out.println("== Metadados do agregado 1419 (IPCA) ==");
        MetadadosAgregado m = ibge.agregados().buscarMetadados(IPCA).orElseThrow();
        System.out.printf(
                "%s | pesquisa: %s%n  periodicidade: %s de %d a %d%n",
                m.nome(),
                m.pesquisa(),
                m.periodicidade().frequencia(),
                m.periodicidade().inicio(),
                m.periodicidade().fim());
        System.out.println("  níveis territoriais: " + m.nivelTerritorial());
        System.out.println("  variáveis:");
        m.variaveis()
                .forEach(v -> System.out.printf("    %d  %s (%s)%n", v.id(), v.nome(), v.unidade()));
        m.classificacoes().forEach(c -> System.out.printf(
                "  classificação %d \"%s\": %d categorias (sumarizável: %s)%n",
                c.id(), c.nome(), c.categorias().size(), c.sumarizacao().status()));

        System.out.println();
        System.out.println("== Períodos (os 3 primeiros e o total) ==");
        List<PeriodoAgregado> periodos = ibge.agregados().listarPeriodos(IPCA);
        System.out.println("Total de períodos: " + periodos.size());
        periodos.stream()
                .limit(3)
                .forEach(p -> System.out.printf("    %s  %s%n", p.id(), p.literals()));

        System.out.println();
        System.out.println("== Localidades por nível territorial ==");
        List<LocalidadeAgregado> brasil = ibge.agregados().listarLocalidades(IPCA, "N1");
        brasil.forEach(l -> System.out.printf("  N1 = %s (%s)%n", l.nome(), l.id()));
        List<LocalidadeAgregado> municipios = ibge.agregados().listarLocalidades(IPCA, "N6");
        System.out.println("  N6 (municípios atendidos pelo IPCA): " + municipios.size());
        municipios.stream()
                .findFirst()
                .ifPresent(l -> System.out.printf("    ex.: %s (%s)%n", l.nome(), l.id()));

        System.out.println();
        System.out.println("== Validação local evita o 500 do IBGE para agregado inválido ==");
        try {
            ibge.agregados().buscarMetadados(0);
        } catch (IllegalArgumentException e) {
            System.out.println("buscarMetadados(0) -> " + e.getMessage());
        }
    }
}
