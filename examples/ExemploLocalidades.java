import java.util.List;
import solutions.held.ibge.IbgeClient;
import solutions.held.ibge.localidades.Escopo;
import solutions.held.ibge.localidades.OrdenacaoLocalidade;
import solutions.held.ibge.localidades.RecursoNivelavel;
import solutions.held.ibge.model.localidades.Estado;
import solutions.held.ibge.model.localidades.GrandeRegiao;
import solutions.held.ibge.model.localidades.LocalidadeNivelada;
import solutions.held.ibge.model.localidades.Mesorregiao;
import solutions.held.ibge.model.localidades.Microrregiao;
import solutions.held.ibge.model.localidades.Municipio;
import solutions.held.ibge.model.localidades.RegiaoImediata;
import solutions.held.ibge.model.localidades.RegiaoIntermediaria;
import solutions.held.ibge.model.localidades.RegiaoMetropolitana;
import solutions.held.ibge.model.localidades.Uf;

/**
 * Exemplo de uso da sub-API de Localidades (divisão territorial do Brasil): regiões, estados,
 * mesorregiões, microrregiões, municípios, distritos e subdistritos, as regiões intermediárias e
 * imediatas (divisão de 2017), e ainda as regiões metropolitanas, aglomerações urbanas e países —
 * incluindo o recorte territorial por {@link Escopo}, a projeção nivelada ({@code view=nivelado}) com
 * ordenação server-side, e os identificadores tipados {@link Uf} e {@link GrandeRegiao}.
 *
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public final class ExemploLocalidades {

    private ExemploLocalidades() {}

    /**
     * Executa o exemplo.
     *
     * @param args não utilizados
     * @since 29/11/2026
     */
    public static void main(String[] args) {
        IbgeClient ibge = IbgeClient.criar();

        System.out.println("== As 5 grandes regiões ==");
        ibge.localidades()
                .listarRegioes()
                .forEach(regiao -> System.out.printf("%d  %-2s  %s%n", regiao.id(), regiao.sigla(), regiao.nome()));

        System.out.println();
        System.out.println("== Buscar uma região (por id e por identificador tipado) ==");
        ibge.localidades().buscarRegiao(3).ifPresent(regiao -> System.out.println("id 3        = " + regiao.nome()));
        ibge.localidades()
                .buscarRegiao(GrandeRegiao.SUL)
                .ifPresent(regiao -> System.out.println("GrandeRegiao.SUL = " + regiao.nome()));

        System.out.println();
        System.out.println("== As 27 UFs, agrupadas por região ==");
        List<Estado> estados = ibge.localidades().listarEstados();
        System.out.println("Total de estados: " + estados.size());
        for (GrandeRegiao regiao : GrandeRegiao.values()) {
            String siglas = estados.stream()
                    .filter(estado -> estado.regiao().sigla().equals(regiao.sigla()))
                    .map(Estado::sigla)
                    .reduce((a, b) -> a + ", " + b)
                    .orElse("—");
            System.out.printf("%-13s: %s%n", regiao.nome(), siglas);
        }

        System.out.println();
        System.out.println("== Buscar um estado (por Uf tipado e por sigla) ==");
        ibge.localidades()
                .buscarEstado(Uf.SP)
                .ifPresent(estado -> System.out.printf(
                        "Uf.SP        = %s (código %d, região %s)%n",
                        estado.nome(), estado.id(), estado.regiao().sigla()));
        ibge.localidades()
                .buscarEstadoPorSigla("rj")
                .ifPresent(estado -> System.out.println("sigla \"rj\"    = " + estado.nome()));

        System.out.println();
        System.out.println("== Identificadores tipados (resolvidos localmente, sem bater na API) ==");
        System.out.println("Uf.SP.codigo()     = " + Uf.SP.codigo());
        Uf.fromCodigo(41).ifPresent(uf -> System.out.println("Uf.fromCodigo(41)  = " + uf + " (" + uf.nome() + ")"));
        Uf.fromSigla("ba")
                .ifPresent(uf -> System.out.println("Uf.fromSigla(\"ba\") = " + uf.nome() + ", região " + uf.regiao()
                        .nome()));

        System.out.println();
        System.out.println("== Mesorregiões e microrregiões (com o aninhamento) ==");
        List<Mesorregiao> mesorregioes = ibge.localidades().listarMesorregioes();
        Mesorregiao mesorregiao = mesorregioes.get(0);
        System.out.printf(
                "Total de mesorregiões: %d. Ex.: %s (%s / %s)%n",
                mesorregioes.size(),
                mesorregiao.nome(),
                mesorregiao.uf().sigla(),
                mesorregiao.uf().regiao().sigla());
        List<Microrregiao> microrregioes = ibge.localidades().listarMicrorregioes();
        Microrregiao microrregiao = microrregioes.get(0);
        System.out.printf(
                "Total de microrregiões: %d. Ex.: %s (meso %s / %s / %s)%n",
                microrregioes.size(),
                microrregiao.nome(),
                microrregiao.mesorregiao().nome(),
                microrregiao.mesorregiao().uf().sigla(),
                microrregiao.mesorregiao().uf().regiao().sigla());

        System.out.println();
        System.out.println("== Municípios: as duas cadeias regionais e o recorte por UF ==");
        ibge.localidades().buscarMunicipio(3550308L).ifPresent(municipio -> {
            System.out.println("Município 3550308 = " + municipio.nome());
            System.out.printf(
                    "  clássica  : micro %s / meso %s / UF %s%n",
                    municipio.microrregiao().nome(),
                    municipio.microrregiao().mesorregiao().nome(),
                    municipio.microrregiao().mesorregiao().uf().sigla());
            System.out.printf(
                    "  2017      : imediata %s / intermediária %s%n",
                    municipio.regiaoImediata().nome(),
                    municipio.regiaoImediata().regiaoIntermediaria().nome());
        });
        List<Municipio> deRoraima = ibge.localidades().listarMunicipios(Escopo.uf(Uf.RR));
        System.out.println("Municípios de Roraima (recorte por UF): " + deRoraima.size());

        System.out.println();
        System.out.println("== Divisão regional de 2017: intermediárias e imediatas ==");
        List<RegiaoIntermediaria> intermediariasRJ =
                ibge.localidades().listarRegioesIntermediarias(Escopo.uf(Uf.RJ));
        System.out.println("Regiões intermediárias do RJ: " + intermediariasRJ.size());
        ibge.localidades()
                .buscarRegiaoIntermediaria(3301)
                .ifPresent(ri -> System.out.printf("  intermediária 3301 = %s (UF %s)%n", ri.nome(), ri.uf().sigla()));
        List<RegiaoImediata> imediatas = ibge.localidades().listarRegioesImediatas(Escopo.regiaoIntermediaria(3301));
        System.out.println("Regiões imediatas da intermediária 3301: " + imediatas.size());
        imediatas.stream()
                .findFirst()
                .ifPresent(im -> System.out.printf("  ex.: imediata %d = %s%n", im.id(), im.nome()));

        System.out.println();
        System.out.println("== Regiões metropolitanas, aglomerações urbanas e países ==");
        List<RegiaoMetropolitana> rmsSP = ibge.localidades().listarRegioesMetropolitanas(Escopo.uf(Uf.SP));
        System.out.println("Unidades regionais metropolitanas de SP: " + rmsSP.size());
        ibge.localidades()
                .buscarRegiaoMetropolitana("00101")
                .ifPresent(rm -> System.out.printf(
                        "  RM \"00101\" = %s (%s, %d municípios)%n",
                        rm.nome(), rm.uf().sigla(), rm.municipios().size()));
        System.out.println(
                "Aglomerações urbanas no Brasil: " + ibge.localidades().listarAglomeracoesUrbanas().size());
        ibge.localidades()
                .buscarPais(76)
                .ifPresent(pais -> System.out.printf(
                        "  país M49 76 = %s (ISO %s / %s), em %s%n",
                        pais.nome(),
                        pais.id().isoAlpha2(),
                        pais.id().isoAlpha3(),
                        pais.subRegiao().regiao().nome()));

        System.out.println();
        System.out.println("== Projeção nivelada (view=nivelado) + ordenação server-side ==");
        List<LocalidadeNivelada> municipiosNivelados =
                ibge.localidades().listarNivelado(RecursoNivelavel.MUNICIPIOS, OrdenacaoLocalidade.POR_NOME);
        System.out.println("Municípios nivelados (ordenados por nome): " + municipiosNivelados.size());
        municipiosNivelados.stream().findFirst().ifPresent(m -> System.out.printf(
                "  1º por nome = %s (id %d) — micro %s / UF %s / região %s%n",
                m.texto("municipio-nome").orElse("—"),
                m.longo("municipio-id").orElse(0),
                m.texto("microrregiao-nome").orElse("—"),
                m.texto("UF-sigla").orElse("—"),
                m.texto("regiao-nome").orElse("—")));

        System.out.println();
        System.out.println("== Não encontrado vira Optional vazio (não lança erro) ==");
        System.out.println("buscarEstado(99) presente?          " + ibge.localidades().buscarEstado(99).isPresent());
        System.out.println("buscarEstadoPorSigla(\"ZZ\") presente? "
                + ibge.localidades().buscarEstadoPorSigla("ZZ").isPresent());
    }
}
