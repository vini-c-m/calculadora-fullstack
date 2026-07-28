package com.calculadora.backend.operacao.trigonometrica;

import com.calculadora.backend.operacao.OperacaoAngular;
import org.springframework.stereotype.Component;

@Component
public class CossenoOperacao implements OperacaoAngular {

    @Override
    public String getCodigo() {
        return "COS";
    }

    @Override
    public double executar(double... operandos) {
        validarQuantidade(operandos, 1);
        return Math.cos(operandos[0]);
    }
}
