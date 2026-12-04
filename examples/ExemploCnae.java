import java.util.List;
import solutions.held.ibge.IbgeClient;
import solutions.held.ibge.model.cnae.Classe;
import solutions.held.ibge.model.cnae.Divisao;
import solutions.held.ibge.model.cnae.Secao;
import solutions.held.ibge.model.cnae.Subclasse;

/**
 * Exemplo de uso da sub-API de CNAE (Classificação Nacional de Atividades Econômicas): listar os níveis,
 * descer a hierarquia por navegação pai&rarr;filho, buscar por identificador com a cadeia de ancestrais, e
 * ler as atividades de uma subclasse. Usa a cadeia do cultivo de arroz (subclasse {@code 0111301}).
 *
 * @author Guilherme A. Held
 * @since 04/12/2026
 */
public final class ExemploCnae {

    private ExemploCnae() {}

    /**
     * Executa o exemplo.
     *
     * @param args não utilizados
     * @since 04/12/2026
     */
    public static void main(String[] args) {
        IbgeClient ibge = IbgeClient.criar();

        System.out.println("== Seções (nível de topo) ==");
        List<Secao> secoes = ibge.cnae().listarSecoes();
        System.out.println("Total de seções: " + secoes.size());
        secoes.stream().limit(3).forEach(s -> System.out.printf("  %s  %s%n", s.id(), s.descricao()));

        System.out.println();
        System.out.println("== Descendo a hierarquia a partir da seção A ==");
        List<Divisao> divisoesA = ibge.cnae().listarDivisoesDaSecao("A");
        System.out.printf("  Divisões da seção A: %d%n", divisoesA.size());
        divisoesA.stream()
                .findFirst()
                .ifPresent(d -> System.out.printf(
                        "    1ª divisão %s (%d grupos)%n",
                        d.id(), ibge.cnae().listarGruposDaDivisao(d.id()).size()));
        // Navegação com salto de nível: todas as subclasses sob a seção A de uma vez.
        System.out.printf("  Subclasses da seção A (salto de nível): %d%n", ibge.cnae()
                .listarSubclassesDaSecao("A")
                .size());

        System.out.println();
        System.out.println("== Busca por identificador, com a cadeia de ancestrais ==");
        Classe classe = ibge.cnae().buscarClasse("01113").orElseThrow();
        System.out.printf(
                "  Classe %s = %s%n  (grupo %s > divisão %s > seção %s)%n",
                classe.id(),
                classe.descricao(),
                classe.grupo().id(),
                classe.grupo().divisao().id(),
                classe.grupo().divisao().secao().id());

        System.out.println();
        System.out.println("== Subclasse (nível folha) com suas atividades ==");
        Subclasse arroz = ibge.cnae().buscarSubclasse("0111301").orElseThrow();
        System.out.printf("  %s = %s%n", arroz.id(), arroz.descricao());
        System.out.println("  Atividades compreendidas:");
        arroz.atividades().stream().limit(4).forEach(a -> System.out.println("    - " + a));
        System.out.printf(
                "  Subclasses irmãs (da classe %s): %d%n",
                arroz.classe().id(), ibge.cnae().listarSubclassesDaClasse(arroz.classe().id()).size());

        System.out.println();
        System.out.println("== Identificador inexistente vira Optional vazio ==");
        System.out.println("  buscarClasse(\"00000\") presente? " + ibge.cnae().buscarClasse("00000").isPresent());
    }
}
