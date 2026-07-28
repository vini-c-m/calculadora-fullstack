import axios from 'axios'

const api = axios.create({
  baseURL: 'http://localhost:8080',
})

function extrairMensagemErro(error) {
  return error.response?.data?.erro ?? 'Erro ao comunicar com o servidor.'
}

export async function aplicarFuncaoTrigonometrica(codigo, valor, modoAngular) {
  try {
    const response = await api.post('/api/calculadora/executar', {
      codigo,
      operandos: [valor],
      modoAngular,
    })
    return response.data.resultado
  } catch (error) {
    throw new Error(extrairMensagemErro(error))
  }
}

export async function aplicarFuncaoLogaritmica(codigo, valor) {
  try {
    const response = await api.post('/api/calculadora/executar', {
      codigo,
      operandos: [valor],
    })
    return response.data.resultado
  } catch (error) {
    throw new Error(extrairMensagemErro(error))
  }
}

export async function aplicarFuncaoCientifica(codigo, ...operandos) {
  try {
    const response = await api.post('/api/calculadora/executar', {
      codigo,
      operandos,
    })
    return response.data.resultado
  } catch (error) {
    throw new Error(extrairMensagemErro(error))
  }
}

export async function calcularExpressao(expressao) {
  try {
    const response = await api.post('/api/calculadora/calcular', { expressao })
    return response.data.resultado
  } catch (error) {
    throw new Error(extrairMensagemErro(error))
  }
}
