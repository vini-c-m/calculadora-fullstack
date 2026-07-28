package com.calculadora.backend.operacao;

/**
 * Marca operações cujos operandos representam ângulos, sinalizando ao serviço
 * que a conversão DEG/RAD deve ocorrer antes de chamar {@link #executar(double...)},
 * mantendo a responsabilidade única das estratégias (que sempre recebem radianos).
 */
public interface OperacaoAngular extends Operacao {
}
