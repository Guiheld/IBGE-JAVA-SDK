package solutions.held.ibge.localidades;

import java.util.Objects;
import solutions.held.ibge.model.localidades.GrandeRegiao;
import solutions.held.ibge.model.localidades.Uf;

/**
 * Recorte territorial (um recurso-pai) usado para listar coleções-filho de Localidades.
 *
 * <p>
 *     O IBGE expõe coleções aninhadas por caminho — por exemplo {@code /estados/35/municipios},
 *     {@code /municipios/3550308/distritos} ou {@code /regioes-intermediarias/3301/regioes-imediatas}.
 *     Este tipo representa o pai de forma tipada, construído pelas fábricas estáticas
 *     ({@link #uf(Uf)}, {@link #mesorregiao(int)}, {@link #municipio(long)},
 *     {@link #regiaoIntermediaria(int)} …), e é passado aos métodos {@code listar...(Escopo)} da
 *     {@link LocalidadesApi}.
 * </p>
 *
 * <p>
 *     Nem todo pai vale para todo filho. Na divisão político-administrativa clássica (Região &gt; UF
 *     &gt; Mesorregião &gt; Microrregião &gt; Município &gt; Distrito): as UFs aceitam região; mesorregiões aceitam região e UF;
 *     microrregiões aceitam também mesorregião; municípios aceitam de região a
 *     microrregião; distritos aceitam também município; subdistritos aceitam também distrito. Na
 *     divisão regional de 2017 (Região &gt; UF &gt; Região intermediária &gt; Região imediata): regiões
 *     intermediárias aceitam região e UF; regiões imediatas aceitam também região intermediária. Municípios, distritos e subdistritos também aceitam o recorte por região imediata. As
 *     unidades regionais metropolitanas aceitam o recorte por UF. Um recorte sem dados devolve lista
 *     vazia, sem erro; um recorte-pai inválido para o filho é recusado pelo IBGE com {@code HTTP 404},
 *     traduzido para a exceção de cliente correspondente.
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
     * Recorta por mesorregião (válido para microrregiões, municípios, distritos e subdistritos).
     *
     * @param id código da mesorregião
     * @return o recorte correspondente
     * @since 29/11/2026
     */
    public static Escopo mesorregiao(int id) {
        return new Escopo("/mesorregioes/" + id);
    }

    /**
     * Recorta por microrregião (válido para municípios, distritos e subdistritos).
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

    /**
     * Recorta por região intermediária (válido para regiões imediatas).
     *
     * @param id código da região intermediária (quatro dígitos, por exemplo {@code 3301})
     * @return o recorte correspondente
     * @since 29/11/2026
     */
    public static Escopo regiaoIntermediaria(int id) {
        return new Escopo("/regioes-intermediarias/" + id);
    }

    /**
     * Recorta por região imediata (válido para municípios, distritos e subdistritos).
     *
     * @param id código da região imediata (seis dígitos, por exemplo {@code 310055})
     * @return o recorte correspondente
     * @since 04/12/2026
     */
    public static Escopo regiaoImediata(int id) {
        return new Escopo("/regioes-imediatas/" + id);
    }
}
