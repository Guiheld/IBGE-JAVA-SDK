package solutions.held.ibge.agregados;

import java.util.List;
import java.util.Map;
import solutions.held.ibge.model.agregados.LocalidadeAgregado;

/**
 * Representação de fio (interna) da visão padrão do endpoint de dados do SIDRA. A SDK a achata na lista
 * plana de {@link solutions.held.ibge.model.agregados.Observacao}. Os códigos textuais ({@code "63"},
 * {@code "315"}) são coagidos para {@code int} pelo mapeador.
 *
 * @param id código da variável
 * @param variavel nome da variável
 * @param unidade unidade de medida
 * @param resultados os resultados (um por combinação de categorias de classificação)
 * @author Guilherme A. Held
 * @since 30/11/2026
 */
record VariavelDadosWire(int id, String variavel, String unidade, List<ResultadoWire> resultados) {

    /**
     * Um resultado: as categorias que o situam e as séries por localidade.
     *
     * @param classificacoes as classificações/categorias desta célula
     * @param series as séries por localidade
     */
    record ResultadoWire(List<ClassificacaoWire> classificacoes, List<SerieWire> series) {}

    /**
     * Uma classificação dentro de um resultado: a categoria selecionada vem no mapa {@code categoria}
     * (código &rarr; nome), tipicamente com um único par.
     *
     * @param id código da classificação
     * @param nome nome da classificação
     * @param categoria mapa código&rarr;nome da categoria selecionada
     */
    record ClassificacaoWire(int id, String nome, Map<String, String> categoria) {}

    /**
     * Uma série de uma localidade: o mapa {@code serie} leva cada período ao valor cru (texto).
     *
     * @param localidade a localidade da série
     * @param serie mapa período&rarr;valor cru
     */
    record SerieWire(LocalidadeAgregado localidade, Map<String, String> serie) {}
}
