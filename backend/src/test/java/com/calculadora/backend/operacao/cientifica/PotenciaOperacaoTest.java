package com.calculadora.backend.operacao.cientifica;

import com.calculadora.backend.exception.OperandoInvalidoException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PotenciaOperacaoTest {

    private final PotenciaOperacao operacao = new PotenciaOperacao();

    @Test
    void calculaPotenciaComExpoentePositivo() {
        assertEquals(1024.0, operacao.executar(2, 10));
    }

    @Test
    void calculaPotenciaComExpoenteNegativo() {
        assertEquals(0.5, operacao.executar(2, -1));
    }

    @Test
    void calculaPotenciaComExpoenteZero() {
        assertEquals(1.0, operacao.executar(5, 0));
    }

    @Test
    void baseZeroComExpoenteNegativoLancaExcecao() {
        assertThrows(OperandoInvalidoException.class, () -> operacao.executar(0, -2));
    }

    @Test
    void baseNegativaComExpoenteFracionarioLancaExcecao() {
        assertThrows(OperandoInvalidoException.class, () -> operacao.executar(-4, 0.5));
    }

    @Test
    void baseNegativaComExpoenteInteiroFunciona() {
        assertEquals(16.0, operacao.executar(-2, 4));
    }

    @Test
    void resultadoInfinitoLancaExcecao() {
        assertThrows(OperandoInvalidoException.class, () -> operacao.executar(10, 1000));
    }

    @Test
    void quantidadeDeOperandosInvalidaLancaExcecao() {
        assertThrows(OperandoInvalidoException.class, () -> operacao.executar(2));
    }
}
