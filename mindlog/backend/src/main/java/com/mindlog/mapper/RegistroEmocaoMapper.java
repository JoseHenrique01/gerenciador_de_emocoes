package com.mindlog.mapper;

import com.mindlog.dto.RegistroEmocaoRequest;
import com.mindlog.dto.RegistroEmocaoResponse;
import com.mindlog.model.RegistroEmocao;
import org.springframework.stereotype.Component;

@Component
public class RegistroEmocaoMapper {

    public RegistroEmocao paraEntidade(RegistroEmocaoRequest request) {
        return new RegistroEmocao(
                request.emocao(),
                request.intensidade(),
                textoOuNulo(request.gatilho()),
                textoOuNulo(request.nota())
        );
    }

    public void atualizarEntidade(RegistroEmocao registro, RegistroEmocaoRequest request) {
        registro.atualizar(
                request.emocao(),
                request.intensidade(),
                textoOuNulo(request.gatilho()),
                textoOuNulo(request.nota())
        );
    }

    public RegistroEmocaoResponse paraResponse(RegistroEmocao registro) {
        return new RegistroEmocaoResponse(
                registro.getId(),
                registro.getEmocao(),
                registro.getEmocao().getNome(),
                registro.getIntensidade(),
                registro.getGatilho(),
                registro.getNota(),
                registro.getDataHora()
        );
    }

    // Texto vazio ou só com espaços é salvo como null
    private String textoOuNulo(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        return texto.trim();
    }
}
