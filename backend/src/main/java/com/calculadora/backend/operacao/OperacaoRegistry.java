package com.calculadora.backend.operacao;

import com.calculadora.backend.exception.OperacaoNaoSuportadaException;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class OperacaoRegistry {

    private final Map<String, Operacao> operacoes;

    public OperacaoRegistry(List<Operacao> todasAsOperacoes) {
        Map<String, Operacao> mapa = new HashMap<>();
        for (Operacao operacao : todasAsOperacoes) {
            Operacao existente = mapa.putIfAbsent(operacao.getCodigo(), operacao);
            if (existente != null) {
                throw new IllegalStateException(
                        "Código de operação duplicado '" + operacao.getCodigo() + "': "
                                + existente.getClass().getSimpleName() + " e "
                                + operacao.getClass().getSimpleName());
            }
        }
        this.operacoes = Map.copyOf(mapa);
    }

    public Operacao buscar(String codigo) {
        Operacao operacao = operacoes.get(codigo);
        if (operacao == null) {
            throw new OperacaoNaoSuportadaException("Operação não suportada: " + codigo);
        }
        return operacao;
    }
}
