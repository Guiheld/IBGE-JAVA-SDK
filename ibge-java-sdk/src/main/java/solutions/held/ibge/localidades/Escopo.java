package solutions.held.ibge.localidades;

import java.util.Objects;
import solutions.held.ibge.model.localidades.GrandeRegiao;
import solutions.held.ibge.model.localidades.Uf;

/**
 * Recorte territorial (um recurso-pai) usado para listar coleções-filho de Localidades.
 *
 * <p>
 *     O IBGE expõe coleções aninhadas por caminho — por exemplo {@code /estados/35/municipios} ou
 *     {@code /municipios/3550308/distritos}. Este tipo representa o pai de forma tipada, construído
 *     pelas fábricas estáticas ({@link #uf(Uf)}, {@link #mesorregiao(int)}, {@link #municipio(long)}
 *     …), e é passado a {@link LocalidadesApi#listarMunicipios(Escopo)},
 *     {@link LocalidadesApi#listarDistritos(Escopo)} e
 *     {@link LocalidadesApi#listarSubdistritos(Escopo)}.
 * </p>
 *
 * <p>
 *     Nem tod0 pai vale para tod0 filho (a hierarquia é Região &gt; UF &gt; Mesorregião &gt;
 *     Microrregião &gt; Município &gt; Distrito): municípios aceitam de região a microrregião;
 *     distritos aceitam também município; subdistritos aceitam também distrito. Um recorte sem dados
 *     devolve lista vazia, sem erro.
 * </p>
 *
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public final class Escopo {

    private final String caminho;

    private Escopo(String caminho) {
        this.caminho = caminho;
    }

    String caminho() {
        return this.caminho;
    }

    /**
     * Recorta por região, a partir do código numérico.
     *
     * @param id código da região (de 1 a 5)
     * @return o recorte correspondente
     * @since 29/11/2026
     */
    public static Escopo regiao(int id) {
        return new Escopo("/regioes/" + id);
    }

    /**
     * Recorta por região, a partir do identificador tipado.
     *
     * @param regiao a grande região
     * @return o recorte correspondente
     * @throws NullPointerException quando {@code regiao} é nula
     * @since 29/11/2026
     */
    public static Escopo regiao(GrandeRegiao regiao) {
        Objects.requireNonNull(regiao, "regiao não pode ser nula.");
        return regiao(regiao.codigo());
    }

    /**
     * Recorta por unidade da federação, a partir do identificador tipado.
     *
     * @param uf a unidade da federação
     * @return o recorte correspondente
     * @throws NullPointerException quando {@code uf} é nula
     * @since 29/11/2026
     */
    public static Escopo uf(Uf uf) {
        Objects.requireNonNull(uf, "uf não pode ser nula.");
        return new Escopo("/estados/" + uf.codigo());
    }

    /**
     * Recorta por unidade da federação, a partir do código numérico.
     *
     * @param id código da UF (por exemplo, {@code 35} para São Paulo)
     * @return o recorte correspondente
     * @since 29/11/2026
     */
    public static Escopo uf(int id) {
        return new Escopo("/estados/" + id);
    }

    /**
     * Recorta por mesorregião.
     *
     * @param id código da mesorregião
     * @return o recorte correspondente
     * @since 29/11/2026
     */
    public static Escopo mesorregiao(int id) {
        return new Escopo("/mesorregioes/" + id);
    }

    /**
     * Recorta por microrregião.
     *
     * @param id código da microrregião
     * @return o recorte correspondente
     * @since 29/11/2026
     */
    public static Escopo microrregiao(int id) {
        return new Escopo("/microrregioes/" + id);
    }

    /**
     * Recorta por município (válido para distritos e subdistritos).
     *
     * @param id código do município
     * @return o recorte correspondente
     * @since 29/11/2026
     */
    public static Escopo municipio(long id) {
        return new Escopo("/municipios/" + id);
    }

    /**
     * Recorta por distrito (válido para subdistritos).
     *
     * @param id código do distrito
     * @return o recorte correspondente
     * @since 29/11/2026
     */
    public static Escopo distrito(long id) {
        return new Escopo("/distritos/" + id);
    }
}
