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

    /** {@code GET /localidades/mesorregioes} — lista as mesorregiões. */
    MESORREGIOES_LISTAR,

    /** {@code GET /localidades/mesorregioes/{id}} — busca uma mesorregião. */
    MESORREGIOES_BUSCAR,

    /** {@code GET /localidades/microrregioes} — lista as microrregiões. */
    MICRORREGIOES_LISTAR,

    /** {@code GET /localidades/microrregioes/{id}} — busca uma microrregião. */
    MICRORREGIOES_BUSCAR,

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
    REGIOES_IMEDIATAS_POR_ESCOPO
}
