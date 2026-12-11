# IBGE-JAVA-SDK

[![Java](https://img.shields.io/badge/Java-17%2B-blue)](https://adoptium.net/)
[![License](https://img.shields.io/badge/license-Apache--2.0-blue)](LICENSE)
[![Maven Central](https://img.shields.io/maven-central/v/solutions.held/ibge-java-sdk)](https://central.sonatype.com/artifact/solutions.held/ibge-java-sdk)
[![CI](https://github.com/Guiheld/IBGE-JAVA-SDK/actions/workflows/ci.yml/badge.svg?event=pull_request)](https://github.com/Guiheld/IBGE-JAVA-SDK/actions/workflows/ci.yml)

SDK Java 17 para as **APIs de dados públicas do IBGE** (`servicodados.ibge.gov.br`) — sem
autenticação, com modelos imutáveis, enums tipados e transporte resiliente (retry, backoff e
limitação de vazão). Dependência única em tempo de execução: Jackson.

> **Status:** `0.2.0` lançado (GitHub Packages; Maven Central só a partir do `1.0.0`). O 1º ciclo cobriu
> a fundação + **Localidades**, **Agregados/SIDRA** e **Nomes**, com o **starter Spring Boot**; o 2º ciclo
> entregou **CNAE**, **Pesquisas** e **Metadados** (além de ampliar Localidades e Agregados). O `1.0.0`
> fecha quando todas as sub-APIs do IBGE estiverem cobertas.

## Módulos

| Módulo | Coordenadas | Para quê |
|---|---|---|
| Core | `solutions.held:ibge-java-sdk` | A SDK. Use este. |
| Spring Boot Starter | `solutions.held:ibge-java-sdk-spring-boot-starter` | Auto-configuração Spring Boot 3.x (traz o core transitivamente). |

> O `ibge-dados-parent` é apenas o POM agregador de build — **não** é uma dependência; não o
> declare.

## Requisitos

- Java 17 ou superior.

## Uso

```java
import solutions.held.ibge.IbgeClient;
import solutions.held.ibge.localidades.Escopo;
import solutions.held.ibge.model.localidades.Uf;

IbgeClient ibge = IbgeClient.criar();

// Regiões e estados
ibge.localidades().listarRegioes();              // as 5 grandes regiões
ibge.localidades().buscarEstado(Uf.SP);          // Optional<Estado> (São Paulo)
ibge.localidades().buscarEstadoPorSigla("sp");   // idem, pela sigla
ibge.localidades().listarEstados(Escopo.regiao(GrandeRegiao.SUDESTE)); // as UFs do Sudeste

// Mesorregiões e microrregiões (com a UF e a região aninhadas)
ibge.localidades().listarMesorregioes();
ibge.localidades().buscarMicrorregiao(33018);    // Optional<Microrregiao>
ibge.localidades().listarMesorregioes(Escopo.uf(Uf.RJ));          // mesorregiões do RJ (por recorte)
ibge.localidades().listarMicrorregioes(Escopo.mesorregiao(3303)); // microrregiões de uma mesorregião

// Municípios, distritos e subdistritos — por id ou por recorte territorial (Escopo)
ibge.localidades().buscarMunicipio(3550308L);         // Optional<Municipio> (São Paulo)
ibge.localidades().listarMunicipios(Escopo.uf(Uf.RR)); // municípios de Roraima
ibge.localidades().listarDistritos(Escopo.municipio(3550308L));
ibge.localidades().listarMunicipios(Escopo.regiaoImediata(310055)); // municípios de uma região imediata

// Divisão regional de 2017 — regiões intermediárias e imediatas
ibge.localidades().buscarRegiaoIntermediaria(3301);                        // Optional<RegiaoIntermediaria>
ibge.localidades().listarRegioesIntermediarias(Escopo.uf(Uf.RJ));          // intermediárias do RJ
ibge.localidades().listarRegioesImediatas(Escopo.regiaoIntermediaria(3301)); // imediatas de uma intermediária

// Regiões metropolitanas, aglomerações urbanas e países
ibge.localidades().buscarRegiaoMetropolitana("00101");            // Optional<RegiaoMetropolitana> (id String, com zeros à esquerda)
ibge.localidades().listarRegioesMetropolitanas(Escopo.uf(Uf.SP)); // RMs de São Paulo
ibge.localidades().listarAglomeracoesUrbanas();
ibge.localidades().listarRegioesIntegradasDesenvolvimento();      // RIDEs (DF e Entorno, Grande Teresina, …)
ibge.localidades().buscarPais(76);                                // Optional<PaisLocalidade> (Brasil, pelo código M49)

// Projeção nivelada (view=nivelado): mapa plano por item, com ordenação server-side opcional
ibge.localidades().listarNivelado(RecursoNivelavel.MUNICIPIOS, OrdenacaoLocalidade.POR_NOME)
        .get(0).texto("UF-sigla");                                // List<LocalidadeNivelada>; chaves hifenizadas
ibge.localidades().listarNivelado(RecursoNivelavel.ESTADOS, Escopo.regiao(GrandeRegiao.SUL)); // nivelado por recorte
```

Agregados (SIDRA) — a estrutura dos agregados estatísticos:

```java
ibge.agregados().listarAgregados();                   // catálogo de agregados, agrupados por pesquisa
ibge.agregados().listarAgregados(FiltroAgregados.criar().periodicidade("P5").nivel("N6")); // catálogo filtrado
ibge.agregados().buscarMetadados(1419);               // Optional<MetadadosAgregado>: variáveis, classificações, níveis
ibge.agregados().listarPeriodos(1419);                // períodos de referência (ex.: "201201")
ibge.agregados().listarLocalidades(1419, "N3");       // localidades por nível (N1 Brasil, N3 UF, N6 município)
ibge.agregados().listarLocalidades(1705, "N7", "N6"); // vários níveis de uma vez (RMs + municípios)

// os dados em si (a série de valores):
ibge.agregados().listarObservacoes(                   // List<Observacao> (achatada; Valor já interpretado)
        ConsultaDados.doAgregado(1419).variavel(63).ultimosPeriodos(6).nivel("N1")); // últimos 6; ou .periodos("201201")
ibge.agregados().listarObservacoes(                   // allxp: só as variáveis padrão (sem as percentuais)
        ConsultaDados.doAgregado(1712).variaveisPadrao().nivel("N1"));
ibge.agregados().listarObservacoes(                   // contexto: os municípios (N6) de SP e RJ (N3 35,33)
        ConsultaDados.doAgregado(6579).localidadesNoContexto("N6", "N3", 35, 33));
ibge.agregados().obterDadosFlat(                      // escape hatch tabular (visão flat)
        ConsultaDados.doAgregado(1419).variavel(63).periodos("201201").nivel("N1"));
```

Nomes (Censo) — frequência e ranking de prenomes:

```java
ibge.nomes().buscarFrequencia("maria");                 // Optional<FrequenciaNome>: série por década
ibge.nomes().listarFrequencias(List.of("maria", "jose")); // vários de uma vez (case por nome: a ordem não segue a consulta)
ibge.nomes().listarFrequenciasPorUf("maria");           // por UF, com proporção por 100 mil hab.
ibge.nomes().listarRanking();                           // os 20 nomes mais frequentes
ibge.nomes().listarRanking(Decada.DE_1990, ConsultaNomes.criar().naUf(Uf.RJ).comSexo(Sexo.FEMININO)); // ranking recortado
```

CNAE (Classificação Nacional de Atividades Econômicas) — hierarquia de cinco níveis:

```java
ibge.cnae().listarSecoes();                    // as seções (nível de topo)
ibge.cnae().buscarClasse("01113");             // Optional<Classe> (cultivo de cereais), com a cadeia até a seção
ibge.cnae().listarSubclassesDaClasse("01113"); // navegação pai→filho
ibge.cnae().buscarSubclasse("0111301");        // subclasse (cultivo de arroz), com suas atividades
```

Pesquisas — catálogo, períodos, indicadores e resultados:

```java
ibge.pesquisas().listarPesquisas();                      // o catálogo de pesquisas
ibge.pesquisas().listarPeriodos(1);                      // períodos da MUNIC (pesquisa 1)
ibge.pesquisas().listarIndicadores(1, "2017");           // árvore de indicadores do período
ibge.pesquisas().consultarResultados(1, "2017", 74455, "N6", 3550308); // valores por localidade
ibge.pesquisas().consultarRanking(1, "2017", 74457);    // ranking das localidades por indicador
```

O ranking só vale para indicadores numéricos ou monetários (classes `N`/`$`); para um indicador categórico
ou agrupador o IBGE responde `HTTP 500`. Localidades de mesmo valor compartilham o `ranking`, embora ocupem
posições distintas.

Metadados — a base de metadados das pesquisas (operações estatísticas):

```java
ibge.metadados().listarPesquisas();                   // catálogo de pesquisas com metadados (código + classificações)
ibge.metadados().listarPeriodos("AC");                // períodos pesquisados da PAIC (pesquisa "AC")
ibge.metadados().buscarMetadados("AC", 2003);         // Optional<Metadado>: metodologia, datas, temas, ocorrências
ibge.metadados().buscarMetadados("AC", 2003, 0, 0);   // período preciso (ano/mês/ordem); mês só nas conjunturais
```

A pesquisa é identificada por um código alfabético (ex.: `"AC"`), não numérico — liste-os com
`listarPesquisas()`. As datas vêm como `LocalDate` (formato `dd/MM/yyyy`; vazio vira `null`).

As buscas por identificador devolvem `Optional`; as listagens, `List` imutável e nunca nula. Em
Localidades e em CNAE, o IBGE responde `HTTP 200` com `[]` (não `404`) para identificadores inexistentes —
a SDK traduz isso para um `Optional` vazio. Já em Agregados e em Pesquisas, um código inexistente provoca
um `HTTP 500` determinístico (propagado como `IbgeServerException`); por isso a SDK valida localmente que o
código é positivo. Para personalizar tempos limite, vazão ou o `HttpClient`, use
`IbgeClient.comConfig(IbgeClientConfig.builder()...build())`.

### Com Spring Boot

Com o starter, o `IbgeClient` é injetável e configurável por `ibge.*` — nada de montar o cliente à mão:

```xml
<dependency>
    <groupId>solutions.held</groupId>
    <artifactId>ibge-java-sdk-spring-boot-starter</artifactId>
    <version>0.2.0</version>
</dependency>
```

```java
@Service
class MeuServico {
    private final IbgeClient ibge;
    MeuServico(IbgeClient ibge) { this.ibge = ibge; }
}
```

```yaml
ibge:
  timeout-resposta: 45s
  max-tentativas: 5
```

Detalhes (todas as chaves, customizador, cache, testes) no
[README do starter](ibge-java-sdk-spring-boot-starter/README.md).

## Documentação

Guias por domínio, paginação e tratamento de erros ficam na
[wiki](https://github.com/Guiheld/IBGE-JAVA-SDK/wiki). O Javadoc completo (em pt-BR) acompanha o
artefato publicado.

## Licença

[Apache-2.0](LICENSE). Projeto independente, sem afiliação com o IBGE.
