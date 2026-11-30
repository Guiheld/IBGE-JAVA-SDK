package solutions.held.ibge.agregados;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import solutions.held.ibge.internal.HttpTransport;
import solutions.held.ibge.model.agregados.LocalidadeAgregado;
import solutions.held.ibge.model.agregados.MetadadosAgregado;
import solutions.held.ibge.model.agregados.PeriodoAgregado;
import solutions.held.ibge.model.agregados.PesquisaAgregados;

/**
 * Sub-API de Agregados (SIDRA) do IBGE: a estrutura dos agregados estatísticos.
 *
 * <p>
 *     Cobre a camada estrutural dos agregados do IBGE ({@code /api/v3/agregados}): o catálogo de
 *     agregados agrupados por pesquisa ({@link #listarAgregados()}), os metadados de um agregado
 *     ({@link #buscarMetadados(int)} — variáveis, classificações, periodicidade e níveis territoriais),
 *     os períodos de referência ({@link #listarPeriodos(int)}) e as localidades disponíveis por nível
 *     territorial ({@link #listarLocalidades(int, String)}). A consulta dos próprios dados (a série de
 *     valores) é a etapa seguinte.
 * </p>
 *
 * <p>
 *     Peculiaridade da API de Agregados: um agregado inexistente <strong>não</strong> devolve vazio como
 *     em Localidades — o IBGE responde {@code HTTP 500} (um 500 determinístico para consultas inválidas),
 *     que a SDK propaga como {@link solutions.held.ibge.exception.IbgeServerException} após esgotar as tentativas
 *     limitadas de GET (um 500 também pode ser transitório, daí a repetição). Por isso os
 *     métodos validam localmente que o código do agregado é positivo (lançando
 *     {@link IllegalArgumentException} antes da chamada), evitando esse 500. Já um nível territorial
 *     inexistente em {@link #listarLocalidades(int, String)} devolve lista vazia, sem erro.
 * </p>
 *
 * <p>É imutável, sem estado e segura para uso concorrente. Obtenha-a por {@link
 * solutions.held.ibge.IbgeClient#agregados()}.</p>
 *
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
public final class AgregadosApi {

    private static final String CAMINHO = "/api/v3/agregados";

    private final HttpTransport transporte;
    private final String urlBase;

    /**
     * Cria a sub-API de Agregados.
     *
     * @param transporte transporte HTTP compartilhado pela SDK
     * @param urlBase endereço base do serviço do IBGE (sem barra final)
     * @since 29/11/2026
     */
    public AgregadosApi(HttpTransport transporte, String urlBase) {
        this.transporte = transporte;
        this.urlBase = urlBase;
    }

    /**
     * Lista o catálogo completo de agregados, agrupados por pesquisa.
     *
     * @return a lista imutável de pesquisas, cada uma com seus agregados
     * @since 29/11/2026
     */
    public List<PesquisaAgregados> listarAgregados() {
        return this.transporte.obterLista(this.urlBase + CAMINHO, PesquisaAgregados.class);
    }

    /**
     * Busca os metadados de um agregado: variáveis, classificações, periodicidade e níveis territoriais.
     *
     * <p>Diferentemente dos recursos de Localidades, um agregado inexistente não devolve vazio: o IBGE
     * responde {@code HTTP 500}, propagado como {@link solutions.held.ibge.exception.IbgeServerException}.
     * O {@link Optional} vazio só ocorreria para um corpo de resposta vazio.</p>
     *
     * @param agregado código numérico do agregado (por exemplo, {@code 1419})
     * @return os metadados do agregado
     * @throws IllegalArgumentException quando {@code agregado} não é positivo
     * @since 29/11/2026
     */
    public Optional<MetadadosAgregado> buscarMetadados(int agregado) {
        this.exigirAgregadoPositivo(agregado);
        return this.transporte.obterObjeto(
                this.urlBase + CAMINHO + "/" + agregado + "/metadados", MetadadosAgregado.class);
    }

    /**
     * Lista os períodos de referência disponíveis para um agregado.
     *
     * @param agregado código numérico do agregado
     * @return a lista imutável de períodos, na ordem devolvida pelo IBGE (tipicamente crescente)
     * @throws IllegalArgumentException quando {@code agregado} não é positivo
     * @since 29/11/2026
     */
    public List<PeriodoAgregado> listarPeriodos(int agregado) {
        this.exigirAgregadoPositivo(agregado);
        return this.transporte.obterLista(this.urlBase + CAMINHO + "/" + agregado + "/periodos", PeriodoAgregado.class);
    }

    /**
     * Lista as localidades disponíveis para um agregado em um dado nível territorial.
     *
     * <p>Os códigos de nível válidos para o agregado vêm de
     * {@link MetadadosAgregado#nivelTerritorial()} (por exemplo, {@code "N1"} para o Brasil, {@code "N3"}
     * para as UFs, {@code "N6"} para os municípios). Um nível inexistente devolve lista vazia, sem erro.</p>
     *
     * @param agregado código numérico do agregado
     * @param nivel código do nível territorial (por exemplo, {@code "N3"}); apenas letras e dígitos
     * @return a lista imutável de localidades do nível, vazia quando o nível não se aplica
     * @throws IllegalArgumentException quando {@code agregado} não é positivo ou {@code nivel} é em branco
     *     ou contém caracteres fora de letras e dígitos
     * @throws NullPointerException quando {@code nivel} é nulo
     * @since 29/11/2026
     */
    public List<LocalidadeAgregado> listarLocalidades(int agregado, String nivel) {
        this.exigirAgregadoPositivo(agregado);
        Objects.requireNonNull(nivel, "nivel não pode ser nulo.");
        String normalizado = nivel.strip();
        if (normalizado.isEmpty()) {
            throw new IllegalArgumentException("nivel não pode ser em branco.");
        }
        // Os códigos de nível são alfanuméricos ("N1", "N6"…); rejeitar o resto evita que uma barra ou
        // "../" no valor redirecione a requisição para outra rota.
        if (!normalizado.matches("[A-Za-z0-9]+")) {
            throw new IllegalArgumentException("nivel deve conter apenas letras e dígitos; recebido: " + nivel + ".");
        }
        return this.transporte.obterLista(
                this.urlBase + CAMINHO + "/" + agregado + "/localidades/" + normalizado, LocalidadeAgregado.class);
    }

    private void exigirAgregadoPositivo(int agregado) {
        if (agregado <= 0) {
            throw new IllegalArgumentException("O código do agregado deve ser positivo; recebido: " + agregado + ".");
        }
    }
}
