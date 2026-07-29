# Roadmap

Este roadmap não tem datas — apenas o que já existe, o que está em andamento e o que é
cogitado para o futuro.

## ✅ Concluído

- Operações básicas: soma, subtração, multiplicação e divisão, com tratamento de divisão por
  zero.
- Operações científicas: potência, raiz quadrada, raiz cúbica, valor absoluto, fatorial e
  porcentagem.
- Operações trigonométricas (seno, cosseno, tangente) com alternância de modo angular
  DEG/RAD.
- Operações logarítmicas: logaritmo na base 10 e logaritmo natural.
- Parser de expressões infixas com precedência de operadores, sinal unário e porcentagem
  contextual.
- Interface desktop responsiva, sem rolagem, com atalhos de teclado físico.
- Empacotamento como aplicativo desktop nativo via Electron.
- Suíte de testes automatizados no backend (JUnit 5 + MockMvc) e no frontend (Vitest +
  Testing Library).
- Documentação técnica completa do projeto (este `docs/`, README, arquivos padrão de
  repositório open source).
- **Modos de operação Básica/Científica**, alternados por um botão, sem navegação de página nem
  nova janela — o modo Básico é o padrão, compacto e sem rolagem em notebooks pequenos.
- **Janela desktop frameless com cantos arredondados e sombra próprios**, barra de arrastar e
  controles de minimizar/fechar dedicados.
- **Identidade visual "neon Lakers"** — botões e display com iluminação própria em roxo/dourado,
  em três níveis de intensidade (repouso, hover, pressionado).
- **Formatação de números em pt-BR** (separador de milhar e decimal) na exibição do visor e da
  expressão, sem alterar a lógica de cálculo.
- Screenshots oficiais e GIF de demonstração da aplicação, em `assets/` e no README.

## 🚧 Em desenvolvimento

No momento não há novas funcionalidades em desenvolvimento ativo.

## 🧭 Planejado

Ideias cogitadas para versões futuras, sem compromisso de prazo:

- **Histórico** de cálculos realizados.
- **Memória** (M+, M-, MR, MC), como em calculadoras físicas.
- **Temas** alternativos de interface (além do tema escuro atual).
- **Mais funções científicas** (ex.: funções trigonométricas inversas, exponenciais).
- **Estatística** básica (média, desvio padrão, somatórios).
- **Conversões** de unidades.
- **Internacionalização** (i18n) da interface, hoje inteiramente em português.
