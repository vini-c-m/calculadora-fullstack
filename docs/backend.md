# Backend

O backend é uma API REST em **Java 17 + Spring Boot 3.5**, responsável por toda a lógica de
cálculo, validação de operandos e tratamento de erros. Ele não conhece nada sobre a interface —
recebe códigos de operação e números, devolve resultados e mensagens de erro.

Pacote raiz: `com.calculadora.backend`.

```
backend/src/main/java/com/calculadora/backend/
├── BackendApplication.java        # ponto de entrada Spring Boot
├── controller/
│   └── CalculadoraController.java # endpoints HTTP
├── dto/
│   ├── OperacaoRequest.java       # entrada de /executar
│   ├── OperacaoResponse.java      # saída de ambos os endpoints
│   └── ExpressaoRequest.java      # entrada de /calcular
├── exception/
│   ├── DivisaoPorZeroException.java
│   ├── ExpressaoInvalidaException.java
│   ├── OperacaoNaoSuportadaException.java
│   ├── OperandoInvalidoException.java
│   └── GlobalExceptionHandler.java
├── operacao/
│   ├── Operacao.java              # interface Strategy
│   ├── OperacaoAngular.java       # marca operações que recebem ângulos
│   ├── OperacaoRegistry.java      # Registry: código → operação
│   ├── ModoAngular.java           # enum DEG/RAD + conversão
│   ├── basica/                    # ADD, SUBTRACT, MULTIPLY, DIVIDE
│   ├── cientifica/                # POWER, SQRT, CBRT, ABS, FACTORIAL, PERCENT
│   ├── logaritmica/                # LOG, LN
│   └── trigonometrica/             # SIN, COS, TAN
└── service/
    ├── CalculadoraService.java    # orquestra dispatch + conversão angular
    └── ExpressaoParser.java       # tokeniza e resolve expressões infixas
```

## Controller

`CalculadoraController` é a única porta de entrada HTTP, mapeada em `/api/calculadora`, com
CORS liberado para `http://localhost:5173` (o Vite dev server / o servidor estático do
Electron). Ele não contém nenhuma regra de negócio — apenas traduz o corpo da requisição para
uma chamada de serviço e devolve o resultado.

| Método | Rota                        | Corpo (JSON)                                            | Uso                                                                        |
| ------ | ---------------------------- | --------------------------------------------------------- | ----------------------------------------------------------------------------- |
| POST   | `/api/calculadora/executar`  | `{ codigo, operandos: number[], modoAngular?: string }`   | Dispatch direto de uma operação pelo código (usado por todas as funções científicas) |
| POST   | `/api/calculadora/calcular`  | `{ expressao: string }`                                    | Avalia uma expressão infixa completa (usado pelos operadores `+ − × ÷` e `%`) |

Ambos os endpoints devolvem `{ "resultado": number }` em caso de sucesso.

## Service

### `CalculadoraService`

Orquestra a execução de uma operação:

1. Busca a `Operacao` correspondente ao `codigo` no `OperacaoRegistry`.
2. Se a operação implementar `OperacaoAngular` (seno, cosseno, tangente), converte cada
   operando de grau para radiano usando `ModoAngular`, resolvido a partir do campo
   `modoAngular` da requisição (`"DEG"` ou `"RAD"`). O modo angular **nunca é armazenado como
   estado no backend** — é resolvido a cada requisição.
3. Chama `operacao.executar(valores)` e devolve o resultado.

Também expõe `somar`, `subtrair`, `multiplicar` e `dividir` como atalhos que chamam
`executar("ADD"|"SUBTRACT"|"MULTIPLY"|"DIVIDE", ...)` — são os métodos usados internamente pelo
`ExpressaoParser` para resolver uma expressão sem duplicar a lógica de cada operação.

### `ExpressaoParser`

Converte uma expressão em texto (ex.: `"200 + 10%"`) em um resultado numérico, em cinco passos
sequenciais:

1. **Tokenizar** — normaliza os símbolos Unicode (`×`, `÷`, `−`) para ASCII (`*`, `/`, `-`),
   remove espaços e separa números e operadores com a regex `\d+(\.\d+)?|[+\-*/%]`. Qualquer
   caractere que não combine com essa regex faz a expressão ser rejeitada com
   `ExpressaoInvalidaException`.
2. **Resolver sinal unário** — funde um `-` em posição unária (início da expressão ou logo
   após outro operador) com o número seguinte, permitindo números negativos em qualquer
   posição válida (`"-5 + 3"`, `"5 * -3"`) sem confundir com subtração binária.
3. **Resolver porcentagem** — segue o comportamento de calculadoras reais: depois de `+` ou
   `-`, `numero%` representa uma porcentagem do operando à esquerda (`"200 + 10%"` = `200 +
   20`); em qualquer outro contexto, `numero%` é simplesmente `numero / 100`.
4. **Validar alternância** — garante que a lista de tokens segue estritamente o padrão
   número–operador–número–operador–...–número; qualquer desvio é rejeitado.
5. **Resolver precedência** — primeiro resolve todas as multiplicações e divisões da esquerda
   para a direita (chamando `CalculadoraService.multiplicar`/`dividir`), depois resolve as
   somas e subtrações restantes (chamando `CalculadoraService.somar`/`subtrair`).

Esse desenho evita construir uma árvore de expressão completa: como só existem dois níveis de
precedência (`*`/`/` acima de `+`/`-`), dois passes sequenciais são suficientes.

> **Limitação atual:** o parser só entende os operadores infixos `+ - * / %`. Ele não
> interpreta sintaxe de função como `sqrt(9)` — por isso as funções científicas são
> despachadas diretamente pelo endpoint `/executar`, sem passar pelo parser (veja
> [`architecture.md`](architecture.md#duas-rotas-de-cálculo)).

## Registry

`OperacaoRegistry` recebe, via injeção de dependência do Spring, a lista de **todos** os beans
que implementam `Operacao` (cada operação é um `@Component`) e monta um mapa imutável
`código → operação` no momento da inicialização. Se duas operações registrarem o mesmo código,
o registry falha rápido lançando `IllegalStateException` já na inicialização da aplicação — um
código duplicado nunca passa despercebido para produção.

```java
public Operacao buscar(String codigo) {
    Operacao operacao = operacoes.get(codigo);
    if (operacao == null) {
        throw new OperacaoNaoSuportadaException("Operação não suportada: " + codigo);
    }
    return operacao;
}
```

## Operações

Cada operação implementa a interface `Operacao` (ou `OperacaoAngular`, que estende `Operacao`
e sinaliza que o(s) operando(s) representam ângulos):

```java
public interface Operacao {
    String getCodigo();
    double executar(double... operandos);

    default void validarQuantidade(double[] operandos, int esperado) { ... }
}
```

| Código      | Classe                          | Operandos |         Regra / validação específica                                            |
| ----------- | -------------------------------- | :-------: | ---------------------------------------------------------------------------------- |
| `ADD`       | `SomaOperacao`                   |     2     | —                                                                                    |
| `SUBTRACT`  | `SubtracaoOperacao`              |     2     | —                                                                                    |
| `MULTIPLY`  | `MultiplicacaoOperacao`          |     2     | —                                                                                    |
| `DIVIDE`    | `DivisaoOperacao`                |     2     | Divisor `0` lança `DivisaoPorZeroException`                                        |
| `POWER`     | `PotenciaOperacao`               |     2     | Base `0` com expoente negativo, base negativa com expoente fracionário e resultado infinito lançam `OperandoInvalidoException` |
| `SQRT`      | `RaizQuadradaOperacao`           |     1     | Operando negativo lança `OperandoInvalidoException`                                |
| `CBRT`      | `RaizCubicaOperacao`             |     1     | Aceita negativos (`Math.cbrt`)                                                     |
| `ABS`       | `ValorAbsolutoOperacao`          |     1     | —                                                                                    |
| `FACTORIAL` | `FatorialOperacao`               |     1     | Negativo, não-inteiro ou maior que `170` lançam `OperandoInvalidoException`        |
| `PERCENT`   | `PorcentagemOperacao`            |     1     | `operando / 100`                                                                    |
| `LOG`       | `LogOperacao`                    |     1     | Operando `≤ 0` lança `OperandoInvalidoException` (log na base 10)                   |
| `LN`        | `LnOperacao`                     |     1     | Operando `≤ 0` lança `OperandoInvalidoException` (log natural)                      |
| `SIN`       | `SenoOperacao` _(angular)_       |     1     | —                                                                                    |
| `COS`       | `CossenoOperacao` _(angular)_    |     1     | —                                                                                    |
| `TAN`       | `TangenteOperacao` _(angular)_   |     1     | Ângulo próximo de 90°/270° (cosseno ≈ 0) lança `OperandoInvalidoException`         |

Todas as operações também herdam a validação de quantidade de operandos
(`validarQuantidade`): chamar `SIN` com dois números, por exemplo, lança
`OperandoInvalidoException` antes mesmo de tentar calcular.

## Exceptions

Todas as exceções de negócio estendem `RuntimeException` e vivem em `exception/`:

- `DivisaoPorZeroException`
- `ExpressaoInvalidaException`
- `OperacaoNaoSuportadaException`
- `OperandoInvalidoException`

`GlobalExceptionHandler` (`@RestControllerAdvice`) centraliza a tradução dessas exceções em
respostas HTTP:

| Exceção                        | Status HTTP |                          Corpo                                    |
| -------------------------------- | :---------: | ---------------------------------------------------------------- |
| `DivisaoPorZeroException`        |     400     | `{ "erro": "<mensagem>" }`                                        |
| `ExpressaoInvalidaException`     |     400     | `{ "erro": "<mensagem>" }`                                        |
| `OperacaoNaoSuportadaException`  |     400     | `{ "erro": "<mensagem>" }`                                        |
| `OperandoInvalidoException`      |     400     | `{ "erro": "<mensagem>" }`                                        |
| `NullPointerException`           |     400     | `{ "erro": "Os campos 'codigo' e 'operandos' são obrigatórios." }` |
| Qualquer outra `Exception`       |     500     | `{ "erro": "Erro interno no servidor." }`                          |

Isso garante que nenhuma stack trace ou exceção não tratada vaze para o cliente — o frontend
sempre recebe uma mensagem de erro em português pronta para ser exibida no visor (veja
`extrairMensagemErro` em `frontend/src/services/calculadoraService.js`).

## Validações

A validação acontece em duas camadas complementares:

1. **Estrutural** — `validarQuantidade`, no método `default` da interface `Operacao`, garante
   que cada operação recebeu exatamente o número de operandos que espera.
2. **Semântica** — cada operação valida suas próprias regras de domínio (divisor zero,
   base/expoente inválidos, fatorial de negativo ou decimal, logaritmo de valor não positivo,
   tangente indefinida, modo angular ausente ou inválido).

Isso mantém a interface `Operacao` simples (dois métodos) enquanto cada implementação
permanece responsável apenas por sua própria regra — sem validações genéricas espalhadas pelo
Controller ou pelo Service.
