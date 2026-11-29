package solutions.held.ibge.model.localidades;

import java.util.Optional;

/**
 * As 27 unidades da federação do Brasil, como identificadores tipados.
 *
 * <p>Complementa o modelo {@link Estado} (o eco da API) com constantes para seleção <em>type-safe</em>
 * em requisições e conversão a partir do código numérico do IBGE ou da sigla. O nome de cada constante
 * é a própria sigla da UF; o código é o código do IBGE (por exemplo, {@code 35} para {@link #SP}).</p>
 *
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public enum Uf {
    RO(11, "Rondônia", GrandeRegiao.NORTE),
    AC(12, "Acre", GrandeRegiao.NORTE),
    AM(13, "Amazonas", GrandeRegiao.NORTE),
    RR(14, "Roraima", GrandeRegiao.NORTE),
    PA(15, "Pará", GrandeRegiao.NORTE),
    AP(16, "Amapá", GrandeRegiao.NORTE),
    TO(17, "Tocantins", GrandeRegiao.NORTE),
    MA(21, "Maranhão", GrandeRegiao.NORDESTE),
    PI(22, "Piauí", GrandeRegiao.NORDESTE),
    CE(23, "Ceará", GrandeRegiao.NORDESTE),
    RN(24, "Rio Grande do Norte", GrandeRegiao.NORDESTE),
    PB(25, "Paraíba", GrandeRegiao.NORDESTE),
    PE(26, "Pernambuco", GrandeRegiao.NORDESTE),
    AL(27, "Alagoas", GrandeRegiao.NORDESTE),
    SE(28, "Sergipe", GrandeRegiao.NORDESTE),
    BA(29, "Bahia", GrandeRegiao.NORDESTE),
    MG(31, "Minas Gerais", GrandeRegiao.SUDESTE),
    ES(32, "Espírito Santo", GrandeRegiao.SUDESTE),
    RJ(33, "Rio de Janeiro", GrandeRegiao.SUDESTE),
    SP(35, "São Paulo", GrandeRegiao.SUDESTE),
    PR(41, "Paraná", GrandeRegiao.SUL),
    SC(42, "Santa Catarina", GrandeRegiao.SUL),
    RS(43, "Rio Grande do Sul", GrandeRegiao.SUL),
    MS(50, "Mato Grosso do Sul", GrandeRegiao.CENTRO_OESTE),
    MT(51, "Mato Grosso", GrandeRegiao.CENTRO_OESTE),
    GO(52, "Goiás", GrandeRegiao.CENTRO_OESTE),
    DF(53, "Distrito Federal", GrandeRegiao.CENTRO_OESTE);

    private final int codigo;
    private final String nome;
    private final GrandeRegiao regiao;

    Uf(int codigo, String nome, GrandeRegiao regiao) {
        this.codigo = codigo;
        this.nome = nome;
        this.regiao = regiao;
    }

    /**
     * Devolve o código numérico da UF no IBGE (por exemplo, {@code 35} para São Paulo).
     *
     * @return o código da UF
     * @since 29/11/2026
     */
    public int codigo() {
        return this.codigo;
    }

    /**
     * Devolve a sigla da UF (igual ao nome da constante, por exemplo {@code SP}).
     *
     * @return a sigla da UF
     * @since 29/11/2026
     */
    public String sigla() {
        return this.name();
    }

    /**
     * Devolve o nome do estado (por exemplo, {@code São Paulo}).
     *
     * @return o nome do estado
     * @since 29/11/2026
     */
    public String nome() {
        return this.nome;
    }

    /**
     * Devolve a grande região a que a UF pertence.
     *
     * @return a região da UF
     * @since 29/11/2026
     */
    public GrandeRegiao regiao() {
        return this.regiao;
    }

    /**
     * Encontra a UF pelo código numérico do IBGE.
     *
     * @param codigo código da UF
     * @return a UF correspondente, ou vazio quando o código não corresponde a nenhuma
     * @since 29/11/2026
     */
    public static Optional<Uf> fromCodigo(int codigo) {
        for (Uf uf : values()) {
            if (uf.codigo == codigo) {
                return Optional.of(uf);
            }
        }
        return Optional.empty();
    }

    /**
     * Encontra a UF pela sigla, ignorando maiúsculas/minúsculas.
     *
     * @param sigla sigla da UF (por exemplo, {@code SP}); quando {@code null}, devolve vazio
     * @return a UF correspondente, ou vazio quando a sigla não corresponde a nenhuma
     * @since 29/11/2026
     */
    public static Optional<Uf> fromSigla(String sigla) {
        if (sigla == null) {
            return Optional.empty();
        }
        String alvo = sigla.strip();
        for (Uf uf : values()) {
            if (uf.name().equalsIgnoreCase(alvo)) {
                return Optional.of(uf);
            }
        }
        return Optional.empty();
    }
}
