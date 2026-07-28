package com.calculadora.backend.operacao.cientifica;

import com.calculadora.backend.exception.OperandoInvalidoException;
import com.calculadora.backend.operacao.Operacao;
import org.springframework.stereotype.Component;

@Component
public class FatorialOperacao implements Operacao {

    private static final int LIMITE_MAXIMO = 170;

    @Override
    public String getCodigo() {
        return "FACTORIAL";
    }

    @Override
    public double executar(double... operandos) {
        validarQuantidade(operandos, 1);
        double operando = operandos[0];

        if (operando < 0) {
            throw new OperandoInvalidoException("Não é possível calcular fatorial de número negativo.");
        }
        if (operando != Math.floor(operando)) {
            throw new OperandoInvalidoException("Não é possível calcular fatorial de número decimal.");
        }
        if (operando > LIMITE_MAXIMO) {
            throw new OperandoInvalidoException(
                    "Não é possível calcular fatorial de números maiores que " + LIMITE_MAXIMO + ".");
        }

        double resultado = 1;
        for (int i = 2; i <= (int) operando; i++) {
            resultado *= i;
        }
        return resultado;
    }
}
