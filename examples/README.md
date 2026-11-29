# Exemplos

Exemplos executáveis da IBGE-JAVA-SDK, mantidos fora de `src/` (não entram no artefato publicado).

As receitas chegam junto com as primeiras sub-APIs (Localidades, Agregados/SIDRA e Nomes). Cada
arquivo será executável com o _single-file runner_ do Java. Como o reator é multi-módulo, monte o
classpath a partir do **core** (a raiz é só agregadora e não tem `target/classes`):

```bash
# na raiz do repositório
mvn -pl ibge-java-sdk -am install -DskipTests
mvn -pl ibge-java-sdk dependency:build-classpath -Dmdep.outputFile=cp.txt -q
java -cp "ibge-java-sdk/target/classes:$(cat cp.txt)" examples/ExemploLocalidades.java
```
