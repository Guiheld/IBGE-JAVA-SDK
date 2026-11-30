package solutions.held.ibge.model.agregados;

import java.util.List;

/**
 * Entrada do catálogo de agregados: uma pesquisa do IBGE e os agregados que ela publica.
 *
 * <p>O catálogo ({@link solutions.held.ibge.agregados.AgregadosApi#listarAgregados()}) agrupa os
 * agregados por pesquisa. O identificador da pesquisa é alfanumérico (por exemplo, {@code "IA"} para o
 * IPCA), diferentemente do código numérico dos agregados.</p>
 *
 * @param id identificador alfanumérico da pesquisa (por exemplo, {@code "IA"})
 * @param nome nome da pesquisa
 * @param agregados os agregados publicados pela pesquisa; nunca nulo
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public record PesquisaAgregados(String id, String nome, List<AgregadoResumo> agregados) {

    /**
     * Protege a lista de agregados: copia-a de forma imutável, tratando {@code null} como lista vazia.
     */
    public PesquisaAgregados {
        agregados = agregados == null ? List.of() : List.copyOf(agregados);
    }
}
