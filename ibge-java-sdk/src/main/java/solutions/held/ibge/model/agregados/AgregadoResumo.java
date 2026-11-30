package solutions.held.ibge.model.agregados;

/**
 * Resumo de um agregado estatístico, como aparece no catálogo de agregados.
 *
 * <p>Traz apenas o código e o nome; os metadados completos (variáveis, classificações, periodicidade e
 * níveis territoriais) são obtidos à parte por
 * {@link solutions.held.ibge.agregados.AgregadosApi#buscarMetadados(int)}.</p>
 *
 * @param id código numérico do agregado (por exemplo, {@code 1419})
 * @param nome nome do agregado
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public record AgregadoResumo(int id, String nome) {}
