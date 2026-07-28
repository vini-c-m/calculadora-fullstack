package com.calculadora.backend.operacao.cientifica;

import com.calculadora.backend.operacao.Operacao;
import org.springframework.stereotype.Component;

@Component
public class RaizCubicaOperacao implements Operacao {

    @Override
    public String getCodigo() {
        return "CBRT";
    }

    @Override
    public double executar(double... operandos) {
        validarQuantidade(operandos, 1);
        return Math.cbrt(operandos[0]);
    }
}
