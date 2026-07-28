package com.calculadora.backend.operacao.basica;

import com.calculadora.backend.exception.DivisaoPorZeroException;
import com.calculadora.backend.operacao.Operacao;
import org.springframework.stereotype.Component;

@Component
public class DivisaoOperacao implements Operacao {

    @Override
    public String getCodigo() {
        return "DIVIDE";
    }

    @Override
    public double executar(double... operandos) {
        validarQuantidade(operandos, 2);
        if (operandos[1] == 0) {
            throw new DivisaoPorZeroException("Não é possível dividir por zero.");
        }
        return operandos[0] / operandos[1];
    }
}
