package com.calculadora.backend.exception;

public class OperandoInvalidoException extends RuntimeException {

    public OperandoInvalidoException(String mensagem) {
        super(mensagem);
    }
}
