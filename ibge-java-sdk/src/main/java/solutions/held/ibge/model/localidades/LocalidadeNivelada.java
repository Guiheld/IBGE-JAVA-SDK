package solutions.held.ibge.model.localidades;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.OptionalLong;
import java.util.Set;

/**
 * Projeção nivelada ({@code view=nivelado}) de um recurso de Localidades: um mapa plano que denormaliza
 * toda a hierarquia em um único nível.
 *
 * <p>
 *     Em vez de objetos aninhados, o IBGE devolve cada item como um conjunto de chaves hifenizadas. Para
 *     um município, por exemplo: {@code municipio-id}, {@code municipio-nome}, {@code microrregiao-id},
 *     {@code mesorregiao-nome}, {@code regiao-imediata-id}, {@code regiao-intermediaria-nome},
 *     {@code UF-id}, {@code UF-sigla}, {@code UF-nome}, {@code regiao-id}, {@code regiao-sigla} e
 *     {@code regiao-nome}. Os nomes das chaves variam por recurso (um país usa {@code pais-M49},
 *     {@code pais-ISO-ALPHA-2}, {@code sub-regiao-nome} e afins). Como esse formato é um dado tabular —
 *     não um tipo de domínio fixo — ele é representado por um mapa de atributos, não por um
 *     {@code record} com campos nomeados.
 * </p>
 *
 * <p>
 *     Os valores são heterogêneos: textos ({@link String}), inteiros ({@link Integer} ou, para
 *     identificadores longos como os de subdistrito, {@link Long}) e, ocasionalmente, {@code null} (por
 *     exemplo, {@code regiao-intermediaria-M49} de um país que não a possui). Os acessores
 *     {@link #texto(String)}, {@link #inteiro(String)} e {@link #longo(String)} fazem a conversão de
 *     forma segura e devolvem vazio quando a chave está ausente ou o valor é {@code null}; o
 *     {@link #atributos()} dá acesso ao mapa completo, imutável e em ordem de inserção.
 * </p>
 *
 * @param atributos o mapa plano de atributos da projeção nivelada
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public record LocalidadeNivelada(Map<String, Object> atributos) {

    /**
     * Compacta e protege o mapa recebido: faz uma cópia imutável, preservando a ordem de inserção e os
     * valores {@code null}.
     *
     * @throws NullPointerException quando {@code atributos} é nulo
     */
    public LocalidadeNivelada {
        Objects.requireNonNull(atributos, "atributos não pode ser nulo.");
        atributos = Collections.unmodifiableMap(new LinkedHashMap<>(atributos));
    }

    /**
     * Valor bruto associado à chave.
     *
     * @param chave nome da chave nivelada (por exemplo {@code "UF-sigla"})
     * @return o valor, ou vazio quando a chave está ausente ou o valor é {@code null}
     * @since 29/11/2026
     */
    public Optional<Object> atributo(String chave) {
        return Optional.ofNullable(this.atributos.get(chave));
    }

    /**
     * Valor da chave como texto. Valores numéricos são convertidos para a sua representação decimal.
     *
     * @param chave nome da chave nivelada
     * @return o texto, ou vazio quando a chave está ausente ou o valor é {@code null}
     * @since 29/11/2026
     */
    public Optional<String> texto(String chave) {
        Object valor = this.atributos.get(chave);
        return valor == null ? Optional.empty() : Optional.of(String.valueOf(valor));
    }

    /**
     * Valor da chave como {@code int}.
     *
     * <p>Devolve vazio quando a chave está ausente, o valor é {@code null}, o valor não é numérico ou o
     * número não cabe em um {@code int} (caso dos identificadores longos, como os de subdistrito — use
     * {@link #longo(String)}).</p>
     *
     * @param chave nome da chave nivelada
     * @return o inteiro, ou vazio nos casos acima
     * @since 29/11/2026
     */
    public OptionalInt inteiro(String chave) {
        Object valor = this.atributos.get(chave);
        if (valor instanceof Number numero) {
            long comoLong = numero.longValue();
            if (comoLong == (int) comoLong) {
                return OptionalInt.of((int) comoLong);
            }
        }
        return OptionalInt.empty();
    }

    /**
     * Valor da chave como {@code long} — adequado a qualquer identificador numérico de Localidades.
     *
     * @param chave nome da chave nivelada
     * @return o valor como {@code long}, ou vazio quando a chave está ausente, é {@code null} ou não é
     *     numérica
     * @since 29/11/2026
     */
    public OptionalLong longo(String chave) {
        Object valor = this.atributos.get(chave);
        return valor instanceof Number numero ? OptionalLong.of(numero.longValue()) : OptionalLong.empty();
    }

    /**
     * Conjunto imutável das chaves presentes, em ordem de inserção. Inclui chaves de valor {@code null}.
     *
     * @return as chaves da projeção nivelada
     * @since 29/11/2026
     */
    public Set<String> chaves() {
        return this.atributos.keySet();
    }
}
