package solutions.held.ibge.cnae;

import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import solutions.held.ibge.IbgeClient;
import solutions.held.ibge.model.cnae.Classe;
import solutions.held.ibge.model.cnae.Divisao;
import solutions.held.ibge.model.cnae.Grupo;
import solutions.held.ibge.model.cnae.Subclasse;
import solutions.held.ibge.suporte.CobreRota;
import solutions.held.ibge.suporte.RequerIbge;
import solutions.held.ibge.suporte.RotaIbge;

/**
 * Testes contra os endpoints <strong>reais</strong> da sub-API de CNAE. Usa a cadeia estável do cultivo de
 * arroz (subclasse {@code 0111301} &rarr; classe {@code 01113} &rarr; grupo {@code 011} &rarr; divisão
 * {@code 01} &rarr; seção {@code A}) para asserções de identificador e {@code contains}, com limiares de
 * tamanho nas listagens (robustos a revisões da classificação).
 *
 * @author Guilherme A. Held
 * @since 04/12/2026
 */
class CnaeApiAoVivoTest {

    private CnaeApi api;

    @BeforeEach
    void preparar() {
        this.api = IbgeClient.criar().cnae();
    }

    @Test
    @RequerIbge
    @CobreRota({RotaIbge.CNAE_SECOES_LISTAR, RotaIbge.CNAE_SECOES_BUSCAR})
    @DisplayName("Seções ao vivo: dezenas delas; a seção A é a de agricultura, com observações")
    void secoes() {
        Assertions.assertTrue(this.api.listarSecoes().size() > 15, "a CNAE tem ~21 seções");

        var secaoA = this.api.buscarSecao("A").orElseThrow();
        Assertions.assertEquals("A", secaoA.id());
        Assertions.assertTrue(secaoA.descricao().contains("AGRICULTURA"));
        Assertions.assertFalse(secaoA.observacoes().isEmpty(), "o item de topo traz observações");
    }

    @Test
    @RequerIbge
    @CobreRota({RotaIbge.CNAE_DIVISOES_LISTAR, RotaIbge.CNAE_DIVISOES_BUSCAR, RotaIbge.CNAE_DIVISOES_POR_SECAO})
    @DisplayName("Divisões ao vivo: busca a 01 (seção A) e lista as divisões da seção A")
    void divisoes() {
        Assertions.assertTrue(this.api.listarDivisoes().size() > 50);

        Divisao d01 = this.api.buscarDivisao("01").orElseThrow();
        Assertions.assertEquals("A", d01.secao().id());

        List<Divisao> daSecaoA = this.api.listarDivisoesDaSecao("A");
        Assertions.assertFalse(daSecaoA.isEmpty());
        Assertions.assertTrue(
                daSecaoA.stream().allMatch(d -> "A".equals(d.secao().id())));
    }

    @Test
    @RequerIbge
    @CobreRota({RotaIbge.CNAE_GRUPOS_LISTAR, RotaIbge.CNAE_GRUPOS_BUSCAR, RotaIbge.CNAE_GRUPOS_POR_DIVISAO})
    @DisplayName("Grupos ao vivo: busca o 011 (divisão 01) e lista os grupos da divisão 01")
    void grupos() {
        Assertions.assertTrue(this.api.listarGrupos().size() > 100);

        Grupo g011 = this.api.buscarGrupo("011").orElseThrow();
        Assertions.assertEquals("01", g011.divisao().id());
        Assertions.assertEquals("A", g011.divisao().secao().id());

        List<Grupo> daDivisao01 = this.api.listarGruposDaDivisao("01");
        Assertions.assertFalse(daDivisao01.isEmpty());
        Assertions.assertTrue(
                daDivisao01.stream().allMatch(g -> "01".equals(g.divisao().id())));
    }

    @Test
    @RequerIbge
    @CobreRota({RotaIbge.CNAE_CLASSES_LISTAR, RotaIbge.CNAE_CLASSES_BUSCAR, RotaIbge.CNAE_CLASSES_POR_GRUPO})
    @DisplayName("Classes ao vivo: a 01113 é cultivo de cereais (grupo 011)")
    void classes() {
        Assertions.assertTrue(this.api.listarClasses().size() > 100);

        Classe c = this.api.buscarClasse("01113").orElseThrow();
        Assertions.assertTrue(c.descricao().contains("CEREAIS"));
        Assertions.assertEquals("011", c.grupo().id());

        List<Classe> doGrupo011 = this.api.listarClassesDoGrupo("011");
        Assertions.assertFalse(doGrupo011.isEmpty());
        Assertions.assertTrue(
                doGrupo011.stream().allMatch(c2 -> "011".equals(c2.grupo().id())));
    }

    @Test
    @RequerIbge
    @CobreRota({RotaIbge.CNAE_SUBCLASSES_LISTAR, RotaIbge.CNAE_SUBCLASSES_BUSCAR, RotaIbge.CNAE_SUBCLASSES_POR_CLASSE})
    @DisplayName("Subclasses ao vivo: a 0111301 é cultivo de arroz, com cadeia até a seção A e atividades")
    void subclasses() {
        Assertions.assertTrue(this.api.listarSubclasses().size() > 500, "a CNAE tem mais de mil subclasses");

        Subclasse s = this.api.buscarSubclasse("0111301").orElseThrow();
        Assertions.assertTrue(s.descricao().contains("ARROZ"));
        Assertions.assertEquals("01113", s.classe().id());
        Assertions.assertEquals("A", s.classe().grupo().divisao().secao().id(), "cadeia completa até a seção");
        Assertions.assertFalse(s.atividades().isEmpty(), "a subclasse traz atividades");

        List<Subclasse> daClasse = this.api.listarSubclassesDaClasse("01113");
        Assertions.assertFalse(daClasse.isEmpty());
        Assertions.assertTrue(
                daClasse.stream().allMatch(sub -> "01113".equals(sub.classe().id())));
    }

    @Test
    @RequerIbge
    @CobreRota({
        RotaIbge.CNAE_GRUPOS_POR_SECAO,
        RotaIbge.CNAE_CLASSES_POR_SECAO,
        RotaIbge.CNAE_SUBCLASSES_POR_SECAO,
        RotaIbge.CNAE_CLASSES_POR_DIVISAO,
        RotaIbge.CNAE_SUBCLASSES_POR_DIVISAO,
        RotaIbge.CNAE_SUBCLASSES_POR_GRUPO
    })
    @DisplayName("Navegação com salto de nível ao vivo: descendentes de seção A, divisão 01 e grupo 011, filtrados")
    void navegacaoCruzada() {
        List<Grupo> gruposA = this.api.listarGruposDaSecao("A");
        Assertions.assertFalse(gruposA.isEmpty());
        Assertions.assertTrue(
                gruposA.stream().allMatch(g -> "A".equals(g.divisao().secao().id())));

        List<Classe> classesA = this.api.listarClassesDaSecao("A");
        Assertions.assertFalse(classesA.isEmpty());
        Assertions.assertTrue(classesA.stream()
                .allMatch(c -> "A".equals(c.grupo().divisao().secao().id())));

        List<Subclasse> subclassesA = this.api.listarSubclassesDaSecao("A");
        Assertions.assertFalse(subclassesA.isEmpty());
        Assertions.assertTrue(subclassesA.stream()
                .allMatch(s -> "A".equals(s.classe().grupo().divisao().secao().id())));

        List<Classe> classes01 = this.api.listarClassesDaDivisao("01");
        Assertions.assertFalse(classes01.isEmpty());
        Assertions.assertTrue(
                classes01.stream().allMatch(c -> "01".equals(c.grupo().divisao().id())));

        List<Subclasse> subclasses01 = this.api.listarSubclassesDaDivisao("01");
        Assertions.assertFalse(subclasses01.isEmpty());
        Assertions.assertTrue(subclasses01.stream()
                .allMatch(s -> "01".equals(s.classe().grupo().divisao().id())));

        List<Subclasse> subclasses011 = this.api.listarSubclassesDoGrupo("011");
        Assertions.assertFalse(subclasses011.isEmpty());
        Assertions.assertTrue(subclasses011.stream()
                .allMatch(s -> "011".equals(s.classe().grupo().id())));
    }
}
