# Exemplos

Exemplos executáveis da IBGE-JAVA-SDK, mantidos fora de `src/` (não entram no artefato publicado).
Cada arquivo é um programa de **arquivo único** do Java (roda com `java Arquivo.java`, sem compilar
à parte).

## Disponíveis

| Arquivo | Sub-API | O que mostra |
|---|---|---|
| [`ExemploLocalidades.java`](ExemploLocalidades.java) | Localidades | Listar e buscar regiões, estados, mesorregiões, microrregiões, municípios, distritos e subdistritos, regiões intermediárias e imediatas, regiões metropolitanas, aglomerações urbanas e países; recorte territorial com `Escopo`; projeção nivelada (`view=nivelado`) com ordenação server-side e acessores tipados de `LocalidadeNivelada`; identificadores tipados `Uf`/`GrandeRegiao` (`fromCodigo`/`fromSigla`); agrupar UFs por região; tratamento de "não encontrado" como `Optional` vazio. |
| [`ExemploAgregados.java`](ExemploAgregados.java) | Agregados (SIDRA) | Catálogo de agregados por pesquisa; metadados de um agregado (periodicidade, níveis territoriais, variáveis e classificações); períodos de referência; localidades por nível (`N1`/`N6`); a série de **dados** via `ConsultaDados` (observações canônicas, com o sentinela `-`→zero absoluto, e o escape hatch tabular `flat`); validação local do código do agregado. |
| [`ExemploNomes.java`](ExemploNomes.java) | Nomes (Censo) | Série histórica de frequência de um nome por década; consulta de vários nomes de uma vez (casados por nome, pois a ordem da resposta não segue a consulta); frequência agrupada por UF (proporção por 100 mil hab.); ranking dos nomes mais frequentes; recortes tipados `ConsultaNomes` (sexo/localidade), `Decada` e `Sexo`. |
| [`ExemploCnae.java`](ExemploCnae.java) | CNAE | A hierarquia de cinco níveis (seção → divisão → grupo → classe → subclasse): listar cada nível, descer por navegação pai→filho (`listarDivisoesDaSecao`, `listarSubclassesDaClasse`), buscar por id com a cadeia de ancestrais embutida, as `atividades` de uma subclasse, e "não encontrado" como `Optional` vazio. |
| [`ExemploPesquisas.java`](ExemploPesquisas.java) | Pesquisas | Catálogo de pesquisas; uma pesquisa (MUNIC) com seus períodos; a árvore de indicadores de um período (`listarIndicadores`); os resultados de um indicador por localidade (`consultarResultados`), com valor e nota por período; e o ranking das localidades por um indicador (`consultarRanking`), com posição e empates. |

## Como rodar

O reator é multi-módulo, então monte o classpath a partir do **core** (a raiz é só agregadora e não
tem `target/classes`):

```bash
# na raiz do repositório
mvn -pl ibge-java-sdk -am install -DskipTests
mvn -pl ibge-java-sdk dependency:build-classpath -Dmdep.outputFile=cp.txt -q

# Linux/macOS (separador de classpath ':')
java -cp "ibge-java-sdk/target/classes:$(cat cp.txt)" examples/ExemploLocalidades.java

# Windows (PowerShell; separador de classpath ';')
java -cp "ibge-java-sdk/target/classes;$(Get-Content cp.txt)" examples/ExemploLocalidades.java
```

> Os exemplos consultam os endpoints **reais** do IBGE, então precisam de acesso à internet. Em
> consoles legados do Windows (code page 1252), os acentos podem sair truncados na tela — é só a
> codificação do terminal; os dados chegam corretos em UTF-8.
