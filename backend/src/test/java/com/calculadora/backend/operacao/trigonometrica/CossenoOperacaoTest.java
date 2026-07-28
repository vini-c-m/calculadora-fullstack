package com.calculadora.backend.operacao.trigonometrica;

import com.calculadora.backend.exception.OperandoInvalidoException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CossenoOperacaoTest {

    private final CossenoOperacao operacao = new CossenoOperacao();

    @Test
    void calculaCossenoDeZero() {
        assertEquals(1.0, operacao.executar(0), 1e-9);
    }

    @Test
    void calculaCossenoDeSessentaGrausEmRadianos() {
        assertEquals(0.5, operacao.executar(Math.toRadians(60)), 1e-9);
    }

    @Test
    void quantidadeDeOperandosInvalidaLancaExcecao() {
        assertThrows(OperandoInvalidoException.class, () -> operacao.executar(1, 2));
    }
}
