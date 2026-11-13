package com.mindlog.dto;

import com.mindlog.model.Emocao;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegistroEmocaoRequest(

        @NotNull(message = "A emoção é obrigatória")
        Emocao emocao,

        @NotNull(message = "A intensidade é obrigatória")
        @Min(value = 1, message = "A intensidade mínima é 1")
        @Max(value = 5, message = "A intensidade máxima é 5")
        Integer intensidade,

        @Size(max = 100, message = "O gatilho deve ter no máximo 100 caracteres")
        String gatilho,

        @Size(max = 500, message = "A nota deve ter no máximo 500 caracteres")
        String nota
) {
}
