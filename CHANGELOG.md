# Changelog

Todas as mudanças notáveis deste projeto serão documentadas neste arquivo.

O formato é baseado em [Keep a Changelog](https://keepachangelog.com/pt-BR/1.1.0/), e este
projeto segue [Versionamento Semântico](https://semver.org/lang/pt-BR/).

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
