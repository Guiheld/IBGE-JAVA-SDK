# Contribuindo

Obrigado pelo interesse em contribuir com o IBGE-JAVA-SDK! Este documento resume como propor
mudanças.

## Como contribuir

1. Abra uma _issue_ descrevendo o problema ou a proposta antes de um _pull request_ maior.
2. Faça um _fork_ e crie um _branch_ a partir de `master`.
3. Implemente a mudança com testes.
4. Garanta que o build está verde (veja abaixo).
5. Abra um _pull request_ descrevendo o quê e o porquê.

## Build e testes

Requer **Java 17+**. O projeto usa Maven (há um `pom.xml` na raiz).

```bash
mvn verify
```

Isso compila, roda os testes (JUnit 5) e verifica a formatação com o Spotless.

Os testes têm dois níveis:

- **Offline:** usam o `com.sun.net.httpserver.HttpServer` do JDK como stub (sem WireMock, sem
  Mockito).
- **Ao vivo** (anotados com `@RequerIbge`, tag `ao-vivo`): consultam os endpoints reais do IBGE.
  Rodam por padrão; para pular localmente (sem rede): `mvn verify -DexcludedGroups=ao-vivo`. Se o
  IBGE estiver fora do ar, eles são pulados automaticamente (não falham).

Para corrigir a formatação automaticamente:

```bash
mvn spotless:apply
```

## Convenções de código

- **Formatação:** Spotless com `palantir-java-format` — rode `mvn spotless:apply` antes de commitar.
- **Javadoc:** em português, em bloco, em toda a API pública.
- **Imutabilidade:** modelos são records imutáveis; listas expostas são imutáveis e nunca nulas.
- **Dependências:** o artefato publicado depende apenas do Jackson. Não adicione dependências de
  tempo de execução sem necessidade clara; dependências de teste ficam em `scope=test`.

## Escopo

Esta SDK cobre as **APIs de dados públicas do IBGE** (`servicodados.ibge.gov.br`), sem
autenticação. Além das consultas (GET), cobre também os serviços que recebem arquivo (por exemplo,
o envio de arquivos RINEX para processamento), encaminhando ao endpoint do IBGE o arquivo fornecido
pelo consumidor.
