const SEPARADOR_MILHAR = /\B(?=(\d{3})+(?!\d))/g

// Formata um valor numérico bruto (o mesmo formato que useCalculadora.js guarda e envia ao
// backend: '.' como separador decimal, '%' como sufixo opcional) para exibição em pt-BR — só a
// renderização muda, a string bruta continua sendo a fonte de verdade da lógica de negócio.
// Feito na mão (em vez de Intl.NumberFormat de ponta a ponta) porque precisa preservar estados
// parciais de digitação (ex.: "123." com o ponto decimal ainda sem nada depois) sem arredondar ou
// reescrever dígitos que o usuário ainda está digitando.
export function formatarNumeroBR(bruto) {
  if (bruto === '' || bruto === null || bruto === undefined) return bruto

  const texto = String(bruto)

  const comPercentual = texto.endsWith('%')
  const semPercentual = comPercentual ? texto.slice(0, -1) : texto

  const negativo = semPercentual.startsWith('-')
  const semSinal = negativo ? semPercentual.slice(1) : semPercentual

  const indicePonto = semSinal.indexOf('.')
  const parteInteira = indicePonto === -1 ? semSinal : semSinal.slice(0, indicePonto)
  const parteDecimal = indicePonto === -1 ? null : semSinal.slice(indicePonto + 1)

  const inteiraValida = /^\d*$/.test(parteInteira)
  const decimalValida = parteDecimal === null || /^\d*$/.test(parteDecimal)
  if (!inteiraValida || !decimalValida) return bruto

  let resultado = parteInteira.replace(SEPARADOR_MILHAR, '.')
  if (parteDecimal !== null) resultado += `,${parteDecimal}`
  if (negativo) resultado = `-${resultado}`
  if (comPercentual) resultado += '%'

  return resultado
}
