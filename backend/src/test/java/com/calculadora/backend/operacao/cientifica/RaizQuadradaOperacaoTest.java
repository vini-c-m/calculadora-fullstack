package com.calculadora.backend.operacao.cientifica;

import com.calculadora.backend.exception.OperandoInvalidoException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RaizQuadradaOperacaoTest {

    private final RaizQuadradaOperacao operacao = new RaizQuadradaOperacao();

    @Test
    void calculaRaizQuadradaDeNumeroPositivo() {
        assertEquals(3.0, operacao.executar(9));
    }

    @Test
    void calculaRaizQuadradaDeZero() {
        assertEquals(0.0, operacao.executar(0));
    }

    @Test
    void raizQuadradaDeNegativoLancaExcecao() {
        assertThrows(OperandoInvalidoException.class, () -> operacao.executar(-4));
    }

    @Test
    void quantidadeDeOperandosInvalidaLancaExcecao() {
        assertThrows(OperandoInvalidoException.class, () -> operacao.executar(4, 2));
    }
}
