package com.calculadora.backend.operacao.logaritmica;

import com.calculadora.backend.exception.OperandoInvalidoException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LogOperacaoTest {

    private final LogOperacao operacao = new LogOperacao();

    @Test
    void calculaLogDeCem() {
        assertEquals(2.0, operacao.executar(100), 1e-9);
    }

    @Test
    void calculaLogDeDez() {
        assertEquals(1.0, operacao.executar(10), 1e-9);
    }

    @Test
    void calculaLogDeUm() {
        assertEquals(0.0, operacao.executar(1), 1e-9);
    }

    @Test
    void logDeZeroLancaExcecao() {
        assertThrows(OperandoInvalidoException.class, () -> operacao.executar(0));
    }

    @Test
    void logDeNegativoLancaExcecao() {
        assertThrows(OperandoInvalidoException.class, () -> operacao.executar(-10));
    }

    @Test
    void logDeValorMuitoPequenoPositivoEhAceito() {
        double resultado = operacao.executar(1e-300);
        assertTrue(Double.isFinite(resultado));
        assertFalse(resultado > 0);
    }

    @Test
    void logDeValorMuitoGrandeEhAceito() {
        double resultado = operacao.executar(Double.MAX_VALUE);
        assertTrue(Double.isFinite(resultado));
    }

    @Test
    void quantidadeDeOperandosInvalidaLancaExcecao() {
        assertThrows(OperandoInvalidoException.class, () -> operacao.executar(1, 2));
    }
}
