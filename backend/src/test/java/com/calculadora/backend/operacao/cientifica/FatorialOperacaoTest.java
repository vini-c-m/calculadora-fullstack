package com.calculadora.backend.operacao.cientifica;

import com.calculadora.backend.exception.OperandoInvalidoException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FatorialOperacaoTest {

    private final FatorialOperacao operacao = new FatorialOperacao();

    @Test
    void fatorialDeZeroEUm() {
        assertEquals(1.0, operacao.executar(0));
    }

    @Test
    void fatorialDeNumeroPositivo() {
        assertEquals(120.0, operacao.executar(5));
    }

    @Test
    void fatorialNoLimiteMaximoEhCalculado() {
        double resultado = operacao.executar(170);
        assertTrue(Double.isFinite(resultado));
        assertTrue(resultado > 0);
    }

    @Test
    void fatorialAcimaDoLimiteLancaExcecao() {
        assertThrows(OperandoInvalidoException.class, () -> operacao.executar(171));
    }

    @Test
    void fatorialDeNegativoLancaExcecao() {
        assertThrows(OperandoInvalidoException.class, () -> operacao.executar(-5));
    }

    @Test
    void fatorialDeDecimalLancaExcecao() {
        assertThrows(OperandoInvalidoException.class, () -> operacao.executar(4.5));
    }

    @Test
    void quantidadeDeOperandosInvalidaLancaExcecao() {
        assertThrows(OperandoInvalidoException.class, () -> operacao.executar(5, 2));
    }
}
