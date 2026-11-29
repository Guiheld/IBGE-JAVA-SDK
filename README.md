# IBGE-JAVA-SDK

[![Java](https://img.shields.io/badge/Java-17%2B-blue)](https://adoptium.net/)
[![License](https://img.shields.io/badge/license-Apache--2.0-blue)](LICENSE)
[![Maven Central](https://img.shields.io/maven-central/v/solutions.held/ibge-java-sdk)](https://central.sonatype.com/artifact/solutions.held/ibge-java-sdk)
[![CI](https://github.com/Guiheld/IBGE-JAVA-SDK/actions/workflows/ci.yml/badge.svg?event=pull_request)](https://github.com/Guiheld/IBGE-JAVA-SDK/actions/workflows/ci.yml)

SDK Java 17 para as **APIs de dados públicas do IBGE** (`servicodados.ibge.gov.br`) — sem
autenticação, com modelos imutáveis, enums tipados e transporte resiliente (retry, backoff e
limitação de vazão). Dependência única em tempo de execução: Jackson.

> **Status:** em desenvolvimento (`0.1.0`). O primeiro ciclo cobre a fundação + **Localidades**,
> **Agregados/SIDRA** e **Nomes**; as demais sub-APIs do IBGE entram em ciclos seguintes. Enquanto
> o conjunto não fecha, os artefatos saem apenas no **GitHub Packages** — o Maven Central é o marco
> do `1.0.0`.

## Módulos

| Módulo | Coordenadas | Para quê |
|---|---|---|
| Core | `solutions.held:ibge-java-sdk` | A SDK. Use este. |
| Spring Boot Starter | `solutions.held:ibge-java-sdk-spring-boot-starter` | Auto-configuração Spring Boot 3.x (traz o core transitivamente). |

> O `ibge-dados-parent` é apenas o POM agregador de build — **não** é uma dependência; não o
> declare.

## Requisitos

- Java 17 ou superior.

## Documentação

Guias por domínio, paginação e tratamento de erros ficam na
[wiki](https://github.com/Guiheld/IBGE-JAVA-SDK/wiki). O Javadoc completo (em pt-BR) acompanha o
artefato publicado.

## Licença

[Apache-2.0](LICENSE). Projeto independente, sem afiliação com o IBGE.
