package com.calculadora.backend.operacao.trigonometrica;

import com.calculadora.backend.exception.OperandoInvalidoException;
import com.calculadora.backend.operacao.OperacaoAngular;
import org.springframework.stereotype.Component;

@Component
public class TangenteOperacao implements OperacaoAngular {

    private static final double TOLERANCIA_COSSENO_ZERO = 1e-10;

    @Override
    public String getCodigo() {
        return "TAN";
    }

    @Override
    public double executar(double... operandos) {
        validarQuantidade(operandos, 1);
        double anguloEmRadianos = operandos[0];

        if (Math.abs(Math.cos(anguloEmRadianos)) < TOLERANCIA_COSSENO_ZERO) {
            throw new OperandoInvalidoException(
                    "A tangente não é definida para este ângulo.");
        }

        return Math.tan(anguloEmRadianos);
    }
}
