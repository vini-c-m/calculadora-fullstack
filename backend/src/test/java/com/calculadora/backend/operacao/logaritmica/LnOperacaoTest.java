package com.calculadora.backend.operacao.logaritmica;

import com.calculadora.backend.exception.OperandoInvalidoException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LnOperacaoTest {

    private final LnOperacao operacao = new LnOperacao();

    @Test
    void calculaLnDeE() {
        assertEquals(1.0, operacao.executar(Math.E), 1e-9);
    }

    @Test
    void calculaLnDeUm() {
        assertEquals(0.0, operacao.executar(1), 1e-9);
    }

    @Test
    void lnDeZeroLancaExcecao() {
        assertThrows(OperandoInvalidoException.class, () -> operacao.executar(0));
    }

    @Test
    void lnDeNegativoLancaExcecao() {
        assertThrows(OperandoInvalidoException.class, () -> operacao.executar(-5));
    }

    @Test
    void lnDeValorMuitoPequenoPositivoEhAceito() {
        double resultado = operacao.executar(1e-300);
        assertTrue(Double.isFinite(resultado));
    }

    @Test
    void lnDeValorMuitoGrandeEhAceito() {
        double resultado = operacao.executar(Double.MAX_VALUE);
        assertTrue(Double.isFinite(resultado));
    }

    @Test
    void quantidadeDeOperandosInvalidaLancaExcecao() {
        assertThrows(OperandoInvalidoException.class, () -> operacao.executar(1, 2));
    }
}
