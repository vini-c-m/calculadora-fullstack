package com.calculadora.backend.operacao;

import com.calculadora.backend.exception.OperandoInvalidoException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ModoAngularTest {

    @Test
    void degConverteGrausParaRadianos() {
        assertEquals(Math.PI / 2, ModoAngular.DEG.converterParaRadianos(90), 1e-9);
    }

    @Test
    void radMantemValorSemConversao() {
        assertEquals(1.5, ModoAngular.RAD.converterParaRadianos(1.5), 1e-9);
    }

    @Test
    void fromTextoAceitaMinusculas() {
        assertEquals(ModoAngular.DEG, ModoAngular.fromTexto("deg"));
    }

    @Test
    void fromTextoNuloLancaOperandoInvalidoException() {
        assertThrows(OperandoInvalidoException.class, () -> ModoAngular.fromTexto(null));
    }

    @Test
    void fromTextoInvalidoLancaOperandoInvalidoException() {
        assertThrows(OperandoInvalidoException.class, () -> ModoAngular.fromTexto("GRAUS"));
    }
}
