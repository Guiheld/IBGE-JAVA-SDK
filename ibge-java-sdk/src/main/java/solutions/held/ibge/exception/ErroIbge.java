package solutions.held.ibge.exception;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Representa um corpo de erro retornado pelas APIs do IBGE.
 *
 * <p>
 *     Quando uma requisição falha, o IBGE costuma devolver um JSON no formato
 *     {@code {"statusCode": <código>, "message": "<descrição>"}}. Este registro captura esses dois
 *     campos; respostas de erro sem JSON reconhecível preservam o texto bruto em {@link #message()}.
 *     Campos desconhecidos são ignorados, pois a API pode variar o formato sem aviso.
 * </p>
 *
 * @param statusCode código de status informado no corpo do erro, possivelmente {@code null}
 * @param message descrição do erro informada pela API, possivelmente {@code null}
 * @author Guilherme A. Held
 * @since 29/11/2026
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ErroIbge(Integer statusCode, String message) {}
