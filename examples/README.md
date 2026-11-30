# Exemplos

Exemplos executáveis da IBGE-JAVA-SDK, mantidos fora de `src/` (não entram no artefato publicado).
Cada arquivo é um programa de **arquivo único** do Java (roda com `java Arquivo.java`, sem compilar
à parte).

## Disponíveis

| Arquivo | Sub-API | O que mostra |
|---|---|---|
| [`ExemploLocalidades.java`](ExemploLocalidades.java) | Localidades | Listar e buscar regiões, estados, mesorregiões, microrregiões, municípios, distritos e subdistritos, regiões intermediárias e imediatas, regiões metropolitanas, aglomerações urbanas e países; recorte territorial com `Escopo`; projeção nivelada (`view=nivelado`) com ordenação server-side e acessores tipados de `LocalidadeNivelada`; identificadores tipados `Uf`/`GrandeRegiao` (`fromCodigo`/`fromSigla`); agrupar UFs por região; tratamento de "não encontrado" como `Optional` vazio. |
| [`ExemploAgregados.java`](ExemploAgregados.java) | Agregados (SIDRA) | Catálogo de agregados por pesquisa; metadados de um agregado (periodicidade, níveis territoriais, variáveis e classificações); períodos de referência; localidades por nível (`N1`/`N6`); validação local do código do agregado. |

A receita de **Nomes** chega junto com essa sub-API, em um ciclo seguinte.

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
