# Calculadora Científica Full Stack


<p align="center">
  <img src="assets/gifs/demonstracao.gif" alt="Demonstração da Calculadora Científica Full Stack" width="360" />
</p>

<p align="center"><sub>Operação básica → modo Científico → potência, seno e DEG/RAD → logaritmo → volta ao modo Básico.</sub></p>

**Frontend em React, backend em Java/Spring Boot e empacotamento nativo via Electron.**

Uma calculadora que vai além das quatro operações básicas: potência, raízes, fatorial,
logaritmos e trigonometria com alternância de modo angular (DEG/RAD) — com todas as regras de
cálculo isoladas em uma API própria, seguindo uma arquitetura em camadas pensada para ser fácil
de entender, testar e estender.

![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)
![Java 17](https://img.shields.io/badge/Java-17-orange.svg)
![Spring Boot 3.5](https://img.shields.io/badge/Spring%20Boot-3.5-6DB33F.svg)
![React 19](https://img.shields.io/badge/React-19-61DAFB.svg)
![Vite](https://img.shields.io/badge/Vite-8-646CFF.svg)
![Electron](https://img.shields.io/badge/Electron-43-47848F.svg)



## Experiência do Usuário

<p align="center">
  <img src="assets/screenshots/calculadora-basica.png" alt="Modo Básica" width="30%" />
  &nbsp;&nbsp;
  <img src="assets/screenshots/calculadora-cientifica.png" alt="Modo Científica" width="30%" />
  &nbsp;&nbsp;
  <img src="assets/screenshots/tema-neon.png" alt="Tema Neon" width="30%" />
</p>

<p align="center">
  <sub><b>Modo Básico</b> — compacto, sem rolagem</sub> &emsp;
  <sub><b>Modo Científico</b> — expansão lateral</sub> &emsp;
  <sub><b>Tema Neon</b> — iluminação Lakers</sub>
</p>

---

## Sumário

- [Sobre o projeto](#sobre-o-projeto)
- [Funcionalidades](#funcionalidades)
- [Arquitetura](#arquitetura)
- [Tecnologias](#tecnologias)
- [Estrutura do projeto](#estrutura-do-projeto)
- [Fluxo de funcionamento](#fluxo-de-funcionamento)
- [Como executar](#como-executar)
- [Testes](#testes)
- [Padrões utilizados](#padrões-utilizados)
- [Diferenciais do projeto](#diferenciais-do-projeto)
- [Próximas evoluções](#próximas-evoluções)
- [Documentação adicional](#documentação-adicional)
- [Autor](#autor)
- [Licença](#licença)

---

## Sobre o projeto

### Contexto e problema

Calculadoras de exemplo, em geral, resolvem apenas quatro operações e concentram toda a lógica
na própria interface — o que torna difícil adicionar novas operações, testar regras de negócio
isoladamente ou reaproveitar o motor de cálculo em outro cliente (um app mobile, um CLI, outro
frontend). Este projeto resolve isso separando completamente **o que calcula** (backend) de
**como o usuário interage** (frontend), comunicando os dois por uma API HTTP simples baseada em
códigos de operação.

### Objetivos do projeto

O objetivo é ir além do exercício clássico de "calculadora com quatro operações" e construir:

- Uma **API de cálculo científico** real, com potência, raízes, fatorial, logaritmos e
  trigonometria (incluindo suporte a graus e radianos).
- Uma **arquitetura extensível**, em que adicionar uma operação nova não exige alterar código
  já existente (Strategy + Registry Pattern).
- Uma **interface desktop** fiel ao comportamento de calculadoras físicas/profissionais — sem
  rolagem, com atalhos de teclado e feedback visual imediato.
- Uma base de código **testada automaticamente** em ambas as pontas (backend e frontend).

O projeto é dividido em três aplicações independentes — `backend/` (Spring Boot), `frontend/`
(React + Vite) e `desktop/` (Electron, que empacota as duas anteriores como um aplicativo
nativo). Cada parte pode ser entendida, testada e evoluída isoladamente, e a comunicação entre
elas acontece exclusivamente via HTTP/JSON.

## Funcionalidades

### Operações básicas

- Soma
- Subtração
- Multiplicação
- Divisão (com tratamento de divisão por zero)

### Operações científicas

- Potência (`xʸ`)
- Raiz quadrada (`√x`)
- Raiz cúbica (`∛x`)
- Valor absoluto (`|x|`)
- Fatorial (`n!`)
- Porcentagem (`%`, contextual: `200 + 10%` = `220`)

### Operações trigonométricas

- Seno (`sin`)
- Cosseno (`cos`)
- Tangente (`tan`)
- Alternância de modo angular **DEG** / **RAD**

### Operações logarítmicas

- Logaritmo na base 10 (`log`)
- Logaritmo natural (`ln`)

### Interface

- **Dois modos** — Básica (padrão, compacta) e Científica, alternados por um botão, sem
  navegação de página nem nova janela; o painel científico se anexa como colunas à esquerda do
  teclado numérico, alinhadas linha a linha com ele, em vez de empilhar
- Janela desktop **frameless e com cantos arredondados de verdade** (Electron
  `transparent: true`), com uma barra de arrastar e controles de minimizar/fechar próprios
- Identidade visual "neon Lakers": botões com brilho próprio em roxo (números/funções) e
  dourado (operadores, `=`, indicador DEG/RAD), display com acabamento "gravado no vidro"
- Números exibidos no padrão brasileiro (`1.234,56`, `1.000.000`) — a lógica de cálculo
  continua recebendo e devolvendo valores sem formatação; a conversão é só de apresentação
- **Sem rolagem** em nenhum dos dois modos — a interface inteira ocupa a viewport
  (`100dvh`, `overflow: hidden`)
- Atalhos de teclado físico: dígitos, `+ - * /`, `%`, `Enter`/`=`, `Backspace`, `Escape`/`Delete`

## Arquitetura

```
Frontend (React)
      ↓  HTTP / JSON
Backend (Controller)
      ↓
Engine Matemática (Service)
      ↓
Registry (dispatch por código)
      ↓
Operações (Strategy)
```

O frontend nunca calcula nada — ele monta um código de operação (`"SIN"`, `"POWER"`, ...) ou uma
expressão em texto (`"7 + 3"`) e delega o cálculo ao backend via HTTP. O backend despacha a
operação certa através de um **Registry** para uma implementação isolada (**Strategy**),
validando operandos e traduzindo qualquer erro de negócio em uma resposta HTTP clara.

Essa divisão garante **baixo acoplamento** (o frontend não sabe como uma raiz quadrada é
calculada; o backend não sabe como um botão é renderizado) e **alta coesão** (cada operação,
cada hook, cada componente tem uma única responsabilidade).

Adicionar uma operação nova ao backend segue sempre o mesmo caminho, sem exigir alterar nenhum
código já existente:

```
Criar classe em operacao/<categoria>/
      ↓
Implementar Operacao (ou OperacaoAngular)
      ↓
Anotar com @Component e definir um código único
      ↓
(Opcional) Ligar ao frontend: config/teclado.js + useCalculadora.js
      ↓
Pronto — o OperacaoRegistry descobre a operação automaticamente
```

📖 Documentação completa, com diagramas de sequência, composição do Electron e o passo a passo
de extensão: [`docs/architecture.md`](docs/architecture.md) e [`docs/patterns.md`](docs/patterns.md).

## Tecnologias

**Frontend**
[React 19](https://react.dev/) · [Vite 8](https://vite.dev/) · JavaScript (JSX, sem TypeScript)
· CSS Modules · [Axios](https://axios-http.com/)

**Backend**
[Java 17](https://openjdk.org/) · [Spring Boot 3.5](https://spring.io/projects/spring-boot)
(`spring-boot-starter-web`) · Maven (via Maven Wrapper)

**Desktop**
[Electron](https://www.electronjs.org/) · [electron-builder](https://www.electron.build/)
(empacotamento NSIS para Windows)

**Testes**
[JUnit 5](https://junit.org/junit5/) + Spring Boot Test (MockMvc) no backend ·
[Vitest](https://vitest.dev/) + [Testing Library](https://testing-library.com/) no frontend

**Build e ferramentas**
[Oxlint](https://oxc.rs/) (lint do frontend) · [EditorConfig](https://editorconfig.org/) e
Git attributes para consistência entre editores/SOs

## Estrutura do projeto

```
CALCULADORA-FULLSTACK/
├── backend/                  # API REST em Java + Spring Boot
│   └── src/main/java/com/calculadora/backend/
│       ├── controller/        # endpoints HTTP
│       ├── dto/                # records de request/response
│       ├── exception/          # exceções de negócio + handler global
│       ├── operacao/           # Strategy + Registry + as operações em si
│       └── service/            # orquestração (dispatch, parser de expressão)
├── frontend/                  # SPA em React + Vite
│   └── src/
│       ├── components/         # Botao, Teclado, Display (apresentação)
│       ├── config/              # TECLAS — fonte única da verdade do teclado
│       ├── hooks/                # useCalculadora (estado), useKeyboard (atalhos)
│       ├── pages/                 # Home — página única que conecta tudo
│       ├── services/              # calculadoraService.js — única camada HTTP
│       └── styles/                 # tema (paleta, tipografia, espaçamento)
├── desktop/                   # Wrapper Electron
│   ├── main.js                 # cria a janela, sobe backend + servidor estático
│   └── src/                     # backendProcess.js, staticServer.js
├── docs/                      # documentação técnica detalhada (ver abaixo)
├── LICENSE
├── CONTRIBUTING.md
├── CODE_OF_CONDUCT.md
├── SECURITY.md
└── CHANGELOG.md
```

Cada pasta é explicada em detalhe em [`docs/backend.md`](docs/backend.md) e
[`docs/frontend.md`](docs/frontend.md).

## Fluxo de funcionamento

```
Usuário
   ↓ (clique ou tecla física)
Frontend (useCalculadora / calculadoraService.js)
   ↓ HTTP POST
Controller (CalculadoraController)
   ↓
Service (CalculadoraService / ExpressaoParser)
   ↓
Registry (OperacaoRegistry)
   ↓
Operação (Strategy)
   ↓
Resultado
   ↓ HTTP response
Frontend (Display)
```

Exemplo real: ao pressionar `7`, `+`, `3`, `=`, o frontend monta a expressão `"7 + 3"` e chama
`POST /api/calculadora/calcular`; o `ExpressaoParser` tokeniza a expressão e delega cada
operação binária ao `CalculadoraService`, que busca a estratégia certa no `OperacaoRegistry` e
devolve `10`. Ao pressionar uma função científica como `sin`, o frontend chama diretamente
`POST /api/calculadora/executar` com o código `"SIN"`, pulando o parser de expressões. Os dois
fluxos completos, com diagramas de sequência, estão em
[`docs/architecture.md`](docs/architecture.md#fluxo-completo-de-uma-operação).

## Como executar

### Pré-requisitos

JDK 17+, Node.js 20+ e npm. O Maven é resolvido automaticamente pelo Maven Wrapper
(`mvnw`/`mvnw.cmd`) — não precisa ser instalado.

### Backend

```bash
cd backend
./mvnw spring-boot:run       # Linux/macOS
.\mvnw.cmd spring-boot:run    # Windows
```

Sobe em `http://localhost:8080`.

### Frontend

```bash
cd frontend
npm install
npm run dev
```

Sobe em `http://localhost:5173`, já configurado para conversar com o backend em
`http://localhost:8080`.

### Electron (desktop)

```bash
cd desktop
npm install
npm run build:all   # builda frontend (dist) e backend (jar)
npm start             # abre o app desktop
npm run dist           # gera o instalador Windows (NSIS)
```

Passo a passo completo — incluindo modo produção/build isolado de cada parte — em
[`docs/development.md`](docs/development.md).

## Testes

```bash
# Backend — 137 testes (JUnit 5 + MockMvc)
cd backend && ./mvnw test

# Frontend — 40 testes (Vitest + Testing Library)
cd frontend && npm test
```

Estratégia completa (o que cada suíte cobre, boas práticas adotadas) em
[`docs/testing.md`](docs/testing.md).

## Padrões utilizados

- **Strategy Pattern** — cada operação matemática é uma classe isolada e testável.
- **Registry Pattern** — dispatch de operações por código, sem `if`/`switch` gigantes.
- **Componentização** (React) — componentes pequenos e de responsabilidade única.
- **Hooks** — toda a lógica de estado (`useCalculadora`) e de atalhos de teclado
  (`useKeyboard`) extraída dos componentes.
- **Separação por camadas** — Controller → Service → Registry → Operação, e
  Componente → Hook → Service, em ambas as pontas.
- **CSS Modules** — estilos escopados por componente, sem CSS global.
- **SOLID** e **Clean Code** — nomes de domínio explícitos, funções curtas, dependência de
  abstrações em vez de implementações concretas.

O porquê de cada escolha está detalhado em [`docs/patterns.md`](docs/patterns.md).

## Diferenciais do projeto

- **Separação real entre frontend e backend** — dois processos independentes, cada um com seu
  próprio ciclo de build e testes, comunicando-se só por um contrato HTTP simples.
- **Desktop nativo** — a mesma aplicação web é empacotada como aplicativo Windows via Electron,
  sem duplicar lógica.
- **Testado de ponta a ponta** — 137 testes no backend e 40 no frontend, cobrindo tanto o
  caminho feliz quanto as regras de validação.
- **Documentação como parte do produto** — arquitetura, padrões e estratégia de testes
  documentados em `docs/`, não apenas comentários espalhados pelo código.

## Próximas evoluções

Roadmap completo (concluído / em desenvolvimento / planejado) em
[`docs/roadmap.md`](docs/roadmap.md). Entre as ideias cogitadas para o futuro:

- Histórico de cálculos
- Memória (M+, M-, MR, MC)
- Temas alternativos de interface
- Mais funções científicas
- Estatística básica
- Conversão de unidades
- Internacionalização (i18n)

## Documentação adicional

| Documento                                          | Conteúdo                                                                            |
| --------------------------------------------------- | ------------------------------------------------------------------------------------ |
| [`docs/architecture.md`](docs/architecture.md)     | Arquitetura completa, diagramas Mermaid, fluxos e composição do Electron            |
| [`docs/backend.md`](docs/backend.md)               | Controllers, Services, Registry, Operações, Exceptions e validações                 |
| [`docs/frontend.md`](docs/frontend.md)             | Componentes, hooks, CSS Modules e fluxo de estados                                  |
| [`docs/patterns.md`](docs/patterns.md)             | Padrões de projeto utilizados e o porquê de cada escolha                             |
| [`docs/testing.md`](docs/testing.md)               | Estratégia de testes e como executá-los                                             |
| [`docs/roadmap.md`](docs/roadmap.md)               | O que está concluído, em andamento e planejado                                      |
| [`docs/development.md`](docs/development.md)      | Guia para novos contribuidores: instalação, execução e como adicionar uma operação  |

Arquivos de governança do repositório:
[`CONTRIBUTING.md`](CONTRIBUTING.md) ·
[`CODE_OF_CONDUCT.md`](CODE_OF_CONDUCT.md) ·
[`SECURITY.md`](SECURITY.md) ·
[`CHANGELOG.md`](CHANGELOG.md)

## Autor

**Vinicius Mendes**
Desenvolvedor Full Stack · Análise e Desenvolvimento de Sistemas · Brasil

Estudante de Análise e Desenvolvimento de Sistemas com foco em desenvolvimento Full Stack.
Gosto de trabalhar tanto no backend quanto no frontend, aplicando na prática arquitetura de
software, boas práticas de engenharia (SOLID, Clean Code, Strategy/Registry Pattern) e testes
automatizados — não apenas para fazer o código funcionar, mas para que continue fácil de manter
e de estender à medida que cresce. Este repositório faz parte do meu portfólio e reúne backend
em Java/Spring Boot, frontend em React e empacotamento desktop com Electron.

|                             |                                                    |
| --------------------------- | -------------------------------------------------- |
| **Formação**                | Análise e Desenvolvimento de Sistemas              |
| **Foco**                    | Desenvolvimento Full Stack                          |
| **Principais tecnologias**  | Java, Spring Boot, JavaScript, React                |
| **Objetivo profissional**   | Atuar como desenvolvedor Full Stack, contribuindo com soluções bem arquitetadas    |
| **Localização**             | Brasil                                              |
| **GitHub**                  | [@vini-c-m](https://github.com/vini-c-m)            |

## Licença

Distribuído sob a licença MIT. Veja [`LICENSE`](LICENSE) para mais detalhes.
