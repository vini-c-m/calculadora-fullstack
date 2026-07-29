# Testes

Este documento descreve a estratégia de testes do projeto, como executá-los e o que cada
camada cobre.

> Não há uma ferramenta de cobertura de código (ex.: JaCoCo, `vitest --coverage`) configurada
> no projeto atualmente — os números abaixo são contagens de casos de teste, não percentual
> de cobertura.

## Backend

**Stack:** JUnit 5 + Spring Boot Test (`spring-boot-starter-test`), incluindo MockMvc para
testes de HTTP.

Os testes ficam em `backend/src/test/java/com/calculadora/backend/`, espelhando o pacote de
produção:

```
backend/src/test/java/com/calculadora/backend/
├── BackendApplicationTests.java              # contexto Spring sobe corretamente
├── controller/CalculadoraControllerTest.java  # testes de integração via MockMvc (38 casos)
├── operacao/
│   ├── OperacaoRegistryTest.java              # registro, busca e detecção de código duplicado
│   ├── ModoAngularTest.java                   # conversão DEG/RAD e validação de texto
│   ├── cientifica/                            # PotenciaOperacao, FatorialOperacao,
│   │                                           # RaizQuadradaOperacao, RaizCubicaOperacao,
│   │                                           # ValorAbsolutoOperacao, PorcentagemOperacao
│   ├── logaritmica/                            # LogOperacao, LnOperacao
│   └── trigonometrica/                         # SenoOperacao, CossenoOperacao, TangenteOperacao
└── service/
    ├── CalculadoraServiceTest.java             # dispatch + conversão angular (14 casos)
    └── ExpressaoParserTest.java                 # tokenização, sinal unário, porcentagem,
                                                   # precedência (20 casos)
```

No total, o backend tem **137 métodos de teste** (`@Test`) distribuídos em 17 classes.

### O que é testado

- **Unitário, por operação** — cada classe `Operacao` tem sua própria classe de teste,
  cobrindo o caminho feliz e as regras de validação específicas (ex.: `FatorialOperacaoTest`
  cobre negativo, decimal e o limite de `170`; `PotenciaOperacaoTest` cobre base zero com
  expoente negativo e base negativa com expoente fracionário).
- **Unitário, do Service** — `CalculadoraServiceTest` verifica o dispatch por código e a
  conversão DEG→RAD antes de chamar uma `OperacaoAngular`.
- **Unitário, do parser** — `ExpressaoParserTest` cobre tokenização, sinal unário em várias
  posições, porcentagem contextual (após `+`/`-` vs. após `*`/`/`), símbolos Unicode (`×`,
  `÷`, `−`) e expressões inválidas.
- **Integração, via MockMvc** — `CalculadoraControllerTest` sobe o contexto Spring completo
  (`@SpringBootTest` + `@AutoConfigureMockMvc`) e faz requisições HTTP reais contra os dois
  endpoints, verificando status code e corpo da resposta (incluindo os casos de erro 400).

### Como executar

```bash
cd backend

# Linux/macOS
./mvnw test

# Windows
.\mvnw.cmd test
```

Os relatórios de execução (formato Surefire) ficam em `backend/target/surefire-reports/` após
rodar os testes.

## Frontend

**Stack:** Vitest + Testing Library (`@testing-library/react`, `@testing-library/user-event`,
`@testing-library/jest-dom`), ambiente `jsdom` (configurado em `frontend/vite.config.js`).

```
frontend/src/
├── hooks/useKeyboard.test.jsx          # 8 casos — mapeamento de tecla física
├── pages/Home.test.jsx                 # 25 casos — fluxo completo da calculadora, os dois modos
└── utils/formatoNumerico.test.js       # 7 casos — formatação pt-BR (função pura)
```

No total, o frontend tem **40 casos de teste** (`it(...)`).

### O que é testado

- **`useKeyboard.test.jsx`** — testa o hook isoladamente com `renderHook`, cobrindo cada
  tecla física mapeada (dígitos, operadores, `%`, `Enter`/`=`, `Backspace`, `Escape`/
  `Delete`), teclas não mapeadas (ignoradas), `preventDefault` seletivo e limpeza do listener
  ao desmontar.
- **`Home.test.jsx`** — testa a página inteira renderizada (`Teclado` + `Botao` + `Display` +
  `SeletorModo` + `useCalculadora` + `useKeyboard` reais), simulando tanto cliques
  (`userEvent`) quanto teclado físico (`fireEvent.keyDown`) e misturando os dois na mesma
  expressão. A camada de rede (`calculadoraService.js`) é mockada com `vi.mock(...)`, então
  esses testes validam a lógica de estado e a integração entre componentes/hooks **sem**
  depender do backend estar rodando — cobrindo dígitos, operadores, potência (fluxo de duas
  etapas), raiz quadrada/cúbica, valor absoluto, fatorial, log/ln, seno/cosseno/tangente
  (incluindo troca de modo angular), exibição de mensagens de erro vindas do backend, a
  alternância entre os modos Básica/Científica (incluindo que o valor do visor sobrevive à
  troca) e a formatação pt-BR aplicada ao visor.
- **`formatoNumerico.test.js`** — testa `formatarNumeroBR` isoladamente: agrupamento de milhar/
  milhão/bilhão, troca de separador decimal, sinal negativo, sufixo de porcentagem, estados
  parciais de digitação (ex.: `"123."`) e valores não numéricos (mensagens de erro) passando
  intactos.

### Como executar

```bash
cd frontend

npm test             # roda a suíte uma vez (vitest run)
npm run test:watch   # modo watch
```

## Integração ponta a ponta (manual)

Não há, hoje, uma suíte automatizada que suba frontend **e** backend juntos (ex.:
Playwright/Cypress). Para validar a integração real, rode as duas aplicações localmente (veja
[`development.md`](development.md#modo-desenvolvimento)) e exercite a calculadora pela
interface — o CORS já está liberado em `CalculadoraController`
(`@CrossOrigin(origins = "http://localhost:5173")`) especificamente para esse cenário.

## Boas práticas adotadas

- Cada nova operação de backend vem com uma classe de teste dedicada, cobrindo o caminho
  feliz e as regras de validação.
- Testes de frontend preferem simular o comportamento real do usuário (clique, digitação) via
  Testing Library em vez de inspecionar estado interno diretamente.
- A camada de rede do frontend é sempre mockada nos testes de componente, para que a suíte
  não dependa do backend estar no ar.
- Nomes de teste descrevem o comportamento esperado em português (ex.:
  `divisaoPorZeroContinuaLancandoExcecao`, `apaga o ultimo caractere do visor com
  Backspace`), funcionando como documentação viva do comportamento.
