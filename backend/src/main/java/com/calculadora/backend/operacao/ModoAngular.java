package com.calculadora.backend.operacao;

import com.calculadora.backend.exception.OperandoInvalidoException;

public enum ModoAngular {

    DEG {
        @Override
        public double converterParaRadianos(double valor) {
            return Math.toRadians(valor);
        }
    },
    RAD {
        @Override
        public double converterParaRadianos(double valor) {
            return valor;
        }
    };

    public abstract double converterParaRadianos(double valor);

    public static ModoAngular fromTexto(String texto) {
        if (texto == null) {
            throw new OperandoInvalidoException(
                    "O modo angular é obrigatório para esta operação. Utilize DEG ou RAD.");
        }
        try {
            return ModoAngular.valueOf(texto.trim().toUpperCase());
        } catch (IllegalArgumentException excecao) {
            throw new OperandoInvalidoException(
                    "Modo angular inválido: '" + texto + "'. Utilize DEG ou RAD.");
        }
    }
}
