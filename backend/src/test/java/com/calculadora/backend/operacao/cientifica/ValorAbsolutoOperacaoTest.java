package com.calculadora.backend.operacao.cientifica;

import com.calculadora.backend.exception.OperandoInvalidoException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValorAbsolutoOperacaoTest {

    private final ValorAbsolutoOperacao operacao = new ValorAbsolutoOperacao();

    @Test
    void mantemValorPositivo() {
        assertEquals(5.0, operacao.executar(5));
    }

    @Test
    void converteNegativoParaPositivo() {
        assertEquals(5.0, operacao.executar(-5));
    }

    @Test
    void mantemZero() {
        assertEquals(0.0, operacao.executar(0));
    }

    @Test
    void quantidadeDeOperandosInvalidaLancaExcecao() {
        assertThrows(OperandoInvalidoException.class, () -> operacao.executar(5, 2));
    }
}
