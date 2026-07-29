package com.calculadora.backend.controller;

import com.calculadora.backend.dto.ExpressaoRequest;
import com.calculadora.backend.dto.OperacaoRequest;
import com.calculadora.backend.dto.OperacaoResponse;
import com.calculadora.backend.service.CalculadoraService;
import com.calculadora.backend.service.ExpressaoParser;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/calculadora")
@CrossOrigin(origins = "http://localhost:5173")
public class CalculadoraController {

    private final CalculadoraService calculadoraService;
    private final ExpressaoParser expressaoParser;

    public CalculadoraController(CalculadoraService calculadoraService, ExpressaoParser expressaoParser) {
        this.calculadoraService = calculadoraService;
        this.expressaoParser = expressaoParser;
    }

    @PostMapping("/executar")
    public OperacaoResponse executar(@RequestBody OperacaoRequest request) {
        double resultado = calculadoraService.executar(request.codigo(), request.operandos(), request.modoAngular());
        return new OperacaoResponse(resultado);
    }

    @PostMapping("/calcular")
    public OperacaoResponse calcular(@RequestBody ExpressaoRequest request) {
        double resultado = expressaoParser.calcular(request.expressao());
        return new OperacaoResponse(resultado);
    }
}
