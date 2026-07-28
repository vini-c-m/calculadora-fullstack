package com.calculadora.backend.operacao.cientifica;

import com.calculadora.backend.exception.OperandoInvalidoException;
import com.calculadora.backend.operacao.Operacao;
import org.springframework.stereotype.Component;

@Component
public class RaizQuadradaOperacao implements Operacao {

    @Override
    public String getCodigo() {
        return "SQRT";
    }

    @Override
    public double executar(double... operandos) {
        validarQuantidade(operandos, 1);
        double operando = operandos[0];
        if (operando < 0) {
            throw new OperandoInvalidoException("Não é possível calcular raiz quadrada de número negativo.");
        }
        return Math.sqrt(operando);
    }
}
