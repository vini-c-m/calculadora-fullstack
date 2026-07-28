package com.calculadora.backend.operacao.trigonometrica;

import com.calculadora.backend.exception.OperandoInvalidoException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TangenteOperacaoTest {

    private final TangenteOperacao operacao = new TangenteOperacao();

    @Test
    void calculaTangenteDeQuarentaECincoGrausEmRadianos() {
        assertEquals(1.0, operacao.executar(Math.toRadians(45)), 1e-9);
    }

    @Test
    void calculaTangenteDeZero() {
        assertEquals(0.0, operacao.executar(0), 1e-9);
    }

    @Test
    void tangenteDeNoventaGrausLancaExcecao() {
        assertThrows(OperandoInvalidoException.class, () -> operacao.executar(Math.toRadians(90)));
    }

    @Test
    void tangenteDeDuzentosESetentaGrausLancaExcecao() {
        assertThrows(OperandoInvalidoException.class, () -> operacao.executar(Math.toRadians(270)));
    }

    @Test
    void quantidadeDeOperandosInvalidaLancaExcecao() {
        assertThrows(OperandoInvalidoException.class, () -> operacao.executar(1, 2));
    }
}
