package com.calculadora.backend.exception;

public class DivisaoPorZeroException extends RuntimeException {

    public DivisaoPorZeroException(String mensagem) {
        super(mensagem);
    }
}
