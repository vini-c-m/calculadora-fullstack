package com.calculadora.backend.operacao.trigonometrica;

import com.calculadora.backend.operacao.OperacaoAngular;
import org.springframework.stereotype.Component;

@Component
public class SenoOperacao implements OperacaoAngular {

    @Override
    public String getCodigo() {
        return "SIN";
    }

    @Override
    public double executar(double... operandos) {
        validarQuantidade(operandos, 1);
        return Math.sin(operandos[0]);
    }
}
