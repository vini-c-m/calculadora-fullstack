package com.calculadora.backend.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DivisaoPorZeroException.class)
    public ResponseEntity<Map<String, Object>> tratarDivisaoPorZero(DivisaoPorZeroException excecao) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("erro", excecao.getMessage()));
    }

    @ExceptionHandler(ExpressaoInvalidaException.class)
    public ResponseEntity<Map<String, Object>> tratarExpressaoInvalida(ExpressaoInvalidaException excecao) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("erro", excecao.getMessage()));
    }

    @ExceptionHandler(OperacaoNaoSuportadaException.class)
    public ResponseEntity<Map<String, Object>> tratarOperacaoNaoSuportada(OperacaoNaoSuportadaException excecao) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("erro", excecao.getMessage()));
    }

    @ExceptionHandler(OperandoInvalidoException.class)
    public ResponseEntity<Map<String, Object>> tratarOperandoInvalido(OperandoInvalidoException excecao) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("erro", excecao.getMessage()));
    }

    @ExceptionHandler(NullPointerException.class)
    public ResponseEntity<Map<String, Object>> tratarCamposObrigatoriosAusentes(NullPointerException excecao) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("erro", "Os campos 'codigo' e 'operandos' são obrigatórios."));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> tratarErroGenerico(Exception excecao) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("erro", "Erro interno no servidor."));
    }
}
