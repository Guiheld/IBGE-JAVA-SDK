## O quê e por quê

<!-- Descreva a mudança e a motivação. -->

Parte de Guiheld/java-sdks-hub#4.

## Checklist

- [ ] `mvn verify` passa (compila, testes JUnit 5, Spotless).
- [ ] `mvn spotless:apply` rodado (formatação palantir-java-format).
- [ ] Javadoc em pt-BR na API pública nova/alterada.
- [ ] Testes offline (`HttpServer` do JDK) e, quando aplicável, ao vivo (`@RequerIbge`) cobrindo a mudança.
- [ ] `CHANGELOG.md` atualizado em `## [0.3.0-SNAPSHOT] — Não lançado`.
