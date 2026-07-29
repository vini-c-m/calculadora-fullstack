export const TECLAS_BASICAS = [
  { rotulo: 'AC', tipo: 'funcao', acao: 'limpar' },
  { rotulo: '+/-', tipo: 'funcao', acao: 'inverter' },
  { rotulo: '%', tipo: 'funcao', acao: 'porcentagem' },
  { rotulo: '÷', tipo: 'operador', acao: 'dividir' },

  { rotulo: '7', tipo: 'numero', acao: 'digito' },
  { rotulo: '8', tipo: 'numero', acao: 'digito' },
  { rotulo: '9', tipo: 'numero', acao: 'digito' },
  { rotulo: '×', tipo: 'operador', acao: 'multiplicar' },

  { rotulo: '4', tipo: 'numero', acao: 'digito' },
  { rotulo: '5', tipo: 'numero', acao: 'digito' },
  { rotulo: '6', tipo: 'numero', acao: 'digito' },
  { rotulo: '−', tipo: 'operador', acao: 'subtrair' },

  { rotulo: '1', tipo: 'numero', acao: 'digito' },
  { rotulo: '2', tipo: 'numero', acao: 'digito' },
  { rotulo: '3', tipo: 'numero', acao: 'digito' },
  { rotulo: '+', tipo: 'operador', acao: 'somar' },

  { rotulo: '0', tipo: 'numero', acao: 'digito', classeExtra: 'botaoZero' },
  { rotulo: '.', tipo: 'numero', acao: 'digito' },
  { rotulo: '=', tipo: 'igual', acao: 'igual' },
]

// Alinhadas linha a linha com as 4 primeiras linhas do grid básico (mesmo princípio das
// calculadoras científicas desktop maduras: colunas extras à esquerda, não fileiras empilhadas).
export const TECLAS_CIENTIFICAS = [
  { rotulo: 'xʸ', tipo: 'funcao', acao: 'potencia' },
  { rotulo: '√x', tipo: 'funcao', acao: 'raizQuadrada' },
  { rotulo: '∛x', tipo: 'funcao', acao: 'raizCubica' },

  { rotulo: 'n!', tipo: 'funcao', acao: 'fatorial' },
  { rotulo: '|x|', tipo: 'funcao', acao: 'valorAbsoluto' },
  { rotulo: 'log', tipo: 'funcao', acao: 'logaritmo' },

  { rotulo: 'ln', tipo: 'funcao', acao: 'logaritmoNatural' },
  { rotulo: 'sin', tipo: 'funcao', acao: 'seno' },
  { rotulo: 'cos', tipo: 'funcao', acao: 'cosseno' },

  { rotulo: 'tan', tipo: 'funcao', acao: 'tangente' },
  { rotulo: 'DEG', tipo: 'funcao', acao: 'alternarModoAngular', classeExtra: 'modoAngular' },
  { rotulo: '⌫', tipo: 'funcao', acao: 'apagar' },
]

export const TECLAS = [...TECLAS_BASICAS, ...TECLAS_CIENTIFICAS]
