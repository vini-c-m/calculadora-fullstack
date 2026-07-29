# Frontend — Calculadora Científica Full Stack

Interface web da calculadora científica, em **React 19 + Vite**. Este documento cobre apenas o
frontend; para a visão completa do projeto (backend, desktop, arquitetura geral), veja o
[README principal](../README.md) e a pasta [`docs/`](../docs/).

## Objetivo

Renderizar a calculadora, capturar a entrada do usuário (clique nos botões e teclado físico) e
delegar todo o cálculo ao backend via HTTP. O frontend **não implementa nenhuma regra
matemática** — ele só monta um código de operação ou uma expressão em texto e exibe o
resultado (ou o erro) que a API devolve.

## Arquitetura utilizada

SPA em **JavaScript puro com JSX — sem TypeScript**, sem Redux, Context API ou `useReducer`:
todo o estado vive em `useState` local, dentro de um único hook (`useCalculadora`), consumido
por uma única página (`Home`). A nomenclatura de domínio (estado, funções de tratamento de
tecla) é em português, seguindo o mesmo padrão do backend; nomes genéricos de React (hooks,
props) ficam em inglês.

```mermaid
flowchart TD
    K["Teclado físico (keydown)"] --> UK[useKeyboard]
    B["Clique no Botao"] --> UC[useCalculadora.tratarTecla]
    UK --> UC
    UC -->|estado| D[Display]
    UC -->|chama quando necessário| SVC[calculadoraService.js]
    SVC -->|HTTP| API[(Backend)]
    API -->|resultado / erro| SVC
    SVC --> UC
```

Detalhamento completo (com os diagramas de sequência) em [`../docs/architecture.md`](../docs/architecture.md)
e [`../docs/frontend.md`](../docs/frontend.md).

## Organização das pastas

```
src/
├── main.jsx                    # bootstrap: monta <App /> no #root
├── App.jsx                     # apenas renderiza <Home />
├── index.css                   # reset global + import do tema
├── styles/
│   └── theme.css                # variáveis CSS (paleta, tipografia, espaçamento, glow neon)
├── config/
│   └── teclado.js               # TECLAS_BASICAS / TECLAS_CIENTIFICAS — fonte única da verdade
├── hooks/
│   ├── useCalculadora.js        # estado e regras de transição da calculadora
│   ├── useKeyboard.js           # mapeia teclado físico para as mesmas teclas
│   └── useKeyboard.test.jsx
├── components/
│   ├── Teclado.jsx              # grade básica + painel científico
│   ├── Botao.jsx                 # um botão individual
│   ├── Display.jsx               # visor (expressão + valor + erro)
│   ├── SeletorModo.jsx           # alterna entre os modos Básica/Científica
│   └── BarraJanela.jsx           # arrastar + minimizar/fechar (janela Electron frameless)
├── pages/
│   ├── Home.jsx                   # página única: liga hooks + Display + Teclado + modo
│   └── Home.test.jsx
├── services/
│   └── calculadoraService.js     # única camada que fala HTTP com o backend
└── utils/
    ├── formatoNumerico.js        # formata números em pt-BR só para exibição
    └── formatoNumerico.test.js
```

## Principais componentes

- **`Teclado`** — recebe o modo atual (`'BASICA'`/`'CIENTIFICA'`) e sempre renderiza o grid
  básico; o painel científico só aparece no modo científico. Resolve o rótulo do botão de modo
  angular dinamicamente (`DEG`/`RAD`) e repassa qual tecla foi pressionada fisicamente por
  último, para dar feedback visual também em atalhos de teclado.
- **`Botao`** — um botão controlado por props, sem estado próprio. Monta as classes CSS
  combinando `tipo`, `classeExtra` (opcional) e o estado `ativa`, e usa o rótulo como
  `aria-label` para acessibilidade.
- **`Display`** — renderiza a expressão em construção (com o último token destacado) e o valor
  principal, que pode ser o número no visor, uma mensagem de erro ou `"..."` durante o
  carregamento. Números são formatados em pt-BR (`utils/formatoNumerico.js`) só na exibição.
- **`SeletorModo`** — alterna `modoCalculadora` entre Básica e Científica; avisa o Electron
  (`window.calculadoraDesktop?.setModo(...)`) para a janela redimensionar.
- **`BarraJanela`** — arrastar para mover e botões de minimizar/fechar, já que a janela do
  Electron roda sem frame nativo.
- **`Home`** — a única página da aplicação; conecta os hooks (`useCalculadora`,
  `useKeyboard`) e o estado de modo aos componentes de apresentação.

## Gerenciamento de estado

Concentrado inteiramente no hook `useCalculadora`, que expõe:

| Estado                    | Papel                                                                    |
| -------------------------- | ---------------------------------------------------------------------------|
| `expressao`                | A expressão em construção (ex.: `"7 +"`), enviada para `/calcular`         |
| `visor`                     | O número atualmente em edição/exibição                                    |
| `erro`                      | Mensagem de erro vinda do backend, exibida no lugar do visor              |
| `carregando`                | `true` enquanto uma chamada HTTP está em andamento                        |
| `modoAngular`               | `'DEG'` ou `'RAD'`, alternado pelo botão DEG/RAD                          |
| `operacaoBinariaPendente`   | Guarda o primeiro operando da potência (`xʸ`) até o segundo ser digitado  |

A função `tratarTecla(tecla)` é um `switch` sobre `tecla.acao` que cobre edição de texto,
montagem de expressão, funções científicas unárias e a potência (a única operação binária que
não passa pelo parser de expressão). Detalhamento completo em [`../docs/frontend.md`](../docs/frontend.md#hooks).

## Comunicação com o backend

Toda chamada de rede passa por `services/calculadoraService.js`, que usa uma instância do
`axios` apontando para `http://localhost:8080`:

- `aplicarFuncaoTrigonometrica(codigo, valor, modoAngular)` — `POST /executar` com modo angular.
- `aplicarFuncaoLogaritmica(codigo, valor)` — `POST /executar` sem modo angular.
- `aplicarFuncaoCientifica(codigo, ...operandos)` — `POST /executar` genérico (raiz quadrada,
  raiz cúbica, valor absoluto, fatorial, potência).
- `calcularExpressao(expressao)` — `POST /calcular`.

Erros do Axios são convertidos para um `Error` com a mensagem vinda do backend
(`error.response.data.erro`), que é o texto exibido no `Display` quando algo falha.

## Fluxo de dados

```
Usuário (clique ou tecla física)
   ↓
useKeyboard / Botao
   ↓
useCalculadora.tratarTecla
   ↓ (quando a operação exige o backend)
calculadoraService.js  →  Backend (HTTP)
   ↓
useCalculadora atualiza visor / erro
   ↓
Display
```

## Gerenciamento do teclado

`src/config/teclado.js` é a **fonte única da verdade**: exporta `TECLAS_BASICAS` (16 teclas do
modo padrão) e `TECLAS_CIENTIFICAS` (12 funções do painel científico) como objetos
`{ rotulo, tipo, acao, classeExtra? }`, mais `TECLAS` (a concatenação dos dois, usada só por
`useKeyboard.js`). A ordem dos itens define a posição visual em cada grade CSS — novas teclas
devem ser inseridas na posição correspondente, sem reordenar as existentes.

Tanto o clique do mouse (`Teclado.jsx`, que itera os arrays) quanto o teclado físico
(`useKeyboard.js`, que faz `TECLAS.find(...)`) resolvem para os **mesmos objetos** — não há
dois formatos paralelos de "tecla" no código. `useKeyboard` mapeia dígitos, operadores, `%`,
`Enter`/`=`, `Backspace` e `Escape`/`Delete`; qualquer outra tecla física é ignorada.

## Estrutura dos componentes

Cada componente tem seu próprio arquivo `Componente.module.css` (CSS Modules), escopado
automaticamente pelo Vite — não há CSS global além do reset em `index.css` e das variáveis de
tema em `styles/theme.css`. O layout usa `height: 100dvh` e `overflow: hidden`: a interface não
tem rolagem em nenhum dos dois modos (Básica/Científica).

## Scripts disponíveis

| Script              | Comando            | Descrição                                  |
| -------------------- | -------------------- | ---------------------------------------------|
| `npm run dev`        | `vite`               | Sobe o servidor de desenvolvimento (porta 5173) |
| `npm run build`      | `vite build`         | Gera o build de produção em `dist/`          |
| `npm run preview`    | `vite preview`       | Serve o build de produção localmente         |
| `npm run lint`       | `oxlint`             | Executa o lint ([`.oxlintrc.json`](.oxlintrc.json)) |
| `npm test`           | `vitest run`         | Roda a suíte de testes uma vez               |
| `npm run test:watch` | `vitest`             | Roda a suíte de testes em modo watch         |

## Como executar isoladamente

```bash
npm install
npm run dev
```

Acesse `http://localhost:5173`. O frontend já está configurado para chamar o backend em
`http://localhost:8080` — sem o backend rodando, as operações que dependem da API (tudo, exceto
digitação e edição do visor) retornarão erro de conexão. Veja
[`../docs/development.md`](../docs/development.md) para subir o projeto completo.

## Tecnologias utilizadas

[React 19](https://react.dev/) · [Vite 8](https://vite.dev/) · JavaScript (JSX, sem TypeScript)
· CSS Modules · [Axios](https://axios-http.com/) · [Vitest](https://vitest.dev/) +
[Testing Library](https://testing-library.com/) · [Oxlint](https://oxc.rs/)

## Observações para desenvolvimento

- Não introduza TypeScript nem arquivos `.ts`/`.tsx` sem alinhar antes — é uma decisão
  deliberada do projeto, não uma lacuna (veja [`../CONTRIBUTING.md`](../CONTRIBUTING.md)).
- Novas teclas/ações passam sempre por `config/teclado.js` primeiro; evite duplicar o formato
  de tecla em outro lugar do código.
- Toda nova funcionalidade de UI com lógica (não apenas estilo) deve vir com um teste em
  `src/**/*.test.jsx` — veja [`../docs/testing.md`](../docs/testing.md).
