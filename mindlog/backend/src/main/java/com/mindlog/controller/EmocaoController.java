package com.mindlog.controller;

import com.mindlog.dto.EmocaoResponse;
import com.mindlog.model.Emocao;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

/**
 * Lista as emoções disponíveis, para o front montar os campos de seleção
 * sem repetir a lista.
 */
@RestController
@RequestMapping("/api/emocoes")
public class EmocaoController {

    @GetMapping
    public List<EmocaoResponse> listar() {
        return Arrays.stream(Emocao.values())
                .map(emocao -> new EmocaoResponse(emocao.name(), emocao.getNome()))
                .toList();
    }
}
