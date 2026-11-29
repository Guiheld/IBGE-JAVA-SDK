package solutions.held.ibge.model.localidades;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Município, conforme a API de Localidades do IBGE.
 *
 * <p>É o eco fiel do recurso {@code /localidades/municipios}. O município traz, aninhadas e em
 * paralelo, as <strong>duas</strong> hierarquias regionais do IBGE: a divisão territorial clássica, via
 * {@link #microrregiao()} (→ mesorregião → UF → região), e a divisão regional de 2017, via
 * {@link #regiaoImediata()} (→ região intermediária → UF → região). A chave JSON desta última é
 * {@code regiao-imediata} (com hífen).</p>
 *
 * @param id código numérico do município no IBGE (por exemplo, {@code 3550308} para São Paulo)
 * @param nome nome do município
 * @param microrregiao microrregião a que o município pertence (divisão territorial clássica)
 * @param regiaoImediata região imediata a que o município pertence (divisão regional de 2017)
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public record Municipio(
        Long id,
        String nome,
        Microrregiao microrregiao,
        @JsonProperty("regiao-imediata") RegiaoImediata regiaoImediata) {}
