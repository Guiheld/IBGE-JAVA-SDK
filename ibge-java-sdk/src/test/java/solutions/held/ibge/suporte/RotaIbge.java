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
    MICRORREGIOES_BUSCAR
}
