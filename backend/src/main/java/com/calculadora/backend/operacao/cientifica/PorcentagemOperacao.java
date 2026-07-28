package com.calculadora.backend.operacao.cientifica;

import com.calculadora.backend.operacao.Operacao;
import org.springframework.stereotype.Component;

@Component
public class PorcentagemOperacao implements Operacao {

    @Override
    public String getCodigo() {
        return "PERCENT";
    }

    @Override
    public double executar(double... operandos) {
        validarQuantidade(operandos, 1);
        return operandos[0] / 100;
    }
}
