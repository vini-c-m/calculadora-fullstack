# Arquitetura

Este documento descreve a arquitetura da Calculadora Científica Full Stack: como as três
partes do projeto (frontend, backend e desktop) se organizam, por que foram divididas dessa
forma e como uma requisição percorre o sistema do clique do usuário até o resultado exibido na
tela.

> Para o detalhamento de cada camada, veja também [`backend.md`](backend.md),
> [`frontend.md`](frontend.md) e [`patterns.md`](patterns.md).

## Visão geral

O projeto é composto por três aplicações independentes, cada uma com sua própria
responsabilidade e seu próprio ciclo de build:

| Parte       | Tecnologia                | Responsabilidade                                                    |
| ----------- | -------------------------- | ---------------------------------------------------------------------- |
| `frontend/` | React 19 + Vite            | Interface da calculadora, captura de entrada (clique e teclado físico) |
| `backend/`  | Java 17 + Spring Boot 3.5  | Regras de cálculo, validação de operandos, parsing de expressões       |
| `desktop/`  | Electron                   | Empacota frontend + backend como um aplicativo desktop nativo         |

Essa separação existe porque o backend não tem nenhum conhecimento de UI (ele só entende
`codigo` + `operandos`), e o frontend não tem nenhuma regra matemática — ele apenas monta uma
expressão ou um código de operação e delega o cálculo via HTTP. Isso permite, por exemplo,
trocar a interface no futuro (outro frontend, um app mobile, um CLI) sem tocar em uma única
regra de negócio.

## Camadas (visão lógica)

```mermaid
flowchart TD
    UI["Frontend (React)"] -->|HTTP/JSON| CTRL["Controller"]
    CTRL --> SVC["Service"]
    SVC --> REG["Registry"]
    REG --> OP["Operações (Strategy)"]
    OP --> SVC
    SVC --> CTRL
    CTRL -->|HTTP/JSON| UI
```

- **Frontend** monta a intenção do usuário (um código de operação ou uma expressão em texto) e
  nunca calcula nada localmente além de formatação de exibição.
- **Controller** (`CalculadoraController`) é a única porta de entrada HTTP — apenas traduz
  request/response, sem lógica de negócio.
- **Service** (`CalculadoraService` e `ExpressaoParser`) orquestra a operação: resolve o modo
  angular (DEG/RAD) e, no caso de expressões, tokeniza e aplica a precedência matemática.
- **Registry** (`OperacaoRegistry`) mapeia um código textual (`"ADD"`, `"SIN"`, `"SQRT"`, ...)
  para a implementação concreta da operação.
- **Operações** (`Operacao` / `OperacaoAngular`) são classes que implementam uma única regra de
  cálculo, sem saber nada sobre HTTP, DTOs ou o restante do sistema.

Essa cadeia é o motivo pelo qual adicionar uma nova operação nunca exige alterar o Controller,
o Service ou o Registry — apenas uma nova classe é criada e anotada com `@Component` (veja
[`patterns.md`](patterns.md#registry-pattern-backend)).

## Duas rotas de cálculo

O backend expõe dois endpoints com propósitos diferentes, ambos em `CalculadoraController`:

```mermaid
flowchart LR
    subgraph "POST /api/calculadora/executar"
        A1["{ codigo, operandos, modoAngular? }"] --> A2[CalculadoraService.executar]
        A2 --> A3[OperacaoRegistry.buscar]
        A3 --> A4["Operacao.executar(...)"]
    end
    subgraph "POST /api/calculadora/calcular"
        B1["{ expressao }"] --> B2[ExpressaoParser.calcular]
        B2 --> B3["tokeniza, resolve sinal unário e %"]
        B3 --> B4["CalculadoraService.somar/subtrair/multiplicar/dividir"]
        B4 --> A2
    end
```

1. **`/executar`** — dispatch direto por código de operação. É usado pelo frontend para todas
   as operações científicas (`POWER`, `SQRT`, `CBRT`, `ABS`, `FACTORIAL`, `PERCENT`, `SIN`,
   `COS`, `TAN`, `LOG`, `LN`), que recebem um número já pronto (ou dois, no caso de potência).
2. **`/calcular`** — recebe uma expressão em texto (ex.: `"7 + 3"`) e usa `ExpressaoParser` para
   tokenizar, resolver sinal unário, resolver porcentagem contextual e aplicar precedência
   (`*`/`/` antes de `+`/`-`). Cada operação binária resolvida internamente chama o mesmo
   `CalculadoraService`, que por sua vez passa pelo `OperacaoRegistry` — ou seja, o parser não
   reimplementa soma/subtração/multiplicação/divisão, apenas orquestra a ordem em que
   `CalculadoraService` é chamado.

Essas rotas coexistem porque o `ExpressaoParser` atualmente só tokeniza os operadores infixos
`+ - * / %` — ele não interpreta sintaxe de função como `sqrt(9)`. Enquanto isso não muda,
funções científicas continuam sendo despachadas diretamente via `/executar`.

## Fluxo completo de uma operação

Exemplo: o usuário digita `7`, `+`, `3` e pressiona `=`.

```mermaid
sequenceDiagram
    participant U as Usuário
    participant T as Teclado/Botao
    participant H as useCalculadora
    participant S as calculadoraService.js
    participant C as CalculadoraController
    participant P as ExpressaoParser
    participant SV as CalculadoraService
    participant R as OperacaoRegistry
    participant O as SomaOperacao

    U->>T: clica 7, +, 3, =
    T->>H: tratarTecla(tecla)
    H->>H: monta expressao = "7 + 3"
    H->>S: calcularExpressao("7 + 3")
    S->>C: POST /api/calculadora/calcular
    C->>P: calcular("7 + 3")
    P->>P: tokeniza / resolve sinal e %
    P->>SV: somar(7, 3)
    SV->>R: buscar("ADD")
    R-->>SV: SomaOperacao
    SV->>O: executar(7, 3)
    O-->>SV: 10
    SV-->>P: 10
    P-->>C: 10.0
    C-->>S: { "resultado": 10.0 }
    S-->>H: 10
    H->>H: atualiza visor = "10"
```

Exemplo com uma função científica (`seno`), que pula o parser e vai direto ao endpoint de
dispatch:

```mermaid
sequenceDiagram
    participant U as Usuário
    participant H as useCalculadora
    participant S as calculadoraService.js
    participant C as CalculadoraController
    participant SV as CalculadoraService
    participant R as OperacaoRegistry
    participant O as SenoOperacao

    U->>H: clica "sin" com visor = 30, modoAngular = DEG
    H->>S: aplicarFuncaoTrigonometrica("SIN", 30, "DEG")
    S->>C: POST /api/calculadora/executar
    C->>SV: executar("SIN", [30], "DEG")
    SV->>R: buscar("SIN")
    R-->>SV: SenoOperacao (implementa OperacaoAngular)
    SV->>SV: converte 30° para radianos
    SV->>O: executar(0.5235...)
    O-->>SV: 0.5
    SV-->>C: 0.5
    C-->>S: { "resultado": 0.5 }
    S-->>H: 0.5
    H->>H: atualiza visor = "0.5"
```

## Composição do Electron (desktop)

O aplicativo desktop não reimplementa nada — ele apenas orquestra os dois processos que já
existem:

```mermaid
flowchart TD
    E["desktop/main.js"] --> BP["backendProcess.js<br/>spawn java -jar backend.jar"]
    E --> SS["staticServer.js<br/>serve frontend/dist na porta 5173"]
    E --> W["BrowserWindow<br/>carrega http://localhost:5173"]
    BP -.espera porta 8080 responder.-> E
```

`main.js` aguarda o backend responder na porta `8080` (via `waitForPort` em
`backendProcess.js`) e sobe um servidor HTTP estático minimalista (`staticServer.js`) para
servir o build de produção do frontend (`frontend/dist`) na porta `5173`, replicando em
produção o mesmo par de portas usado em desenvolvimento (Vite dev server + Spring Boot). Só
depois disso a janela do Electron é criada.

### Janela frameless, transparente e por modo

A `BrowserWindow` é criada com `frame: false` e `transparent: true` — não é um ajuste de CSS: é
o único jeito de conseguir cantos arredondados customizados no Windows (a opção nativa
`roundedCorners` do Electron só existe no Windows 11, e nela o raio não é configurável). O card
visível é desenhado inteiramente pelo frontend (`Home.module.css`), com uma margem transparente
ao redor reservada para a sombra (`box-shadow`) renderizar sem ser cortada pela borda real da
janela.

Cada modo (Básica/Científica) tem sua própria dimensão de janela, definida em `JANELAS` (dentro
de `desktop/main.js`). Quando o usuário troca de modo, `SeletorModo` (frontend) chama
`window.calculadoraDesktop.setModo(modo)` — exposto via `desktop/preload.js`
(`contextBridge` + `ipcRenderer`, já que `contextIsolation: true` bloqueia acesso direto do
processo de renderização ao Electron) — que dispara o canal IPC `modo-calculadora:alterar`.
`main.js` então anima os `bounds` da janela manualmente (`animarRedimensionamento`, ~200ms,
`cubic-bezier(0.4, 0, 0.2, 1)`) até o tamanho do novo modo — uma animação escrita à mão porque o
parâmetro nativo `animate` de `BrowserWindow.setSize` só tem efeito no macOS.

Sem frame nativo, a janela também perde a faixa de título — por isso o componente
`BarraJanela.jsx` (frontend) recria "arrastar para mover" via CSS (`-webkit-app-region: drag`)
e dois botões próprios: fechar usa `window.close()` (interceptado nativamente pelo Electron),
minimizar dispara o canal IPC `janela:minimizar` (também via `preload.js`).

## Princípios que guiam essas decisões

- **Baixo acoplamento** — o frontend só conhece "códigos de operação" (strings como `"SIN"`,
  `"POWER"`) e nunca a lógica matemática por trás deles; o backend não sabe nada sobre React,
  CSS Modules ou como o teclado é renderizado.
- **Alta coesão** — cada `Operacao` faz exatamente uma coisa (uma conta), cada hook do
  frontend cuida de exatamente uma responsabilidade (`useCalculadora` = estado e regras de
  transição, `useKeyboard` = mapeamento de tecla física).
- **Extensibilidade** — novas operações matemáticas não exigem alterar código existente,
  apenas adicionar uma nova classe (Open/Closed Principle — veja [`patterns.md`](patterns.md)).
- **Fonte única da verdade** — no frontend, o array `TECLAS`
  (`frontend/src/config/teclado.js`) define todas as teclas válidas; tanto o clique do mouse
  (`Teclado.jsx`) quanto o teclado físico (`useKeyboard.js`) fazem _lookup_ nesse mesmo array,
  em vez de duplicar a definição das ações.
