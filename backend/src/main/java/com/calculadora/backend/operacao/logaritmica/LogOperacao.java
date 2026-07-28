package com.calculadora.backend.operacao.logaritmica;

import com.calculadora.backend.exception.OperandoInvalidoException;
import com.calculadora.backend.operacao.Operacao;
import org.springframework.stereotype.Component;

@Component
public class LogOperacao implements Operacao {

    @Override
    public String getCodigo() {
        return "LOG";
    }

    @Override
    public double executar(double... operandos) {
        validarQuantidade(operandos, 1);
        double operando = operandos[0];

        if (operando <= 0) {
            throw new OperandoInvalidoException(
                    "Não é possível calcular logaritmo de valor menor ou igual a zero.");
        }

        return Math.log10(operando);
    }
}
