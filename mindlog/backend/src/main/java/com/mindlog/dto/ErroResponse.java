package com.mindlog.dto;

import java.util.Map;

/**
 * Formato padrão de erro da API. "campos" só é preenchido em erros de validação.
 */
public record ErroResponse(int status, String mensagem, Map<String, String> campos) {

    public static ErroResponse de(int status, String mensagem) {
        return new ErroResponse(status, mensagem, Map.of());
    }
}
