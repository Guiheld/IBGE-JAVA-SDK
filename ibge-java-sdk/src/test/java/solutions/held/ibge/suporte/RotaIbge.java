package solutions.held.ibge.suporte;

/**
 * Catálogo das rotas da API do IBGE cobertas por testes.
 *
 * <p>Cada etapa adiciona aqui as rotas que implementa; os testes as referenciam via {@link CobreRota},
 * e o meta-teste {@code CoberturaDeRotasTest} garante que nenhuma rota catalogada fique sem teste
 * offline e sem teste ao vivo.</p>
 *
 * @author Guilherme A. Held
 * @since 28/11/2026
 */
public enum RotaIbge {

    /** {@code GET /localidades/regioes} — lista as regiões. */
    REGIOES_LISTAR,

    /** {@code GET /localidades/regioes/{id}} — busca uma região. */
    REGIOES_BUSCAR,

    /** {@code GET /localidades/estados} — lista os estados. */
    ESTADOS_LISTAR,

    /** {@code GET /localidades/estados/{id|sigla}} — busca um estado. */
    ESTADOS_BUSCAR,

    /** {@code GET /localidades/regioes/{regiao}/estados} — lista as UFs de uma região. */
    ESTADOS_POR_ESCOPO,

    /** {@code GET /localidades/mesorregioes} — lista as mesorregiões. */
    MESORREGIOES_LISTAR,

    /** {@code GET /localidades/mesorregioes/{id}} — busca uma mesorregião. */
    MESORREGIOES_BUSCAR,

    /** {@code GET /localidades/{escopo}/mesorregioes} — lista mesorregiões de um recorte territorial. */
    MESORREGIOES_POR_ESCOPO,

    /** {@code GET /localidades/microrregioes} — lista as microrregiões. */
    MICRORREGIOES_LISTAR,

    /** {@code GET /localidades/microrregioes/{id}} — busca uma microrregião. */
    MICRORREGIOES_BUSCAR,

    /** {@code GET /localidades/{escopo}/microrregioes} — lista microrregiões de um recorte territorial. */
    MICRORREGIOES_POR_ESCOPO,

    /** {@code GET /localidades/municipios} — lista os municípios. */
    MUNICIPIOS_LISTAR,

    /** {@code GET /localidades/municipios/{id}} — busca um município. */
    MUNICIPIOS_BUSCAR,

    /** {@code GET /localidades/{escopo}/municipios} — lista municípios de um recorte territorial. */
    MUNICIPIOS_POR_ESCOPO,

    /** {@code GET /localidades/distritos} — lista os distritos. */
    DISTRITOS_LISTAR,

    /** {@code GET /localidades/distritos/{id}} — busca um distrito. */
    DISTRITOS_BUSCAR,

    /** {@code GET /localidades/{escopo}/distritos} — lista distritos de um recorte territorial. */
    DISTRITOS_POR_ESCOPO,

    /** {@code GET /localidades/subdistritos} — lista os subdistritos. */
    SUBDISTRITOS_LISTAR,

    /** {@code GET /localidades/subdistritos/{id}} — busca um subdistrito. */
    SUBDISTRITOS_BUSCAR,

    /** {@code GET /localidades/{escopo}/subdistritos} — lista subdistritos de um recorte territorial. */
    SUBDISTRITOS_POR_ESCOPO,

    /** {@code GET /localidades/regioes-intermediarias} — lista as regiões intermediárias. */
    REGIOES_INTERMEDIARIAS_LISTAR,

    /** {@code GET /localidades/regioes-intermediarias/{id}} — busca uma região intermediária. */
    REGIOES_INTERMEDIARIAS_BUSCAR,

    /** {@code GET /localidades/{escopo}/regioes-intermediarias} — lista intermediárias de um recorte. */
    REGIOES_INTERMEDIARIAS_POR_ESCOPO,

    /** {@code GET /localidades/regioes-imediatas} — lista as regiões imediatas. */
    REGIOES_IMEDIATAS_LISTAR,

    /** {@code GET /localidades/regioes-imediatas/{id}} — busca uma região imediata. */
    REGIOES_IMEDIATAS_BUSCAR,

    /** {@code GET /localidades/{escopo}/regioes-imediatas} — lista imediatas de um recorte territorial. */
    REGIOES_IMEDIATAS_POR_ESCOPO,

    /** {@code GET /localidades/regioes-metropolitanas} — lista as unidades regionais metropolitanas. */
    REGIOES_METROPOLITANAS_LISTAR,

    /** {@code GET /localidades/regioes-metropolitanas/{id}} — busca uma unidade regional metropolitana. */
    REGIOES_METROPOLITANAS_BUSCAR,

    /** {@code GET /localidades/{escopo}/regioes-metropolitanas} — lista metropolitanas de um recorte. */
    REGIOES_METROPOLITANAS_POR_ESCOPO,

    /** {@code GET /localidades/aglomeracoes-urbanas} — lista as aglomerações urbanas. */
    AGLOMERACOES_URBANAS_LISTAR,

    /** {@code GET /localidades/aglomeracoes-urbanas/{id}} — busca uma aglomeração urbana. */
    AGLOMERACOES_URBANAS_BUSCAR,

    /** {@code GET /localidades/regioes-integradas-de-desenvolvimento} — lista as RIDEs. */
    RIDE_LISTAR,

    /** {@code GET /localidades/regioes-integradas-de-desenvolvimento/{id}} — busca uma RIDE. */
    RIDE_BUSCAR,

    /** {@code GET /localidades/paises} — lista os países. */
    PAISES_LISTAR,

    /** {@code GET /localidades/paises/{M49}} — busca um país pelo código M49. */
    PAISES_BUSCAR,

    /** {@code GET /localidades/{recurso}?view=nivelado} — projeção nivelada (mapa plano) de um recurso. */
    LOCALIDADES_VIEW_NIVELADO,

    /** {@code GET /localidades/{recurso}?orderBy=...} — ordenação server-side (por id ou nome). */
    LOCALIDADES_ORDER_BY,

    /** {@code GET /agregados} — lista o catálogo de agregados, agrupados por pesquisa. */
    AGREGADOS_LISTAR,

    /** {@code GET /agregados?periodo=&assunto=&classificacao=&periodicidade=&nivel=} — catálogo filtrado. */
    AGREGADOS_FILTROS,

    /** {@code GET /agregados/{id}/metadados} — metadados de um agregado. */
    AGREGADOS_METADADOS,

    /** {@code GET /agregados/{id}/periodos} — períodos de referência de um agregado. */
    AGREGADOS_PERIODOS,

    /** {@code GET /agregados/{id}/localidades/{nivel}} — localidades de um agregado por nível. */
    AGREGADOS_LOCALIDADES,

    /** {@code GET /agregados/{id}/periodos/{p}/variaveis/{v}} — série de dados (observações). */
    AGREGADOS_DADOS,

    /** {@code GET /agregados/{id}/…?view=flat} — série de dados na visão tabular (flat). */
    AGREGADOS_DADOS_FLAT,

    /** {@code GET /censos/nomes/{nome}} — frequência de um nome por década (série histórica). */
    NOMES_FREQUENCIA,

    /** {@code GET /censos/nomes/{nome}?groupBy=UF} — frequência de um nome agrupada por UF. */
    NOMES_FREQUENCIA_POR_UF,

    /** {@code GET /censos/nomes/ranking} — ranking dos nomes mais frequentes. */
    NOMES_RANKING,

    /** {@code GET /cnae/secoes} — lista as seções da CNAE. */
    CNAE_SECOES_LISTAR,

    /** {@code GET /cnae/secoes/{id}} — busca uma seção. */
    CNAE_SECOES_BUSCAR,

    /** {@code GET /cnae/divisoes} — lista as divisões. */
    CNAE_DIVISOES_LISTAR,

    /** {@code GET /cnae/secoes/{id}/divisoes} — divisões de uma seção. */
    CNAE_DIVISOES_POR_SECAO,

    /** {@code GET /cnae/divisoes/{id}} — busca uma divisão. */
    CNAE_DIVISOES_BUSCAR,

    /** {@code GET /cnae/grupos} — lista os grupos. */
    CNAE_GRUPOS_LISTAR,

    /** {@code GET /cnae/divisoes/{id}/grupos} — grupos de uma divisão. */
    CNAE_GRUPOS_POR_DIVISAO,

    /** {@code GET /cnae/grupos/{id}} — busca um grupo. */
    CNAE_GRUPOS_BUSCAR,

    /** {@code GET /cnae/classes} — lista as classes. */
    CNAE_CLASSES_LISTAR,

    /** {@code GET /cnae/grupos/{id}/classes} — classes de um grupo. */
    CNAE_CLASSES_POR_GRUPO,

    /** {@code GET /cnae/classes/{id}} — busca uma classe. */
    CNAE_CLASSES_BUSCAR,

    /** {@code GET /cnae/subclasses} — lista as subclasses. */
    CNAE_SUBCLASSES_LISTAR,

    /** {@code GET /cnae/classes/{id}/subclasses} — subclasses de uma classe. */
    CNAE_SUBCLASSES_POR_CLASSE,

    /** {@code GET /cnae/subclasses/{id}} — busca uma subclasse. */
    CNAE_SUBCLASSES_BUSCAR,

    /** {@code GET /cnae/secoes/{id}/grupos} — grupos de uma seção (salto de nível). */
    CNAE_GRUPOS_POR_SECAO,

    /** {@code GET /cnae/secoes/{id}/classes} — classes de uma seção (salto de nível). */
    CNAE_CLASSES_POR_SECAO,

    /** {@code GET /cnae/secoes/{id}/subclasses} — subclasses de uma seção (salto de nível). */
    CNAE_SUBCLASSES_POR_SECAO,

    /** {@code GET /cnae/divisoes/{id}/classes} — classes de uma divisão (salto de nível). */
    CNAE_CLASSES_POR_DIVISAO,

    /** {@code GET /cnae/divisoes/{id}/subclasses} — subclasses de uma divisão (salto de nível). */
    CNAE_SUBCLASSES_POR_DIVISAO,

    /** {@code GET /cnae/grupos/{id}/subclasses} — subclasses de um grupo (salto de nível). */
    CNAE_SUBCLASSES_POR_GRUPO,

    /** {@code GET /pesquisas} — lista o catálogo de pesquisas. */
    PESQUISAS_LISTAR,

    /** {@code GET /pesquisas/{id}} — busca uma pesquisa. */
    PESQUISAS_BUSCAR,

    /** {@code GET /pesquisas/{id}/periodos} — períodos de uma pesquisa. */
    PESQUISAS_PERIODOS,

    /** {@code GET /pesquisas/{id}/periodos/{p}/indicadores} — árvore de indicadores de um período. */
    PESQUISAS_INDICADORES,

    /** {@code GET /pesquisas/{id}/periodos/{p}/indicadores/{ind}/resultados/{loc}} — resultados por localidade. */
    PESQUISAS_RESULTADOS,

    /** {@code GET /pesquisas/{id}/periodos/{p}/indicadores/{ind}/ranking} — ranking das localidades por indicador. */
    PESQUISAS_RANKING,

    /** {@code GET /metadados/pesquisas} — lista as pesquisas com metadados associados. */
    METADADOS_PESQUISAS,

    /** {@code GET /metadados/pesquisas/{pesquisa}/periodos} — períodos com metadados de uma pesquisa. */
    METADADOS_PERIODOS,

    /** {@code GET /metadados/{pesquisa}/{ano}[/{mes}/{ordem}]} — metadados de uma pesquisa num período. */
    METADADOS_DETALHE
}
