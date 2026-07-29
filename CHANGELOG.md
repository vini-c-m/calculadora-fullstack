# Changelog

Todas as mudanças notáveis deste projeto serão documentadas neste arquivo.

O formato é baseado em [Keep a Changelog](https://keepachangelog.com/pt-BR/1.1.0/), e este
projeto segue [Versionamento Semântico](https://semver.org/lang/pt-BR/).

## [Unreleased]

### Adicionado

- **Modos de operação Básica/Científica** — a aplicação agora abre no modo Básico (compacto,
  sem rolagem em notebooks pequenos) e alterna para o modo Científico por um botão, sem
  navegação de página nem nova janela. O painel científico se anexa como colunas alinhadas ao
  teclado numérico, em vez de empilhar linhas.
- **Janela desktop frameless com cantos arredondados** — o Electron passou a usar
  `frame: false` + `transparent: true` para desenhar cantos arredondados e sombra próprios via
  CSS, com uma barra de arrastar e controles de minimizar/fechar dedicados
  (`BarraJanela.jsx`, canais IPC `modo-calculadora:alterar` e `janela:minimizar`).
- **Identidade visual "neon Lakers"** — botões com iluminação própria em três estados
  (repouso/hover/pressionado), roxo para números/funções e dourado para operadores/`=`/DEG-RAD,
  display com acabamento "gravado no vidro".
- **Formatação de números em pt-BR** — separador de milhar (`.`) e decimal (`,`) na exibição do
  visor e da expressão, durante a digitação e no resultado; a lógica de cálculo continua
  recebendo e devolvendo valores sem formatação (`utils/formatoNumerico.js`).
- Tipografia refinada (peso, tamanho e espaçamento) no display e nos botões.

### Corrigido

- Removida instrumentação de log temporária (`[DEBUG-TEMP]`) deixada no backend durante
  desenvolvimento; removida dependência do Lombok, declarada no `pom.xml` mas nunca usada.
- README e `docs/` atualizados para refletir os modos Básica/Científica, a janela frameless e a
  formatação pt-BR.
- README reorganizado no padrão de apresentação de portfólio (GIF de demonstração e screenshots
  logo no topo); material visual oficial adicionado em `assets/` (três screenshots, um GIF de
  demonstração e o ícone do projeto).

## [1.0.0] - 2026-07-28

Primeira versão pública do projeto.

### Adicionado

- **Backend (Spring Boot / Java 17)**
  - Operações básicas: soma, subtração, multiplicação e divisão (com tratamento de divisão por
    zero).
  - Operações científicas: potência, raiz quadrada, raiz cúbica, valor absoluto, fatorial e
    porcentagem.
  - Operações trigonométricas: seno, cosseno e tangente, com suporte a modo angular DEG/RAD.
  - Operações logarítmicas: logaritmo na base 10 e logaritmo natural.
  - Arquitetura baseada em Strategy Pattern (`Operacao`) e Registry Pattern
    (`OperacaoRegistry`) para despacho de operações por código.
  - Parser de expressões em notação infixa (`+ - * / %`), com suporte a sinal unário e
    porcentagem contextual.
  - Tratamento centralizado de erros via `GlobalExceptionHandler`, retornando mensagens de
    erro claras em português.
  - Suíte de testes unitários e de integração (JUnit 5 + MockMvc).
- **Frontend (React 19 + Vite)**
  - Interface de calculadora científica em layout de grade fixa, sem rolagem, inspirada em
    calculadoras profissionais.
  - Suporte a atalhos de teclado físico (dígitos, operadores, Enter/Backspace/Escape).
  - Alternância de modo angular (DEG/RAD) refletida na interface.
  - Exibição de expressão em construção e de mensagens de erro no visor.
  - Testes de componente e de hooks com Vitest + Testing Library.
- **Desktop (Electron)**
  - Empacotamento da calculadora como aplicativo desktop nativo para Windows, subindo o
    backend Spring Boot como processo filho e servindo o build estático do frontend.
- **Documentação**
  - README completo e documentação técnica detalhada em `docs/` (arquitetura, backend,
    frontend, padrões, testes, roadmap e guia de desenvolvimento).

### Observações

- As imagens da aplicação (screenshots/GIFs) serão adicionadas em uma versão futura, após a
  conclusão do refinamento visual da interface.
