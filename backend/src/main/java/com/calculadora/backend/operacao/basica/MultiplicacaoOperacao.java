package com.calculadora.backend.operacao.basica;

import com.calculadora.backend.operacao.Operacao;
import org.springframework.stereotype.Component;

@Component
public class MultiplicacaoOperacao implements Operacao {

    @Override
    public String getCodigo() {
        return "MULTIPLY";
    }

    @Override
    public double executar(double... operandos) {
        validarQuantidade(operandos, 2);
        return operandos[0] * operandos[1];
    }
}
