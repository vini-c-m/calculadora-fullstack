package com.calculadora.backend.operacao.cientifica;

import com.calculadora.backend.exception.OperandoInvalidoException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PorcentagemOperacaoTest {

    private final PorcentagemOperacao operacao = new PorcentagemOperacao();

    @Test
    void convertePercentualPositivoParaDecimal() {
        assertEquals(0.5, operacao.executar(50));
    }

    @Test
    void convertePercentualNegativoParaDecimal() {
        assertEquals(-0.2, operacao.executar(-20));
    }

    @Test
    void quantidadeDeOperandosInvalidaLancaExcecao() {
        assertThrows(OperandoInvalidoException.class, () -> operacao.executar(50, 2));
    }
}
