package com.calculadora.backend.operacao.cientifica;

import com.calculadora.backend.exception.OperandoInvalidoException;
import com.calculadora.backend.operacao.Operacao;
import org.springframework.stereotype.Component;

@Component
public class PotenciaOperacao implements Operacao {

    @Override
    public String getCodigo() {
        return "POWER";
    }

    @Override
    public double executar(double... operandos) {
        validarQuantidade(operandos, 2);
        double base = operandos[0];
        double expoente = operandos[1];

        if (base == 0 && expoente < 0) {
            throw new OperandoInvalidoException(
                    "Não é possível elevar zero a um expoente negativo.");
        }
        if (base < 0 && expoente != Math.floor(expoente)) {
            throw new OperandoInvalidoException(
                    "Não é possível calcular potência de base negativa com expoente fracionário.");
        }

        double resultado = Math.pow(base, expoente);
        if (Double.isInfinite(resultado)) {
            throw new OperandoInvalidoException(
                    "O resultado da potência é grande demais para ser representado.");
        }
        return resultado;
    }
}
