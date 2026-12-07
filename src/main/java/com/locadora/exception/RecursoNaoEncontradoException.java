package com.locadora.exception;

/** Lançada quando um registro não é encontrado pelo ID (vira HTTP 404). */
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String recurso, Long id) {
        super(recurso + " com ID " + id + " não encontrado(a)");
    }
}
