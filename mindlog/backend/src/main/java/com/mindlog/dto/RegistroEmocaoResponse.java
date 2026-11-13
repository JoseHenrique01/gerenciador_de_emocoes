package com.mindlog.dto;

import com.mindlog.model.Emocao;

import java.time.LocalDateTime;

public record RegistroEmocaoResponse(
        Long id,
        Emocao emocao,
        String emocaoNome,
        Integer intensidade,
        String gatilho,
        String nota,
        LocalDateTime dataHora
) {
}
