package solutions.held.ibge.model.localidades;

import java.util.Optional;

/**
 * As cinco grandes regiões (macrorregiões) do Brasil, como identificadores tipados.
 *
 * <p>Complementa o modelo {@link Regiao} (o eco da API) com constantes para seleção <em>type-safe</em>
 * em requisições e conversão a partir do código numérico ou da sigla do IBGE. É o enum que o plano
 * chama de &quot;Região (5)&quot;, renomeado para não colidir com o record {@link Regiao}.</p>
 *
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public enum GrandeRegiao {

    /** Região Norte (código 1, sigla {@code N}). */
    NORTE(1, "N", "Norte"),

    /** Região Nordeste (código 2, sigla {@code NE}). */
    NORDESTE(2, "NE", "Nordeste"),

    /** Região Sudeste (código 3, sigla {@code SE}). */
    SUDESTE(3, "SE", "Sudeste"),

    /** Região Sul (código 4, sigla {@code S}). */
    SUL(4, "S", "Sul"),

    /** Região Centro-Oeste (código 5, sigla {@code CO}). */
    CENTRO_OESTE(5, "CO", "Centro-Oeste");

    private final int codigo;
    private final String sigla;
    private final String nome;

    GrandeRegiao(int codigo, String sigla, String nome) {
        this.codigo = codigo;
        this.sigla = sigla;
        this.nome = nome;
    }

    /**
     * Devolve o código numérico da região no IBGE (de 1 a 5).
     *
     * @return o código da região
     * @since 29/11/2026
     */
    public int codigo() {
        return this.codigo;
    }

    /**
     * Devolve a sigla da região (por exemplo, {@code SE}).
     *
     * @return a sigla da região
     * @since 29/11/2026
     */
    public String sigla() {
        return this.sigla;
    }

    /**
     * Devolve o nome da região (por exemplo, {@code Sudeste}).
     *
     * @return o nome da região
     * @since 29/11/2026
     */
    public String nome() {
        return this.nome;
    }

    /**
     * Encontra a região pelo código numérico do IBGE.
     *
     * @param codigo código da região (de 1 a 5)
     * @return a região correspondente, ou vazio quando o código não corresponde a nenhuma
     * @since 29/11/2026
     */
    public static Optional<GrandeRegiao> fromCodigo(int codigo) {
        for (GrandeRegiao regiao : values()) {
            if (regiao.codigo == codigo) {
                return Optional.of(regiao);
            }
        }
        return Optional.empty();
    }

    /**
     * Encontra a região pela sigla, ignorando maiúsculas/minúsculas.
     *
     * @param sigla sigla da região (por exemplo, {@code SE}); quando {@code null}, devolve vazio
     * @return a região correspondente, ou vazio quando a sigla não corresponde a nenhuma
     * @since 29/11/2026
     */
    public static Optional<GrandeRegiao> fromSigla(String sigla) {
        if (sigla == null) {
            return Optional.empty();
        }
        String alvo = sigla.strip();
        for (GrandeRegiao regiao : values()) {
            if (regiao.sigla.equalsIgnoreCase(alvo)) {
                return Optional.of(regiao);
            }
        }
        return Optional.empty();
    }
}
