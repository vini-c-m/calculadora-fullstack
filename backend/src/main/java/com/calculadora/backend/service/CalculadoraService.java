package com.calculadora.backend.service;

import com.calculadora.backend.operacao.ModoAngular;
import com.calculadora.backend.operacao.Operacao;
import com.calculadora.backend.operacao.OperacaoAngular;
import com.calculadora.backend.operacao.OperacaoRegistry;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CalculadoraService {

    private final OperacaoRegistry operacaoRegistry;

    public CalculadoraService(OperacaoRegistry operacaoRegistry) {
        this.operacaoRegistry = operacaoRegistry;
    }

    public double executar(String codigo, List<Double> operandos) {
        return executar(codigo, operandos, null);
    }

    public double executar(String codigo, List<Double> operandos, String modoAngular) {
        Operacao operacao = operacaoRegistry.buscar(codigo);
        double[] valores = new double[operandos.size()];
        for (int i = 0; i < operandos.size(); i++) {
            valores[i] = operandos.get(i);
        }

        if (operacao instanceof OperacaoAngular) {
            ModoAngular modo = ModoAngular.fromTexto(modoAngular);
            for (int i = 0; i < valores.length; i++) {
                valores[i] = modo.converterParaRadianos(valores[i]);
            }
        }

        return operacao.executar(valores);
    }

    public double somar(double numeroA, double numeroB) {
        return executar("ADD", List.of(numeroA, numeroB));
    }

    public double subtrair(double numeroA, double numeroB) {
        return executar("SUBTRACT", List.of(numeroA, numeroB));
    }

    public double multiplicar(double numeroA, double numeroB) {
        return executar("MULTIPLY", List.of(numeroA, numeroB));
    }

    public double dividir(double numeroA, double numeroB) {
        return executar("DIVIDE", List.of(numeroA, numeroB));
    }
}
