package com.calculadora.backend.operacao.trigonometrica;

import com.calculadora.backend.exception.OperandoInvalidoException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SenoOperacaoTest {

    private final SenoOperacao operacao = new SenoOperacao();

    @Test
    void calculaSenoDeZero() {
        assertEquals(0.0, operacao.executar(0), 1e-9);
    }

    @Test
    void calculaSenoDeNoventaGrausEmRadianos() {
        assertEquals(1.0, operacao.executar(Math.toRadians(90)), 1e-9);
    }

    @Test
    void quantidadeDeOperandosInvalidaLancaExcecao() {
        assertThrows(OperandoInvalidoException.class, () -> operacao.executar(1, 2));
    }
}
