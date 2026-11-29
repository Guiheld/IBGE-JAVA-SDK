package solutions.held.ibge.localidades;

/**
 * Recurso de Localidades que aceita a projeção nivelada ({@code view=nivelado}).
 *
 * <p>
 *     A API de Localidades do IBGE oferece uma visão <em>nivelada</em>: em vez de objetos aninhados, cada
 *     item vem como um mapa plano de chaves hifenizadas que denormaliza toda a hierarquia do recurso (por
 *     exemplo, para um município, as chaves {@code municipio-id}, {@code microrregiao-nome},
 *     {@code UF-sigla} e {@code regiao-nome}, entre outras). Este enum lista os recursos para os quais a
 *     API de fato aplica essa projeção; é passado a
 *     {@link LocalidadesApi#listarNivelado(RecursoNivelavel)} e suas sobrecargas.
 * </p>
 *
 * <p>
 *     As unidades regionais metropolitanas e as aglomerações urbanas ficam de fora de propósito: o IBGE
 *     <strong>ignora</strong> {@code view=nivelado} nesses recursos (continua devolvendo a forma aninhada,
 *     com sub-regiões e municípios), de modo que uma projeção nivelada não faria sentido para eles.
 * </p>
 *
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public enum RecursoNivelavel {

    /** As grandes regiões ({@code /regioes}). */
    REGIOES("/regioes"),

    /** As unidades da federação ({@code /estados}). */
    ESTADOS("/estados"),

    /** As mesorregiões ({@code /mesorregioes}). */
    MESORREGIOES("/mesorregioes"),

    /** As microrregiões ({@code /microrregioes}). */
    MICRORREGIOES("/microrregioes"),

    /** Os municípios ({@code /municipios}) — a projeção funde as divisões clássica e de 2017. */
    MUNICIPIOS("/municipios"),

    /** Os distritos ({@code /distritos}). */
    DISTRITOS("/distritos"),

    /** Os subdistritos ({@code /subdistritos}). */
    SUBDISTRITOS("/subdistritos"),

    /** As regiões intermediárias da divisão de 2017 ({@code /regioes-intermediarias}). */
    REGIOES_INTERMEDIARIAS("/regioes-intermediarias"),

    /** As regiões imediatas da divisão de 2017 ({@code /regioes-imediatas}). */
    REGIOES_IMEDIATAS("/regioes-imediatas"),

    /** Os países da classificação geográfica mundial ({@code /paises}). */
    PAISES("/paises");

    private final String caminho;

    RecursoNivelavel(String caminho) {
        this.caminho = caminho;
    }

    /**
     * Segmento de caminho do recurso, começando por barra (por exemplo {@code /municipios}).
     *
     * @return o segmento de caminho
     * @since 29/11/2026
     */
    String caminho() {
        return this.caminho;
    }
}
