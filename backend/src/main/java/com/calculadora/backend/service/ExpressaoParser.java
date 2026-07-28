package com.calculadora.backend.service;

import com.calculadora.backend.exception.ExpressaoInvalidaException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class ExpressaoParser {

    private static final Logger log = LoggerFactory.getLogger(ExpressaoParser.class);

    private static final Pattern TOKEN = Pattern.compile("\\d+(\\.\\d+)?|[+\\-*/%]");

    private final CalculadoraService calculadoraService;

    public ExpressaoParser(CalculadoraService calculadoraService) {
        this.calculadoraService = calculadoraService;
    }

    public double calcular(String expressao) {
        log.info("[DEBUG-TEMP] expressao recebida: {}", expressao);
        List<String> tokens = tokenizar(expressao);
        log.info("[DEBUG-TEMP] apos tokenizar: {}", tokens);
        List<String> semSinalUnario = resolverSinalUnario(tokens);
        log.info("[DEBUG-TEMP] apos resolverSinalUnario: {}", semSinalUnario);
        List<String> semPorcentagem = resolverPorcentagem(semSinalUnario);
        log.info("[DEBUG-TEMP] apos resolverPorcentagem: {}", semPorcentagem);
        validarAlternancia(semPorcentagem);
        List<String> semMultiplicacaoDivisao = resolverMultiplicacaoDivisao(semPorcentagem);
        log.info("[DEBUG-TEMP] apos resolverMultiplicacaoDivisao: {}", semMultiplicacaoDivisao);
        return resolverSomaSubtracao(semMultiplicacaoDivisao);
    }

    private List<String> tokenizar(String expressao) {
        if (expressao == null || expressao.isBlank()) {
            throw new ExpressaoInvalidaException("A expressão não pode estar vazia.");
        }

        String normalizada = expressao
                .replace("×", "*")
                .replace("÷", "/")
                .replace("−", "-")
                .replaceAll("\\s+", "");

        List<String> tokens = new ArrayList<>();
        Matcher matcher = TOKEN.matcher(normalizada);
        int posicaoEsperada = 0;
        while (matcher.find()) {
            // Matcher.find() pula caracteres que não casam com nenhum token; comparar a
            // posição do match com a posição esperada é o que detecta caracteres inválidos.
            if (matcher.start() != posicaoEsperada) {
                throw new ExpressaoInvalidaException("Expressão inválida.");
            }
            tokens.add(matcher.group());
            posicaoEsperada = matcher.end();
        }

        if (posicaoEsperada != normalizada.length()) {
            throw new ExpressaoInvalidaException("Expressão inválida.");
        }

        return tokens;
    }

    private void validarAlternancia(List<String> tokens) {
        if (tokens.isEmpty() || tokens.size() % 2 == 0) {
            throw new ExpressaoInvalidaException("Expressão inválida.");
        }

        for (int i = 0; i < tokens.size(); i++) {
            boolean deveSerNumero = i % 2 == 0;
            if (deveSerNumero != isNumero(tokens.get(i))) {
                throw new ExpressaoInvalidaException("Expressão inválida.");
            }
        }
    }

    private boolean isNumero(String token) {
        return Character.isDigit(token.charAt(0))
                || (token.charAt(0) == '-' && token.length() > 1 && Character.isDigit(token.charAt(1)));
    }

    /**
     * Funde um "-" em posição unária (início da expressão ou logo após +, -, * ou /)
     * com o número seguinte, permitindo números negativos em qualquer posição válida
     * (ex.: "-5 + 3", "5 + -3", "5 * -3") sem afetar o "-" usado como subtração binária.
     */
    private List<String> resolverSinalUnario(List<String> tokens) {
        List<String> resultado = new ArrayList<>();
        int i = 0;
        while (i < tokens.size()) {
            String token = tokens.get(i);
            boolean posicaoUnaria = resultado.isEmpty() || isOperadorUnario(resultado.get(resultado.size() - 1));
            if (token.equals("-") && posicaoUnaria && i + 1 < tokens.size() && isNumero(tokens.get(i + 1))) {
                resultado.add("-" + tokens.get(i + 1));
                i += 2;
            } else {
                resultado.add(token);
                i++;
            }
        }
        return resultado;
    }

    private boolean isOperadorUnario(String token) {
        return token.equals("+") || token.equals("-") || token.equals("*") || token.equals("/");
    }

    /**
     * Resolve o operador de porcentagem token a token, seguindo o comportamento de
     * calculadoras reais: após "+" ou "-", numero% representa numero% do operando à
     * esquerda (ex.: "200 + 10%" = 200 + 20); em qualquer outro contexto (início da
     * expressão, após "*" ou "/"), numero% é simplesmente numero/100.
     */
    private List<String> resolverPorcentagem(List<String> tokens) {
        List<String> resultado = new ArrayList<>();

        for (String token : tokens) {
            if (!token.equals("%")) {
                resultado.add(token);
                continue;
            }

            if (resultado.isEmpty() || !isNumero(resultado.get(resultado.size() - 1))) {
                throw new ExpressaoInvalidaException("Expressão inválida.");
            }

            double numero = Double.parseDouble(resultado.remove(resultado.size() - 1));
            String operadorAnterior = resultado.isEmpty() ? null : resultado.get(resultado.size() - 1);

            double valorPercentual;
            if ("+".equals(operadorAnterior) || "-".equals(operadorAnterior)) {
                double operandoEsquerdo = Double.parseDouble(resultado.get(resultado.size() - 2));
                valorPercentual = operandoEsquerdo * numero / 100;
            } else {
                valorPercentual = numero / 100;
            }

            resultado.add(String.valueOf(valorPercentual));
        }

        return resultado;
    }

    private List<String> resolverMultiplicacaoDivisao(List<String> tokens) {
        List<String> resultado = new ArrayList<>();
        resultado.add(tokens.get(0));

        for (int i = 1; i < tokens.size(); i += 2) {
            String operador = tokens.get(i);
            double proximoNumero = Double.parseDouble(tokens.get(i + 1));

            if (operador.equals("*") || operador.equals("/")) {
                double acumulado = Double.parseDouble(resultado.remove(resultado.size() - 1));
                double parcial = operador.equals("*")
                        ? calculadoraService.multiplicar(acumulado, proximoNumero)
                        : calculadoraService.dividir(acumulado, proximoNumero);
                resultado.add(String.valueOf(parcial));
            } else {
                resultado.add(operador);
                resultado.add(String.valueOf(proximoNumero));
            }
        }

        return resultado;
    }

    private double resolverSomaSubtracao(List<String> tokens) {
        double acumulado = Double.parseDouble(tokens.get(0));

        for (int i = 1; i < tokens.size(); i += 2) {
            String operador = tokens.get(i);
            double proximoNumero = Double.parseDouble(tokens.get(i + 1));
            acumulado = operador.equals("+")
                    ? calculadoraService.somar(acumulado, proximoNumero)
                    : calculadoraService.subtrair(acumulado, proximoNumero);
        }

        return acumulado;
    }
}
