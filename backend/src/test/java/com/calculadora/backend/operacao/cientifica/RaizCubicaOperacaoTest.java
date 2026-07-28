package com.calculadora.backend.operacao.cientifica;

import com.calculadora.backend.exception.OperandoInvalidoException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RaizCubicaOperacaoTest {

    private final RaizCubicaOperacao operacao = new RaizCubicaOperacao();

    @Test
    void calculaRaizCubicaDeNumeroPositivo() {
        assertEquals(2.0, operacao.executar(8));
    }

    @Test
    void calculaRaizCubicaDeNumeroNegativo() {
        assertEquals(-2.0, operacao.executar(-8));
    }

    @Test
    void calculaRaizCubicaDeZero() {
        assertEquals(0.0, operacao.executar(0));
    }

    @Test
    void quantidadeDeOperandosInvalidaLancaExcecao() {
        assertThrows(OperandoInvalidoException.class, () -> operacao.executar(8, 2));
    }
}
