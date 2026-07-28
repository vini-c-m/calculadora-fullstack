package com.calculadora.backend.operacao.cientifica;

import com.calculadora.backend.operacao.Operacao;
import org.springframework.stereotype.Component;

@Component
public class ValorAbsolutoOperacao implements Operacao {

    @Override
    public String getCodigo() {
        return "ABS";
    }

    @Override
    public double executar(double... operandos) {
        validarQuantidade(operandos, 1);
        return Math.abs(operandos[0]);
    }
}
