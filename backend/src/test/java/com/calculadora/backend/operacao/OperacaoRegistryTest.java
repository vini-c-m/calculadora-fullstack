package com.calculadora.backend.operacao;

import com.calculadora.backend.exception.OperacaoNaoSuportadaException;
import com.calculadora.backend.operacao.basica.SomaOperacao;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OperacaoRegistryTest {

    @Test
    void buscaOperacaoPorCodigoRegistrado() {
        OperacaoRegistry registry = new OperacaoRegistry(List.of(new SomaOperacao()));

        assertEquals("ADD", registry.buscar("ADD").getCodigo());
    }

    @Test
    void buscarCodigoInexistenteLancaOperacaoNaoSuportadaException() {
        OperacaoRegistry registry = new OperacaoRegistry(List.of(new SomaOperacao()));

        assertThrows(OperacaoNaoSuportadaException.class, () -> registry.buscar("POW"));
    }

    @Test
    void codigosDuplicadosNaInicializacaoLancamIllegalStateException() {
        assertThrows(IllegalStateException.class, () -> new OperacaoRegistry(
                List.of(new SomaOperacao(), new OperacaoFalsaComCodigoAdd())));
    }

    private static class OperacaoFalsaComCodigoAdd implements Operacao {
        @Override
        public String getCodigo() {
            return "ADD";
        }

        @Override
        public double executar(double... operandos) {
            return 0;
        }
    }
}
