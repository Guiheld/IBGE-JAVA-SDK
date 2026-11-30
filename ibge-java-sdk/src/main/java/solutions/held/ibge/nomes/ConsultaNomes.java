package solutions.held.ibge.nomes;

import java.util.Objects;
import solutions.held.ibge.model.localidades.Uf;
import solutions.held.ibge.model.nomes.Sexo;

/**
 * Recorte opcional (sexo e localidade) das consultas de Nomes.
 *
 * <p>
 *     Agrupa os dois filtros que valem tanto para a frequência quanto para o ranking — o sexo e a
 *     localidade — num único objeto imutável, evitando a multiplicação de sobrecargas. É construído por
 *     encadeamento a partir de {@link #criar()}, e cada função devolve uma nova instância:
 * </p>
 *
 * <pre>{@code
 * ConsultaNomes recorte = ConsultaNomes.criar().naUf(Uf.RJ).comSexo(Sexo.FEMININO);
 * }</pre>
 *
 * <p>
 *     A localidade pode ser uma UF ({@link #naUf(Uf)}) ou um município ({@link #noMunicipio(int)}) — a
 *     última chamada vence. A década é um recorte exclusivo do ranking e, por isso, é um parâmetro
 *     próprio de {@link NomesApi#listarRanking(solutions.held.ibge.model.nomes.Decada, ConsultaNomes)},
 *     não deste recorte.
 * </p>
 *
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public final class ConsultaNomes {

    private final String localidade;
    private final Sexo sexo;

    private ConsultaNomes(String localidade, Sexo sexo) {
        this.localidade = localidade;
        this.sexo = sexo;
    }

    /**
     * Cria um recorte vazio (sem filtro de sexo nem de localidade).
     *
     * @return um novo recorte vazio
     * @since 29/11/2026
     */
    public static ConsultaNomes criar() {
        return new ConsultaNomes(null, null);
    }

    /**
     * Recorta por sexo.
     *
     * @param sexo o sexo a filtrar
     * @return um novo recorte com o sexo definido
     * @throws NullPointerException quando {@code sexo} é nulo
     * @since 29/11/2026
     */
    public ConsultaNomes comSexo(Sexo sexo) {
        Objects.requireNonNull(sexo, "sexo não pode ser nulo.");
        return new ConsultaNomes(this.localidade, sexo);
    }

    /**
     * Recorta por unidade da federação.
     *
     * @param uf a UF a filtrar
     * @return um novo recorte com a localidade definida para a UF
     * @throws NullPointerException quando {@code uf} é nula
     * @since 29/11/2026
     */
    public ConsultaNomes naUf(Uf uf) {
        Objects.requireNonNull(uf, "uf não pode ser nula.");
        return new ConsultaNomes(String.valueOf(uf.codigo()), this.sexo);
    }

    /**
     * Recorta por município, a partir do código do IBGE.
     *
     * @param municipio código do município (por exemplo, {@code 3304557} para a cidade do Rio de Janeiro)
     * @return um novo recorte com a localidade definida para o município
     * @throws IllegalArgumentException quando {@code municipio} não é positivo
     * @since 29/11/2026
     */
    public ConsultaNomes noMunicipio(int municipio) {
        if (municipio <= 0) {
            throw new IllegalArgumentException("O código do município deve ser positivo; recebido: " + municipio + ".");
        }
        return new ConsultaNomes(String.valueOf(municipio), this.sexo);
    }

    String localidade() {
        return this.localidade;
    }

    Sexo sexo() {
        return this.sexo;
    }
}
