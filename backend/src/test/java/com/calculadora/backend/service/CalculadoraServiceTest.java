package com.calculadora.backend.service;

import com.calculadora.backend.exception.DivisaoPorZeroException;
import com.calculadora.backend.exception.OperandoInvalidoException;
import com.calculadora.backend.operacao.OperacaoRegistry;
import com.calculadora.backend.operacao.basica.DivisaoOperacao;
import com.calculadora.backend.operacao.basica.MultiplicacaoOperacao;
import com.calculadora.backend.operacao.basica.SomaOperacao;
import com.calculadora.backend.operacao.basica.SubtracaoOperacao;
import com.calculadora.backend.operacao.trigonometrica.CossenoOperacao;
import com.calculadora.backend.operacao.trigonometrica.SenoOperacao;
import com.calculadora.backend.operacao.trigonometrica.TangenteOperacao;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CalculadoraServiceTest {

    private final CalculadoraService service = new CalculadoraService(new OperacaoRegistry(List.of(
            new SomaOperacao(), new SubtracaoOperacao(), new MultiplicacaoOperacao(), new DivisaoOperacao(),
            new SenoOperacao(), new CossenoOperacao(), new TangenteOperacao())));

    @Test
    void somaDoisNumeros() {
        assertEquals(5.0, service.somar(2, 3));
    }

    @Test
    void subtraiDoisNumeros() {
        assertEquals(6.0, service.subtrair(10, 4));
    }

    @Test
    void multiplicaDoisNumeros() {
        assertEquals(12.0, service.multiplicar(3, 4));
    }

    @Test
    void multiplicaDoisNumerosNegativos() {
        assertEquals(45.0, service.multiplicar(-5, -9));
    }

    @Test
    void divideDoisNumeros() {
        assertEquals(5.0, service.dividir(10, 2));
    }

    @Test
    void dividirPorZeroLancaExcecao() {
        assertThrows(DivisaoPorZeroException.class, () -> service.dividir(10, 0));
    }

    @Test
    void calculaSenoDeTrintaGrausEmModoDeg() {
        assertEquals(0.5, service.executar("SIN", List.of(30.0), "DEG"), 1e-9);
    }

    @Test
    void calculaCossenoDeSessentaGrausEmModoDeg() {
        assertEquals(0.5, service.executar("COS", List.of(60.0), "DEG"), 1e-9);
    }

    @Test
    void calculaTangenteDeQuarentaECincoGrausEmModoDeg() {
        assertEquals(1.0, service.executar("TAN", List.of(45.0), "DEG"), 1e-9);
    }

    @Test
    void calculaSenoDeNoventaGrausEmModoRad() {
        assertEquals(1.0, service.executar("SIN", List.of(Math.PI / 2), "RAD"), 1e-9);
    }

    @Test
    void tangenteDeNoventaGrausEmModoDegLancaExcecao() {
        assertThrows(OperandoInvalidoException.class, () -> service.executar("TAN", List.of(90.0), "DEG"));
    }

    @Test
    void operacaoAngularSemModoAngularLancaExcecao() {
        assertThrows(OperandoInvalidoException.class, () -> service.executar("SIN", List.of(30.0), null));
    }

    @Test
    void operacaoAngularComModoAngularInvalidoLancaExcecao() {
        assertThrows(OperandoInvalidoException.class, () -> service.executar("SIN", List.of(30.0), "GRAUS"));
    }

    @Test
    void operacaoNaoAngularIgnoraModoAngularAusente() {
        assertEquals(5.0, service.executar("ADD", List.of(2.0, 3.0), null));
    }
}
