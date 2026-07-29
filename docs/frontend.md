# Frontend

O frontend é uma SPA em **React 19 + Vite**, escrita em **JavaScript puro com JSX (sem
TypeScript)**. Toda a nomenclatura de domínio (estado, funções de tratamento de tecla,
variáveis) é em português, seguindo o mesmo padrão do backend; nomes genéricos de React (hooks,
props) ficam em inglês.

```
frontend/src/
├── main.jsx                    # bootstrap: monta <App /> no #root
├── App.jsx                     # apenas renderiza <Home />
├── index.css                   # reset global + import do tema
├── styles/
│   └── theme.css                # variáveis CSS (paleta, tipografia, espaçamento, glow neon)
├── config/
│   └── teclado.js               # TECLAS_BASICAS / TECLAS_CIENTIFICAS — fonte única da verdade
├── hooks/
│   ├── useCalculadora.js        # estado e regras de transição da calculadora
│   └── useKeyboard.js           # mapeia teclado físico para as mesmas teclas
├── components/
│   ├── Teclado.jsx              # grade de botões (básica + painel científico)
│   ├── Botao.jsx                 # um botão individual
│   ├── Display.jsx               # visor (expressão + valor + erro)
│   ├── SeletorModo.jsx           # alterna entre os modos Básica/Científica
│   └── BarraJanela.jsx           # arrastar + minimizar/fechar (janela Electron frameless)
├── pages/
│   └── Home.jsx                  # página única: liga hooks + Display + Teclado + modo
├── services/
│   └── calculadoraService.js     # única camada que fala HTTP com o backend
└── utils/
    └── formatoNumerico.js        # formata números em pt-BR só para exibição
```

## Fluxo de dados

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

Não existe Redux, Context API nem `useReducer`: todo o estado vive em `useState` local, dentro
do hook `useCalculadora`, consumido por uma única página (`Home.jsx`). Essa simplicidade é
intencional — o estado é pequeno e usado por uma única árvore de componentes.

## `config/teclado.js` — fonte única da verdade

O arquivo exporta dois arrays de objetos simples: `TECLAS_BASICAS` (as 16 teclas do modo
padrão — dígitos, operadores, `AC`, `+/-`, `%`, `=`) e `TECLAS_CIENTIFICAS` (as 12 funções do
painel científico — `xʸ`, raízes, `n!`, `|x|`, log/ln, trigonométricas, `DEG`/`RAD`, `⌫`). Um
terceiro export, `TECLAS`, é só a concatenação dos dois (`[...TECLAS_BASICAS,
...TECLAS_CIENTIFICAS]`), mantido para `useKeyboard.js` continuar fazendo `.find(...)` num único
array, sem se importar com modo:

```js
{ rotulo: '7', tipo: 'numero', acao: 'digito' }
{ rotulo: '÷', tipo: 'operador', acao: 'dividir' }
{ rotulo: 'sin', tipo: 'funcao', acao: 'seno' }
{ rotulo: 'DEG', tipo: 'funcao', acao: 'alternarModoAngular', classeExtra: 'modoAngular' }
```

- `rotulo` — o texto exibido no botão (e usado como `aria-label`).
- `tipo` — categoria visual (`numero`, `operador`, `funcao`, `igual`), usada pelo CSS Module
  para aplicar o estilo (incluindo o glow roxo/dourado da identidade neon).
- `acao` — o identificador processado pelo `switch` em `useCalculadora.tratarTecla`.
- `classeExtra` (opcional) — classe adicional para casos especiais (o indicador DEG/RAD, o
  botão `0` alongado).

`Teclado.jsx` sempre renderiza o grid básico (4 colunas × 5 linhas) e só renderiza o painel
científico (3 colunas × 4 linhas, à esquerda do grid básico) quando o modo atual é
`'CIENTIFICA'` — ver [`SeletorModo` e o estado `modoCalculadora`](#componentes) abaixo.

Tanto o clique do mouse (`Teclado.jsx`, que itera os arrays) quanto o teclado físico
(`useKeyboard.js`, que faz `TECLAS.find(...)`) resolvem para os **mesmos objetos** — não
existem dois formatos paralelos de "tecla" no código.

## Hooks

### `useCalculadora`

Concentra todo o estado da calculadora:

| Estado                    | Papel                                                                              |
| -------------------------- | ------------------------------------------------------------------------------------ |
| `expressao`                | A expressão em construção (ex.: `"7 +"`), enviada para `/calcular`                   |
| `visor`                     | O número atualmente em edição/exibição                                              |
| `erro`                      | Mensagem de erro vinda do backend, exibida no lugar do visor                        |
| `carregando`                | `true` enquanto uma chamada HTTP está em andamento (visor mostra `...`)              |
| `modoAngular`               | `'DEG'` ou `'RAD'`, alternado pelo botão DEG/RAD                                     |
| `operacaoBinariaPendente`   | Guarda `{ codigo, operandoA }` entre o primeiro e o segundo operando de `xʸ` (potência) |

A função `tratarTecla(tecla)` é um `switch` sobre `tecla.acao` que cobre:

- **Edição de texto**: `digito`, `apagar`, `limpar`, `inverter`, `porcentagem` — manipulam
  `visor` como string, sem chamadas de rede.
- **Montagem de expressão**: `somar`/`subtrair`/`multiplicar`/`dividir` — concatenam `visor` +
  símbolo em `expressao` e resetam o `visor` para o próximo número.
- **Funções científicas unárias** (`seno`, `cosseno`, `tangente`, `logaritmo`,
  `logaritmoNatural`, `raizQuadrada`, `raizCubica`, `valorAbsoluto`, `fatorial`) — chamam
  imediatamente o backend com o valor atual do `visor` via `calculadoraService.js`, sem passar
  pela `expressao`.
- **Potência (`potencia`)** — é a única operação binária que não usa o parser de expressão:
  ela guarda o primeiro operando em `operacaoBinariaPendente` e só dispara a chamada HTTP
  quando `=` (`igual`) é pressionado com uma operação pendente.
- **`igual`** — se houver uma `operacaoBinariaPendente`, resolve-a via `/executar`; caso
  contrário, envia `${expressao} ${visor}` para `/calcular`.

Erros de qualquer chamada assíncrona são capturados e colocados em `erro` (nunca lançados para
o componente), e `carregando` sempre volta a `false` no `finally`.

### `useKeyboard`

Um hook minimalista que registra um listener de `keydown` em `window` e traduz teclas físicas
para os mesmos objetos de `TECLAS`:

- Dígitos `0`–`9` e `.` → `buscarTecla('digito', tecla)`.
- `+ - * / %` → operadores correspondentes.
- `Enter` ou `=` → tecla de igual.
- `Backspace` → ação `apagar` (tecla sintética, não presente em `TECLAS`, já que não há botão
  visual para ela).
- `Escape` ou `Delete` → ação `limpar`.
- Qualquer outra tecla é ignorada (o `preventDefault` só é chamado para teclas reconhecidas,
  para não quebrar atalhos padrão do navegador).

O hook não mantém estado próprio — ele apenas invoca o callback `onTecla` recebido como
argumento, que em `Home.jsx` é o mesmo `tratarTecla` usado pelos cliques de mouse.

## Componentes

### `Teclado`

Recebe a prop `modo` (`'BASICA'` ou `'CIENTIFICA'`, estado que vive em `Home.jsx`). Sempre
renderiza o grid básico; o painel científico só é revelado (com transição de largura) quando
`modo === 'CIENTIFICA'` — fora disso ele fica no DOM, mas com `aria-hidden`/`inert`, para a
transição CSS ter algo para animar sem expor os botões a teclado/leitor de tela. Resolve o
rótulo do botão de modo angular dinamicamente (`modoAngular === 'DEG' ? 'DEG' : 'RAD'`) e
repassa qual tecla foi pressionada fisicamente por último (`teclaFisicaAtiva`), para dar feedback
visual também em atalhos de teclado.

### `Botao`

Um botão controlado por props, sem estado próprio. Monta suas classes CSS combinando `tipo`,
`classeExtra` (opcional) e o estado `ativa` (pressionado fisicamente), e usa `rotulo` como
`aria-label` para acessibilidade. O brilho neon (repouso/hover/pressionado) é inteiramente CSS,
orientado por `tipo` — nenhuma lógica de estado extra no componente.

### `Display`

Renderiza duas linhas: a expressão em construção (com o último token destacado, via
`renderizarExpressao`) e o valor principal — que pode ser o `visor`, uma mensagem de `erro`, ou
`"..."` enquanto `carregando` é `true`. Tanto o valor principal quanto os tokens numéricos da
expressão passam por `formatarNumeroBR` (`utils/formatoNumerico.js`) antes de renderizar — a
formatação é só de apresentação, o valor bruto (`visor`) continua exatamente como
`useCalculadora` o guarda. Uma pequena animação de entrada (`valorAnimado`) é acionada a cada
troca de valor via a prop `key`.

### `SeletorModo`

Botão de rodapé, largura total, que alterna `modoCalculadora` entre `'BASICA'` e `'CIENTIFICA'`
(estado local em `Home.jsx` — puramente visual, nunca chega perto de `useCalculadora`). Fica na
mesma posição nos dois modos; só o texto/seta inverte (`Científica ►` ↔ `◄ Básica`). Quando
rodando dentro do Electron, também avisa o processo principal via
`window.calculadoraDesktop?.setModo(...)` para a janela redimensionar.

### `BarraJanela`

Sem frame nativo (a `BrowserWindow` do Electron é `frame: false`), este componente restaura uma
tira de "arrastar para mover" no topo do card e dois botões discretos (minimizar, fechar). Fechar
usa `window.close()` diretamente (o Electron intercepta e fecha a janela); minimizar passa por
`window.calculadoraDesktop?.minimizar()` (IPC via `desktop/preload.js`). Fora do Electron, os
botões continuam presentes mas inertes.

## `services/calculadoraService.js` — única camada HTTP

Todas as chamadas de rede do frontend passam por este arquivo, que usa uma instância do
`axios` apontando para `http://localhost:8080`:

- `aplicarFuncaoTrigonometrica(codigo, valor, modoAngular)` — `POST /executar` com
  `modoAngular`.
- `aplicarFuncaoLogaritmica(codigo, valor)` — `POST /executar` sem `modoAngular`.
- `aplicarFuncaoCientifica(codigo, ...operandos)` — `POST /executar` genérico (usado por raiz
  quadrada, raiz cúbica, valor absoluto, fatorial e potência).
- `calcularExpressao(expressao)` — `POST /calcular`.

Todas as funções capturam erros do Axios e os convertem para um `Error` com a mensagem vinda
do backend (`error.response.data.erro`), com um fallback genérico (`"Erro ao comunicar com o
servidor."`) — é essa mensagem que acaba aparecendo no `Display` quando algo falha.

## CSS Modules

Cada componente tem seu próprio arquivo `Componente.module.css`, escopado automaticamente pelo
Vite — não há CSS global além do reset em `index.css` e das variáveis de tema em
`styles/theme.css` (paleta escura, tipografia, espaçamento e raios de borda como custom
properties `--color-*`, `--espaco-*`, `--raio-*`).

O layout da calculadora (`Home.module.css`) usa `height: 100dvh` e `overflow: hidden` — a
interface **não tem rolagem** em nenhum dos dois modos. O card visível tem cantos arredondados e
sombra própria (a janela do Electron é transparente por baixo — ver
[`architecture.md`](architecture.md#composição-do-electron-desktop)).

## Testes

Os testes de componente (`pages/Home.test.jsx`), de hook (`hooks/useKeyboard.test.jsx`) e da
função pura de formatação (`utils/formatoNumerico.test.js`) usam Vitest + Testing Library e
ficam ao lado do arquivo testado. Veja [`testing.md`](testing.md) para a estratégia completa.
