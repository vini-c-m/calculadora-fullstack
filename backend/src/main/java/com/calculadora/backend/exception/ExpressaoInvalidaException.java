package com.calculadora.backend.exception;

public class ExpressaoInvalidaException extends RuntimeException {

    public ExpressaoInvalidaException(String mensagem) {
        super(mensagem);
    }
}
