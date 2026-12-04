/**
 * Modelos da sub-API de CNAE (Classificação Nacional de Atividades Econômicas) do IBGE.
 *
 * <p>Reúne os <em>records</em> imutáveis da hierarquia de cinco níveis, cada um embutindo o seu pai:
 * {@link solutions.held.ibge.model.cnae.Secao} &rarr; {@link solutions.held.ibge.model.cnae.Divisao}
 * &rarr; {@link solutions.held.ibge.model.cnae.Grupo} &rarr;
 * {@link solutions.held.ibge.model.cnae.Classe} &rarr;
 * {@link solutions.held.ibge.model.cnae.Subclasse} (o único nível com {@code atividades}).</p>
 *
 * @author Guilherme A. Held
 * @since 04/12/2026
 */
package solutions.held.ibge.model.cnae;
