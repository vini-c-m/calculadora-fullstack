package com.calculadora.backend.dto;

import java.util.List;

public record OperacaoRequest(String codigo, List<Double> operandos, String modoAngular) {
}
