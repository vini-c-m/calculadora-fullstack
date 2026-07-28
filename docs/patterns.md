# Padrões utilizados

Este documento explica os padrões de projeto e princípios aplicados no código e,
principalmente, **por que** cada um foi escolhido — não apenas o que ele é.

## Strategy Pattern (backend)

Cada operação matemática (`SomaOperacao`, `PotenciaOperacao`, `SenoOperacao`, ...) implementa
a interface `Operacao`:

```java
public interface Operacao {
    String getCodigo();
    double executar(double... operandos);
}
```

**Por quê:** sem esse padrão, adicionar uma operação significaria alterar um método gigante
cheio de `if`/`switch` no serviço central — toda mudança arriscaria quebrar operações já
existentes e prontas. Com Strategy, cada operação é uma classe isolada, testável sozinha (veja
os testes unitários em `backend/src/test/java/.../operacao/**`), e o restante do sistema só
depende da interface, nunca das implementações concretas.

Isso também é o que viabiliza o **Open/Closed Principle** (do SOLID): o sistema está aberto
para extensão (nova classe `Operacao`) e fechado para modificação (nada existente precisa
mudar).

A interface `OperacaoAngular` (que estende `Operacao` sem adicionar métodos) é um exemplo de
_marker interface_: ela existe só para sinalizar ao `CalculadoraService` que aquela operação
espera um ângulo, disparando a conversão DEG→RAD antes de chamar `executar`. Isso mantém
`SenoOperacao`/`CossenoOperacao`/`TangenteOperacao` simples — elas sempre recebem radianos,
nunca precisam saber se o usuário escolheu graus.

## Registry Pattern (backend)

`OperacaoRegistry` recebe (via injeção de dependência) a lista de todos os beans `Operacao`
existentes no contexto Spring e monta um mapa `código → operação`:

```java
public OperacaoRegistry(List<Operacao> todasAsOperacoes) {
    // monta o mapa; lança IllegalStateException em caso de código duplicado
}
```

**Por quê:** o Controller e o Service não podem (e não devem) conhecer todas as operações
existentes uma por uma. O Registry inverte essa dependência: cada operação se registra a si
mesma (`@Component` + `getCodigo()`), e o Registry só sabe procurar por um código. Isso é o
que permite que **adicionar uma operação nova nunca exija tocar no Registry, no Service ou no
Controller**.

### Como adicionar uma nova operação

```
1. Criar uma classe em operacao/<categoria>/
        ↓
2. Implementar Operacao (ou OperacaoAngular, se receber um ângulo)
        ↓
3. Anotar com @Component e definir um getCodigo() único
        ↓
4. (Opcional) Adicionar uma tecla em frontend/src/config/teclado.js
   e uma chamada em useCalculadora.js, se a operação precisar de UI
        ↓
Pronto — o OperacaoRegistry descobre a nova classe automaticamente
```

Nenhuma dessas etapas exige alterar `OperacaoRegistry`, `CalculadoraService` ou
`CalculadoraController`.

## Componentização (frontend)

O frontend é dividido em componentes pequenos e de responsabilidade única: `Botao` (um
botão), `Teclado` (a grade de botões), `Display` (o visor) e `Home` (a página que os
conecta). Nenhum componente busca dados sozinho ou conhece a API — apenas `Home`, via o hook
`useCalculadora`, orquestra o fluxo.

**Por quê:** isso torna cada componente reutilizável e testável isoladamente, e mantém a
árvore de renderização previsível — mudar o estilo de um botão nunca exige entender a lógica
de cálculo.

## Hooks (frontend)

A lógica de estado é extraída para hooks (`useCalculadora`, `useKeyboard`) em vez de viver
dentro do componente `Home`.

**Por quê:** `useCalculadora` concentra toda a máquina de estados da calculadora (dígitos,
operadores, funções científicas, modo angular) independentemente de como a entrada chega —
mouse ou teclado físico. Isso é o que permite que `useKeyboard` simplesmente traduza eventos
de teclado para os mesmos objetos de tecla e chame o mesmo `tratarTecla`, sem duplicar
nenhuma regra de negócio da calculadora.

## Separação por camadas

Backend e frontend são organizados em camadas com responsabilidades estritas:

- **Controller** → tradução HTTP, sem lógica.
- **Service** → orquestração (conversão angular, precedência de operadores).
- **Registry** → dispatch por código.
- **Operação** → uma única regra matemática.
- **Componente de UI** → apresentação.
- **Hook** → estado e regras de transição.
- **Service de frontend** (`calculadoraService.js`) → única camada que fala HTTP.

**Por quê:** cada camada pode ser entendida, testada e alterada isoladamente. Um exemplo
concreto: trocar a forma como o modo angular é resolvido (`ModoAngular.fromTexto`) não exige
tocar em nenhuma operação trigonométrica; trocar a biblioteca HTTP do frontend (`axios`) não
exigiria tocar em nenhum componente ou hook, só em `calculadoraService.js`.

## CSS Modules

Cada componente React tem seu próprio arquivo `Componente.module.css`, com classes
escopadas automaticamente pelo build (Vite).

**Por quê:** evita colisão de nomes de classes entre componentes e torna explícito, ao ler
`Botao.jsx`, exatamente quais estilos pertencem a ele (`import estilos from
'./Botao.module.css'`) — sem precisar caçar seletores em uma folha de estilos global.

## SOLID e Clean Code

Os princípios acima se traduzem, na prática, em:

- **S** (Single Responsibility) — cada `Operacao` faz uma conta; cada hook cuida de uma
  responsabilidade; cada componente renderiza uma coisa.
- **O** (Open/Closed) — novas operações são adicionadas sem alterar o Registry/Service/
  Controller.
- **L** (Liskov Substitution) — qualquer `Operacao` (incluindo as `OperacaoAngular`) pode ser
  usada onde a interface `Operacao` é esperada, sem quebrar o `CalculadoraService`.
- **I** (Interface Segregation) — `Operacao` tem só dois métodos; `OperacaoAngular` não
  adiciona métodos, apenas marca um comportamento.
- **D** (Dependency Inversion) — `CalculadoraService` depende da abstração
  `Operacao`/`OperacaoRegistry`, nunca de uma classe concreta como `SomaOperacao`.

Em termos de Clean Code, o projeto prioriza nomes de domínio explícitos em português
(`calcularExpressao`, `operandoInvalido`, `modoAngular`) em vez de abstrações genéricas, e
funções curtas com uma única responsabilidade por método — visível, por exemplo, nos cinco
passos sequenciais e nomeados de `ExpressaoParser.calcular`.
