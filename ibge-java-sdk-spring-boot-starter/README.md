# IBGE-JAVA-SDK :: Spring Boot Starter

Auto-configuração Spring Boot para a [IBGE-JAVA-SDK](https://github.com/Guiheld/IBGE-JAVA-SDK): expõe um
`IbgeClient` pronto para injeção, configurável por propriedades `ibge.*`. Requer **Spring Boot 3.x** (a
partir do release `0.1.0`).

## Instalação

O starter traz o core (`ibge-java-sdk`) transitivamente — declare só o starter.

```xml
<dependency>
    <groupId>solutions.held</groupId>
    <artifactId>ibge-java-sdk-spring-boot-starter</artifactId>
    <version>0.2.0</version>
</dependency>
```

```kotlin
implementation("solutions.held:ibge-java-sdk-spring-boot-starter:0.2.0")
```

## Começo rápido

Injete o `IbgeClient` onde precisar — a auto-configuração o cria sozinha:

```java
@Service
public class MunicipiosService {

    private final IbgeClient ibge;

    public MunicipiosService(IbgeClient ibge) {
        this.ibge = ibge;
    }

    public List<Municipio> doParana() {
        return this.ibge.localidades().listarMunicipios(Escopo.uf(Uf.PR));
    }
}
```

## Configuração

Todas as chaves são opcionais; o que você não informar mantém o padrão da SDK. Durações aceitam o formato
do Spring (`30s`, `500ms`).

| Chave | Tipo | Padrão | Descrição |
|---|---|---|---|
| `ibge.url-base` | String | `https://servicodados.ibge.gov.br` | Endereço base do serviço (por exemplo, para um ambiente de teste). |
| `ibge.timeout-conexao` | Duration | `10s` | Tempo limite de estabelecimento de conexão. |
| `ibge.timeout-resposta` | Duration | `30s` | Tempo limite de resposta por requisição. |
| `ibge.max-tentativas` | Integer | `3` | Número máximo de tentativas por requisição (mínimo 1). |
| `ibge.backoff-inicial` | Duration | `500ms` | Atraso inicial do backoff entre tentativas. |
| `ibge.backoff-maximo` | Duration | `10s` | Atraso máximo do backoff entre tentativas. |
| `ibge.multiplicador-backoff` | Double | `2.0` | Multiplicador do backoff exponencial (mínimo 1.0). |
| `ibge.vazao-por-segundo` | Double | `3.0` | Vazão máxima de requisições por segundo (0 ou negativo desliga o limitador). |
| `ibge.user-agent` | String | `IBGE-JAVA-SDK/<versão>` | Identificação enviada no cabeçalho `User-Agent`. |

```yaml
ibge:
  timeout-resposta: 45s
  max-tentativas: 5
  vazao-por-segundo: 2.0
```

## Sobrescrevendo o cliente

Os beans (`IbgeClient` e `IbgeClientConfig`) são `@ConditionalOnMissingBean`: declare o seu e a
auto-configuração recua.

```java
@Bean
IbgeClient ibgeClient() {
    return IbgeClient.comConfig(IbgeClientConfig.builder().vazaoPorSegundo(1.0).build());
}
```

## Ajuste programático

O que não cabe numa propriedade — um `HttpClient` próprio (proxy, executor) ou um `ObjectMapper` custom —
vai por um `IbgeClientConfigCustomizer`, aplicado **depois** das propriedades (tem a palavra final):

```java
@Bean
IbgeClientConfigCustomizer meuProxy() {
    return builder -> builder.httpClient(
            HttpClient.newBuilder().proxy(ProxySelector.getDefault()).build());
}
```

## Cache com Spring

Os dados do IBGE já publicados são imutáveis (séries históricas, divisão territorial), então combinam com
o cache do Spring. Anote seus próprios métodos de serviço com `@Cacheable` — a SDK não cacheia por conta
própria.

## Testes

Em testes de fatia que não devem tocar a rede, troque o `IbgeClient` por um mock com `@MockitoBean`
(`org.springframework.test.context.bean.override.mockito.MockitoBean` — o antigo `@MockBean` está
depreciado no Boot 3.4+):

```java
@MockitoBean
IbgeClient ibge;
```

Para testar a própria auto-configuração sem subir um aplicativo, use `ApplicationContextRunner`.

## Como funciona

`IbgeProperties` (as chaves `ibge.*`) → `IbgeAutoConfiguration` (monta o `IbgeClientConfig` e aplica os
`IbgeClientConfigCustomizer`) → registrada em
`META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`. A auto-configuração só
age quando a SDK está no classpath e cede a qualquer bean que o seu aplicativo já forneça.
