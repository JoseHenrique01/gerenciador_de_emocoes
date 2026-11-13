package com.mindlog.controller;

import com.mindlog.dto.RegistroEmocaoRequest;
import com.mindlog.dto.RegistroEmocaoResponse;
import com.mindlog.dto.ResumoResponse;
import com.mindlog.model.Emocao;
import com.mindlog.service.RegistroEmocaoService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/registros")
@Validated
public class RegistroEmocaoController {

    private final RegistroEmocaoService service;

    public RegistroEmocaoController(RegistroEmocaoService service) {
        this.service = service;
    }

    @GetMapping
    public List<RegistroEmocaoResponse> listar(
            @RequestParam(required = false) Emocao emocao,
            @RequestParam(required = false) @Positive Integer dias) {
        return service.listar(emocao, dias);
    }

    @GetMapping("/resumo")
    public ResumoResponse resumir(@RequestParam(required = false) @Positive Integer dias) {
        return service.resumir(dias);
    }

    @GetMapping("/{id}")
    public RegistroEmocaoResponse buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RegistroEmocaoResponse criar(@Valid @RequestBody RegistroEmocaoRequest request) {
        return service.criar(request);
    }

    @PutMapping("/{id}")
    public RegistroEmocaoResponse atualizar(@PathVariable Long id,
                                            @Valid @RequestBody RegistroEmocaoRequest request) {
        return service.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        service.excluir(id);
    }
}
