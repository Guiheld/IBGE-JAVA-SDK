package solutions.held.ibge.suporte;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Declara quais {@link RotaIbge rotas} da API do IBGE um teste cobre.
 *
 * <p>Serve de base para o meta-teste de completude de cobertura de rotas, que passa a valer quando
 * houver rotas catalogadas.</p>
 *
 * @author Guilherme A. Held
 * @since 28/11/2026
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface CobreRota {

    /**
     * As rotas cobertas pelo teste anotado.
     *
     * @return uma ou mais rotas do catálogo
     */
    RotaIbge[] value();
}
