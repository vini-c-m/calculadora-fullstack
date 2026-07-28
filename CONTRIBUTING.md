# Guia de Contribuição

Obrigado por considerar contribuir com a **Calculadora Científica Full Stack**. Este documento explica como propor mudanças, quais padrões o projeto segue e como o fluxo de Pull Request funciona.

Para o passo a passo de instalação e execução local, veja [`docs/development.md`](docs/development.md).

## Como contribuir

1. Abra uma *issue* descrevendo o problema ou a melhoria antes de começar a trabalhar em algo grande — isso evita esforço duplicado ou retrabalho.
2. Crie um fork ou uma branch a partir de `main`.
3. Implemente a mudança respeitando os padrões descritos abaixo.
4. Garanta que os testes existentes continuam passando (veja [`docs/testing.md`](docs/testing.md)).
5. Abra um Pull Request descrevendo **o que** mudou e **por quê**.

## Padrão de commits

O projeto segue o padrão [Conventional Commits](https://www.conventionalcommits.org/pt-br/):

```
<tipo>: <descrição curta no imperativo>
```

Tipos utilizados:

| Tipo        | Quando usar                                                   |
|-------------|----------------------------------------------------------------|
| `feat`      | Nova funcionalidade                                            |
| `fix`       | Correção de bug                                                 |
| `refactor`  | Mudança interna que não altera comportamento                   |
| `test`      | Adição ou ajuste de testes                                      |
| `docs`      | Mudança apenas em documentação                                  |
| `chore`     | Tarefas de manutenção, configuração ou infraestrutura           |
| `style`     | Formatação, espaçamento, sem mudança de lógica                  |

Exemplos:

```
feat: adicionar operação de logaritmo natural
fix: corrigir divisão por zero na expressão com sinal unário
docs: atualizar README com instruções de build do Electron
```

## Padrão de código

O projeto é dividido em três partes independentes — `backend/`, `frontend/` e `desktop/` — cada uma com suas próprias convenções.

### Backend (Java / Spring Boot)

- Nomes de classes, métodos e variáveis de domínio em **português** (ex.: `SomaOperacao`, `calcularExpressao`, `operandoInvalido`), seguindo o padrão já estabelecido no projeto.
- Cada operação matemática é uma classe que implementa a interface `Operacao` (ou `OperacaoAngular`, quando o operando é um ângulo) e é anotada com `@Component` para ser descoberta automaticamente pelo `OperacaoRegistry`. Veja [`docs/patterns.md`](docs/patterns.md) para o passo a passo de como adicionar uma nova operação.
- Erros de negócio devem lançar uma exceção específica em `exception/` (ou reaproveitar uma existente) e ser tratados no `GlobalExceptionHandler` — nunca deixe uma exceção genérica vazar para o cliente.
- Indentação de 4 espaços (ver `.editorconfig`).

### Frontend (React / Vite)

- **JavaScript puro com JSX — o projeto não usa TypeScript.** Não introduza arquivos `.ts`/`.tsx` sem alinhar antes com os mantenedores.
- Nomes de domínio (estado, funções que tratam a lógica da calculadora) em **português** (ex.: `tratarTecla`, `visor`, `expressao`), seguindo o padrão de `useCalculadora.js` e `config/teclado.js`. Nomes genéricos de idiomas/bibliotecas React (hooks, props) podem ficar em inglês (ex.: `useKeyboard`).
- O array `TECLAS` em `frontend/src/config/teclado.js` é a fonte da verdade sobre quais ações o teclado suporta — novas teclas devem ser adicionadas ali, e qualquer lookup por tecla deve reaproveitar essa lista em vez de duplicar o formato `{ rotulo, tipo, acao }`.
- Estilos em **CSS Modules** (`Componente.module.css`), nunca CSS global ou styled-components.
- Lint com [`oxlint`](frontend/.oxlintrc.json) (`npm run lint` dentro de `frontend/`).
- Indentação de 2 espaços (ver `.editorconfig`).

### Desktop (Electron)

- O wrapper em `desktop/` apenas empacota o `frontend/dist` e sobe o `backend` como processo filho — não duplique lógica de negócio aqui.

## Testes

- Toda nova operação de backend deve vir acompanhada de um teste unitário na pasta correspondente em `backend/src/test/java`.
- Toda nova funcionalidade de UI que envolva lógica (não apenas estilo) deve vir acompanhada de um teste em `frontend/src/**/*.test.jsx` usando Vitest + Testing Library.
- Antes de abrir o PR, rode a suíte completa (backend e frontend) — o passo a passo está em [`docs/testing.md`](docs/testing.md).

## Fluxo de Pull Request

1. O PR deve ter um título claro e, na descrição, explicar o problema resolvido e a abordagem escolhida.
2. Mudanças de comportamento devem incluir testes; mudanças apenas de documentação não precisam.
3. Evite misturar refatorações grandes com novas funcionalidades no mesmo PR — isso dificulta a revisão.
4. Aguarde a revisão antes de fazer merge, mesmo em fork pessoal, para manter o histórico do projeto legível.

## Código de Conduta

Ao contribuir, você concorda em seguir o [Código de Conduta](CODE_OF_CONDUCT.md) do projeto.
