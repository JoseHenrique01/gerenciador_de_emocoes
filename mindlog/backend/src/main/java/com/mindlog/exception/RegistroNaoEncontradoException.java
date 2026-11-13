package com.mindlog.exception;

public class RegistroNaoEncontradoException extends RuntimeException {

    public RegistroNaoEncontradoException(Long id) {
        super("Registro não encontrado: " + id);
    }
}
