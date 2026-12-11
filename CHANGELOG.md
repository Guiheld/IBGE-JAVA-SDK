# Changelog

Todas as mudanças relevantes deste projeto serão documentadas neste arquivo.

O formato segue o [Keep a Changelog](https://keepachangelog.com/pt-BR/1.1.0/) e o projeto adota o
[Versionamento Semântico](https://semver.org/lang/pt-BR/).

## [0.2.0] — Não lançado

### Adicionado
- Sub-API de **Metadados** (`ibge.metadados()`, `/api/v2/metadados`) — a base de metadados das pesquisas
  (operações estatísticas): o catálogo de pesquisas com metadados (`listarPesquisas`), os períodos
  pesquisados (`listarPeriodos`) e os metadados completos de uma pesquisa num período (`buscarMetadados`,
  com sobrecarga para ano/mês/ordem). Modelos novos em `model.metadados`: `PesquisaMetadado`,
  `PeriodoMetadado`, `Metadado` (identidade, situação, periodicidade, URLs SIDRA/CONCLA, classificações
  temáticas e ocorrências), `OcorrenciaPesquisa` (o detalhamento metodológico completo da operação, bilíngue),
  `ClassificacaoTematica`, `ItemMetadado` e `InstrumentoColeta`. As datas vêm como `LocalDate` (formato
  brasileiro `dd/MM/yyyy`, vazio → `null`). A pesquisa é identificada por código alfabético (validado como
  alfanumérico, barrando injeção).
- Sub-API de **CNAE** (`ibge.cnae()`, `/api/v2/cnae`) — a Classificação Nacional de Atividades Econômicas,
  em toda a hierarquia de cinco níveis (seção → divisão → grupo → classe → subclasse). Por nível: listar o
  nível inteiro (`listarSecoes`, `listarDivisoes`, …), buscar por identificador (`buscarClasse`, …) e
  navegar de um ancestral para os seus descendentes — adjacentes (`listarDivisoesDaSecao`,
  `listarSubclassesDaClasse`, …) ou com salto de nível (`listarSubclassesDaSecao`,
  `listarSubclassesDoGrupo`, …). Modelos novos
  em `model.cnae`: `Secao`, `Divisao`, `Grupo`, `Classe`, `Subclasse` (cada um embute a cadeia de
  ancestrais; a subclasse é o único nível com `atividades`). Um identificador inexistente devolve
  `Optional` vazio (`200 []`, não `404`); os ids são validados como alfanuméricos antes de irem ao caminho,
  barrando injeção.
- Sub-API de **Pesquisas** (`ibge.pesquisas()`, `/api/v1/pesquisas`) — o catálogo de pesquisas do IBGE
  (`listarPesquisas`), uma pesquisa (`buscarPesquisa`), seus períodos de referência (`listarPeriodos`), a
  árvore recursiva de indicadores de um período (`listarIndicadores`), os valores de um indicador por
  localidade (`consultarResultados`) e o ranking das localidades por um indicador (`consultarRanking`).
  Modelos novos em `model.pesquisas`: `Pesquisa`, `PeriodoPesquisa`,
  `Indicador` (árvore; com `UnidadeIndicador` de medida e, agrupadas por período, as notas
  (`NotaIndicador`) e fontes (`FonteIndicador`)), `ResultadoLocalidade`, `RankingPesquisa` e
  `ColocacaoRanking` (posição geral e ranking, que empata localidades de mesmo valor). Trata
  os quirks: indicadores e resultados variam por período (pedi-los sem período dá `HTTP 400`, então o
  período é sempre exigido) e uma pesquisa inexistente provoca `HTTP 500` (propagado como
  `IbgeServerException`), daí a validação local do código; período e nível vão validados como
  alfanuméricos ao caminho. O ranking só vale para indicadores numéricos ou monetários (classes `N`/`$`);
  para os demais o IBGE responde `HTTP 500`. `UnidadeIndicador` ganhou `proporcao` e `sufixo`, usados nas
  unidades proporcionais (classe `P`).
- Localidades: recurso **Regiões Integradas de Desenvolvimento (RIDE)** (`/regioes-integradas-de-desenvolvimento`)
  — `listarRegioesIntegradasDesenvolvimento()` e `buscarRegiaoIntegradaDesenvolvimento(String)`. Modelo novo
  `RegiaoIntegradaDesenvolvimento` (identificador textual com zeros à esquerda + municípios, cada um com a sua
  UF, como nas aglomerações urbanas). É o recurso dedicado às RIDEs; as mesmas unidades também constam, de
  forma agregada, em `/regioes-metropolitanas`.
- Localidades: **mesorregiões e microrregiões por recorte territorial** — `listarMesorregioes(Escopo)` e
  `listarMicrorregioes(Escopo)`, completando as rotas aninhadas que a API oferece (mesorregiões por região e
  por UF; microrregiões por região, por UF e por mesorregião). O `Escopo.mesorregiao(int)` passa a valer
  também como pai de microrregiões.
- Localidades: **UFs por região** — `listarEstados(Escopo)` (`/regioes/{região}/estados`), completando a
  última rota aninhada de estados que a API oferece.
- Localidades: **recorte por região imediata** — nova fábrica `Escopo.regiaoImediata(int)`, que destrava
  `listarMunicipios`, `listarDistritos` e `listarSubdistritos` sobre `/regioes-imediatas/{id}/...` (as
  três rotas aninhadas de região imediata que faltavam).
- Agregados: **filtros do catálogo** — `listarAgregados(FiltroAgregados)` restringe o catálogo por
  `periodo`, `assunto`, `classificacao`, `periodicidade` e/ou `nivel` (parâmetros de query de `/agregados`);
  `listarAgregados()` sem filtro continua trazendo o catálogo completo. Modelo novo `FiltroAgregados`
  (imutável e encadeável).
- Agregados: **últimos N períodos** — `ConsultaDados.ultimosPeriodos(int n)` consulta os `n` resultados mais
  recentes (o `/periodos/-n` do SIDRA). É mutuamente exclusivo com `periodos(...)` e
  `intervaloDePeriodos(...)` — a última chamada vence.
- Agregados: **localidades em vários níveis** — `listarLocalidades(int, String, String...)` consulta
  `/localidades/{nivel}` com mais de um nível de uma vez (por exemplo, `listarLocalidades(1705, "N7", "N6")`);
  a sobrecarga de nível único (`listarLocalidades(int, String)`) segue inalterada.
- Agregados: **variáveis padrão (`allxp`)** — `ConsultaDados.variaveisPadrao()` consulta apenas as variáveis
  padrão do agregado, sem as variáveis percentuais geradas automaticamente pela API (o `allxp` do SIDRA).
  Sem a chamada, o default segue `all` (que inclui as percentuais).
- Agregados: **localidades por contexto** — `ConsultaDados.localidadesNoContexto(nivelAlvo, nivelContexto,
  int... códigos)` recorta um nível pelo contexto de um nível superior (a sintaxe `N6[N3[33,35]]` do SIDRA —
  por exemplo, os municípios de uma ou mais UFs). Contextos de níveis diferentes compõem-se encadeando a
  chamada: a SDK os junta com `|`, equivalente à forma `N6[N3[35],N2[1]]`.

### Corrigido
- Localidades: `buscarRegiaoMetropolitana`, `buscarAglomeracaoUrbana` e `buscarRegiaoIntegradaDesenvolvimento`
  passam a validar que o `id` é numérico (dígitos, com zeros à esquerda) antes de montar o caminho — um `id`
  não numérico agora devolve `Optional` vazio em vez de ir cru à URL. Barra injeção de caminho e evita um
  erro não tratado de URI malformada, alinhando-se à ADR 0001 §8 (e ao que `buscarEstadoPorSigla` já fazia).
- Agregados: Javadoc de `Categoria.nivel` — a raiz da classificação é `0` (crescendo a cada nível
  descendente), não `-1`; o `-1` ocorre quando a classificação é plana (sem hierarquia).
- Agregados: documentado o limite do IBGE de **100.000 valores por consulta** de dados
  (`listarObservacoes`/`obterDadosFlat`); acima disso o SIDRA responde o `HTTP 500` genérico (propagado como
  `IbgeServerException`), sem mensagem específica.

## [0.1.0] — 2026-12-03

### Adicionado
- Esqueleto do reator Maven multi-módulo: `ibge-dados-parent` agregando o core `ibge-java-sdk` e o
  `ibge-java-sdk-spring-boot-starter`.
- Integração contínua (`mvn verify` na matriz JDK 17/21/25) com Spotless + palantir-java-format e um
  _health-check_ do IBGE que habilita os testes ao vivo quando o serviço está no ar (e os pula, com
  aviso, quando está fora).
- Arcabouço de testes: anotação `@RequerIbge` (testes contra o endpoint real, pulados com segurança
  quando o IBGE cai) e catálogo de cobertura de rotas (`RotaIbge` / `@CobreRota`).
- Perfis de publicação para GitHub Packages e Maven Central — este último desarmado por padrão até
  o `1.0.0`.
- Núcleo da SDK: configuração imutável `IbgeClientConfig` (com `Builder`, `HttpClient` plugável e
  User-Agent derivado da versão do build).
- Transporte HTTP resiliente interno (`internal.HttpTransport`) sobre o `HttpClient` do JDK: novas
  tentativas com backoff exponencial + jitter apenas em GET, respeito ao `Retry-After`, limitação de
  vazão por host (`internal.Throttler`) e validação de `Content-Type` para rejeitar respostas não-JSON
  (páginas de bloqueio). O método genérico aceita um `BodyHandler<T>`, preparando o caminho para
  respostas binárias (malhas, arquivos) em ciclos futuros.
- Hierarquia de exceções tipadas sob `IbgeException` (`IbgeApiException` → `IbgeClientException` /
  `IbgeServerException`, `IbgeRateLimitException`, `IbgeSerializationException`) com o corpo de erro do
  IBGE interpretado em `ErroIbge`.
- Fachada (Facade) `IbgeClient` (`criar()` / `comConfig(...)`), que compartilha um único transporte entre as
  sub-APIs.
- Sub-API de **Localidades** (`ibge.localidades()`): listagem e busca de regiões, estados,
  mesorregiões e microrregiões, com os modelos aninhados (`Regiao`, `Estado`, `Mesorregiao`,
  `Microrregiao`) e os identificadores tipados `Uf` (27) e `GrandeRegiao` (5). As buscas por
  identificador normalizam a peculiaridade do IBGE de devolver `200 []` (em vez de `404`) para
  inexistentes, traduzindo-a para `Optional` vazio.
- Localidades: **municípios, distritos e subdistritos** — listar, buscar por id e listar por recorte
  territorial via o tipo tipado `Escopo` (`Escopo.uf(Uf.SP)`, `Escopo.municipio(id)`, …). Os modelos
  `Municipio`, `Distrito` e `Subdistrito` ecoam o aninhamento completo, incluindo as duas hierarquias
  regionais do município (microrregião clássica e região imediata/intermediária de 2017).
- Localidades: **regiões intermediárias e regiões imediatas** (divisão regional de 2017) — listar,
  buscar por id e listar por recorte territorial. Os modelos `RegiaoIntermediaria` e `RegiaoImediata`,
  antes apenas aninhados no `Municipio`, passam a ser recursos de topo; o `Escopo` ganha a fábrica
  `regiaoIntermediaria(int)` (pai válido para as imediatas, ao lado de região e UF).
- Localidades: **regiões metropolitanas, aglomerações urbanas e países** — fecham a sub-API. As
  unidades regionais metropolitanas (o recurso agrupa também RIDEs, colares e entornos metropolitanos)
  trazem UF, sub-regiões e municípios e são listáveis por recorte de UF; as aglomerações urbanas, por
  listagem e busca; e os países, com o identificador composto M49 + ISO (`IdentificadorPais`) e a
  classificação mundial região/sub-região/região intermediária. Modelos novos: `RegiaoMetropolitana`,
  `SubRegiaoMetropolitana`, `AglomeracaoUrbana`, `MunicipioResumo`, `PaisLocalidade`,
  `IdentificadorPais`, `RegiaoPais`, `SubRegiaoPais`, `RegiaoIntermediariaPais`.
- Localidades: **projeção nivelada e ordenação** — `listarNivelado(RecursoNivelavel, …)` expõe a visão
  `view=nivelado` do IBGE (um mapa plano por item, com toda a hierarquia denormalizada em chaves
  hifenizadas — útil para exportação tabular) como `LocalidadeNivelada`, com acessores tipados e seguros
  (`texto`, `inteiro` com guarda de estouro, `longo`) e recorte territorial opcional; a ordenação
  server-side (`OrdenacaoLocalidade`, `orderBy=id|nome`) é oferecida sobre essa projeção. Modelo novo:
  `LocalidadeNivelada`; enums novos: `RecursoNivelavel`, `OrdenacaoLocalidade`.
- Sub-API de **Agregados/SIDRA** (`ibge.agregados()`, `/api/v3/agregados`) — camada estrutural dos
  agregados estatísticos: catálogo de agregados agrupados por pesquisa (`listarAgregados`), metadados de
  um agregado (`buscarMetadados` — periodicidade, níveis territoriais, variáveis e classificações com
  categorias e exceções de sumarização), períodos de referência (`listarPeriodos`) e localidades por
  nível territorial (`listarLocalidades`). Modelos novos em `model.agregados`: `PesquisaAgregados`,
  `AgregadoResumo`, `MetadadosAgregado`, `Periodicidade`, `Variavel`, `Classificacao`,
  `SumarizacaoClassificacao`, `Categoria`, `PeriodoAgregado`, `LocalidadeAgregado`, `NivelAgregado`.
  Validação local do código do agregado (deve ser positivo), que evita o `HTTP 500` determinístico do
  IBGE para agregados inexistentes.
- Sub-API de **Nomes/Censo** (`ibge.nomes()`, `/api/v2/censos/nomes`) — frequência e ranking de prenomes
  no Brasil: a série histórica de frequência por década de um nome (`buscarFrequencia`) ou de vários de
  uma vez (`listarFrequencias`), a mesma frequência agrupada por UF com a proporção por 100 mil habitantes
  (`listarFrequenciasPorUf`) e o ranking dos 20 nomes mais frequentes (`listarRanking`) — todos com
  recorte opcional de sexo e localidade via `ConsultaNomes` e, no ranking, de década via `Decada`. Modelos
  novos em `model.nomes`: `FrequenciaNome`, `FrequenciaPeriodo`, `FrequenciaNomeLocalidade`, `RankingNome`
  e os identificadores tipados `Sexo`, `Decada` e o intervalo `Periodo`. Trata os quirks da API: o nome é
  normalizado (maiúsculas, sem acento); a ordem da resposta de vários nomes não acompanha a da consulta
  (os resultados trazem o nome para o casamento); a década é restrita às válidas (evita o `HTTP 500`); e o
  sexo nunca é deduzido do eco da resposta (por vezes nulo mesmo com o filtro aplicado). Um nome é validado
  como só letras antes de ir ao caminho, barrando injeção.
- Agregados/SIDRA: **endpoint de dados** (a série de valores) — `listarObservacoes(ConsultaDados)` devolve o
  retorno canônico, achatando a estrutura aninhada do SIDRA (variável → resultados → séries → período→valor)
  numa lista plana de `Observacao`, com o `Valor` já interpretado; `obterDadosFlat(ConsultaDados)` é o
  escape hatch tabular (visão `flat`). A consulta é montada pela DSL `ConsultaDados`
  (`doAgregado`/`variavel`/`periodos`/`intervaloDePeriodos`/`nivel`/`localidades`/`classificacao`). Modelos
  novos em `model.agregados`: `Observacao`, `Valor`, `EstadoValor`, `CategoriaSelecionada`. Trata os
  sentinelas do IBGE com correção: `-` é **zero absoluto** (valor zero, presente — nunca somado como vazio),
  enquanto `..`/`...`/`X` são ausências (não aplicável / indisponível / sigiloso). Validação local (agregado,
  variáveis, categorias positivos; nível/período em formato válido; `localidades` obrigatório) evita o
  `HTTP 500` do SIDRA onde dá; combinações que só os metadados conhecem (um nível que o agregado não publica)
  ainda propagam `IbgeServerException`.
- **Spring Boot Starter** (`ibge-java-sdk-spring-boot-starter`): auto-configuração que expõe um
  `IbgeClient` pronto para injeção, configurável pelas propriedades `ibge.*` (`IbgeProperties` — url base,
  tempos limite, política de novas tentativas, vazão e User-Agent, todas opcionais, durações no formato do
  Spring). Um `IbgeClientConfigCustomizer` cobre o que não cabe em propriedade (`HttpClient` próprio,
  `ObjectMapper` custom), aplicado depois das propriedades. Os beans são `@ConditionalOnMissingBean`, então
  o aplicativo pode sobrepô-los. Registrada por `AutoConfiguration.imports` (Spring Boot 3.x).
