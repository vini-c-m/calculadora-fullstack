package com.calculadora.backend.operacao;

import com.calculadora.backend.exception.OperandoInvalidoException;

public interface Operacao {

    String getCodigo();

    double executar(double... operandos);

    default void validarQuantidade(double[] operandos, int esperado) {
        if (operandos.length != esperado) {
            throw new OperandoInvalidoException(
                    "A operação '" + getCodigo() + "' espera " + esperado
                            + " operando(s), recebeu " + operandos.length + ".");
        }
    }
}
