package solutions.held.ibge.suporte;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * Marca um teste de integração que consulta os endpoints <strong>reais</strong> do IBGE.
 *
 * <p>Combina a tag {@code "ao-vivo"} — para o CI poder incluir ou excluir a suíte com
 * {@code -Dgroups=ao-vivo} / {@code -DexcludedGroups=ao-vivo} — com a {@link IbgeDisponivelCondition},
 * que faz um <em>health-check</em> e <strong>pula</strong> (não falha) o teste quando o serviço do
 * IBGE está fora do ar.</p>
 *
 * @author Guilherme A. Held
 * @since 28/11/2026
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Tag("ao-vivo")
@ExtendWith(IbgeDisponivelCondition.class)
public @interface RequerIbge {}
