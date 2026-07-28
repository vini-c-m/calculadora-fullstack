package com.calculadora.backend.exception;

public class OperacaoNaoSuportadaException extends RuntimeException {

    public OperacaoNaoSuportadaException(String mensagem) {
        super(mensagem);
    }
}
