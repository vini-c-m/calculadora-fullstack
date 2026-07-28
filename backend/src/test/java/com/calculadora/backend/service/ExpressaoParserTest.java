package com.calculadora.backend.service;

import com.calculadora.backend.exception.DivisaoPorZeroException;
import com.calculadora.backend.exception.ExpressaoInvalidaException;
import com.calculadora.backend.operacao.OperacaoRegistry;
import com.calculadora.backend.operacao.basica.DivisaoOperacao;
import com.calculadora.backend.operacao.basica.MultiplicacaoOperacao;
import com.calculadora.backend.operacao.basica.SomaOperacao;
import com.calculadora.backend.operacao.basica.SubtracaoOperacao;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ExpressaoParserTest {

    private final CalculadoraService calculadoraService = new CalculadoraService(new OperacaoRegistry(List.of(
            new SomaOperacao(), new SubtracaoOperacao(), new MultiplicacaoOperacao(), new DivisaoOperacao())));

    private final ExpressaoParser parser = new ExpressaoParser(calculadoraService);

    @Test
    void percentualIsoladoDividePor100() {
        assertEquals(0.5, parser.calcular("50%"));
    }

    @Test
    void percentualAposSomaUsaOperandoEsquerdoComoBase() {
        assertEquals(220.0, parser.calcular("200 + 10%"));
    }

    @Test
    void percentualAposSubtracaoUsaOperandoEsquerdoComoBase() {
        assertEquals(80.0, parser.calcular("100 - 20%"));
    }

    @Test
    void percentualAposMultiplicacaoConverteParaDecimal() {
        assertEquals(5.0, parser.calcular("50 * 10%"));
    }

    @Test
    void percentualAposDivisaoConverteParaDecimal() {
        assertEquals(1000.0, parser.calcular("100 / 10%"));
    }

    @Test
    void percentualComSimbolosUnicodeDeOperadores() {
        assertEquals(220.0, parser.calcular("200 + 10%"));
        assertEquals(80.0, parser.calcular("100 − 20%"));
        assertEquals(5.0, parser.calcular("50 × 10%"));
        assertEquals(1000.0, parser.calcular("100 ÷ 10%"));
    }

    @Test
    void percentualSemNumeroAntesLancaExcecao() {
        assertThrows(ExpressaoInvalidaException.class, () -> parser.calcular("%5"));
        assertThrows(ExpressaoInvalidaException.class, () -> parser.calcular("+ %"));
    }

    @Test
    void divisaoPorZeroContinuaLancandoExcecao() {
        assertThrows(DivisaoPorZeroException.class, () -> parser.calcular("10 / 0"));
    }

    @Test
    void expressoesAntigasContinuamFuncionando() {
        assertEquals(4.0, parser.calcular("2 + 2"));
        assertEquals(6.0, parser.calcular("2 + 2 * 2"));
        assertEquals(1.0, parser.calcular("10 - 3 - 3 - 3"));
        assertEquals(-6.0, parser.calcular("2 * 3 - 12"));
    }

    @Test
    void expressaoVaziaLancaExcecao() {
        assertThrows(ExpressaoInvalidaException.class, () -> parser.calcular(""));
        assertThrows(ExpressaoInvalidaException.class, () -> parser.calcular(null));
    }

    @Test
    void expressaoComCaracterInvalidoLancaExcecao() {
        assertThrows(ExpressaoInvalidaException.class, () -> parser.calcular("2 + a"));
    }

    @Test
    void sinalNegativoNoInicioDaExpressao() {
        assertEquals(-2.0, parser.calcular("-5 + 3"));
    }

    @Test
    void sinalNegativoAposOperadores() {
        assertEquals(2.0, parser.calcular("5 + -3"));
        assertEquals(8.0, parser.calcular("5 - -3"));
        assertEquals(-15.0, parser.calcular("5 * -3"));
        assertEquals(-5.0, parser.calcular("10 / -2"));
    }

    @Test
    void sinalNegativoComPorcentagem() {
        assertEquals(-0.5, parser.calcular("-50%"));
        assertEquals(180.0, parser.calcular("200 + -10%"));
    }

    @Test
    void sinalNegativoComSimbolosUnicode() {
        assertEquals(-15.0, parser.calcular("5 × -3"));
        assertEquals(-5.0, parser.calcular("5 ÷ -1"));
        assertEquals(8.0, parser.calcular("5 − -3"));
    }

    @Test
    void precedenciaMatematicaComSinalUnario() {
        assertEquals(6.0, parser.calcular("12 + -3 × 2"));
        assertEquals(6.0, parser.calcular("-2 × -3"));
    }

    @Test
    void duploOperadorSemNumeroContinuaInvalido() {
        assertThrows(ExpressaoInvalidaException.class, () -> parser.calcular("5 * -"));
    }

    @Test
    void divisaoPorNegativoZeroContinuaLancandoExcecao() {
        assertThrows(DivisaoPorZeroException.class, () -> parser.calcular("10 / -0"));
    }

    @Test
    void precedenciaMatematicaExemploDoEnunciado() {
        assertEquals(14.0, parser.calcular("2 + 3 * 4"));
    }

    @Test
    void multiplicacaoDeDoisNegativosExemploDoEnunciado() {
        assertEquals(45.0, parser.calcular("-5 * -9"));
    }
}
