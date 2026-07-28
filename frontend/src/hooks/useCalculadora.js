import { useCallback, useState } from 'react'
import {
  aplicarFuncaoCientifica,
  aplicarFuncaoLogaritmica,
  aplicarFuncaoTrigonometrica,
  calcularExpressao,
} from '../services/calculadoraService'

const SIMBOLOS_OPERADOR = {
  somar: '+',
  subtrair: '−',
  multiplicar: '×',
  dividir: '÷',
}

const CODIGOS_TRIGONOMETRICOS = {
  seno: 'SIN',
  cosseno: 'COS',
  tangente: 'TAN',
}

const CODIGOS_LOGARITMICOS = {
  logaritmo: 'LOG',
  logaritmoNatural: 'LN',
}

const CODIGOS_CIENTIFICOS_UNARIOS = {
  raizQuadrada: 'SQRT',
  raizCubica: 'CBRT',
  valorAbsoluto: 'ABS',
  fatorial: 'FACTORIAL',
}

function formatarResultado(numero) {
  return Number(numero.toFixed(2))
}

export function useCalculadora() {
  const [expressao, setExpressao] = useState('')
  const [visor, setVisor] = useState('0')
  const [erro, setErro] = useState(null)
  const [carregando, setCarregando] = useState(false)
  const [modoAngular, setModoAngular] = useState('DEG')
  const [operacaoBinariaPendente, setOperacaoBinariaPendente] = useState(null)

  const tratarTecla = useCallback(async (tecla) => {
    switch (tecla.acao) {
      case 'limpar':
        setExpressao('')
        setVisor('0')
        setErro(null)
        setOperacaoBinariaPendente(null)
        break

      case 'apagar':
        setErro(null)
        setVisor((atual) => {
          const semUltimoCaractere = atual.slice(0, -1)
          if (semUltimoCaractere === '' || semUltimoCaractere === '-') return '0'
          return semUltimoCaractere
        })
        break

      case 'digito':
        setErro(null)
        setVisor((atual) => {
          if (atual.includes('%')) {
            return tecla.rotulo === '.' ? '0.' : tecla.rotulo
          }
          if (tecla.rotulo === '.') {
            return atual.includes('.') ? atual : `${atual}.`
          }
          if (atual === '0' || atual === '-0') {
            return atual.startsWith('-') ? `-${tecla.rotulo}` : tecla.rotulo
          }
          return atual + tecla.rotulo
        })
        break

      case 'porcentagem':
        setErro(null)
        setVisor((atual) => (atual.includes('%') ? atual : `${atual}%`))
        break

      case 'inverter':
        setErro(null)
        setVisor((atual) => {
          if (atual === '0') return '-0'
          return atual.startsWith('-') ? atual.slice(1) : `-${atual}`
        })
        break

      case 'somar':
      case 'subtrair':
      case 'multiplicar':
      case 'dividir':
        setErro(null)
        setExpressao((atual) => `${atual} ${visor} ${SIMBOLOS_OPERADOR[tecla.acao]}`.trim())
        setVisor('0')
        break

      case 'alternarModoAngular':
        setModoAngular((atual) => (atual === 'DEG' ? 'RAD' : 'DEG'))
        break

      case 'seno':
      case 'cosseno':
      case 'tangente': {
        setErro(null)
        setCarregando(true)
        try {
          const resultado = await aplicarFuncaoTrigonometrica(
            CODIGOS_TRIGONOMETRICOS[tecla.acao],
            Number(visor),
            modoAngular,
          )
          setVisor(String(formatarResultado(resultado)))
        } catch (error) {
          setErro(error.message)
        } finally {
          setCarregando(false)
        }
        break
      }

      case 'logaritmo':
      case 'logaritmoNatural': {
        setErro(null)
        setCarregando(true)
        try {
          const resultado = await aplicarFuncaoLogaritmica(
            CODIGOS_LOGARITMICOS[tecla.acao],
            Number(visor),
          )
          setVisor(String(formatarResultado(resultado)))
        } catch (error) {
          setErro(error.message)
        } finally {
          setCarregando(false)
        }
        break
      }

      case 'raizQuadrada':
      case 'raizCubica':
      case 'valorAbsoluto':
      case 'fatorial': {
        setErro(null)
        setCarregando(true)
        try {
          const resultado = await aplicarFuncaoCientifica(
            CODIGOS_CIENTIFICOS_UNARIOS[tecla.acao],
            Number(visor),
          )
          setVisor(String(formatarResultado(resultado)))
        } catch (error) {
          setErro(error.message)
        } finally {
          setCarregando(false)
        }
        break
      }

      case 'potencia':
        setErro(null)
        setOperacaoBinariaPendente({ codigo: 'POWER', rotulo: tecla.rotulo, operandoA: Number(visor) })
        setExpressao(`${visor} ${tecla.rotulo}`.trim())
        setVisor('0')
        break

      case 'igual':
        if (operacaoBinariaPendente) {
          setErro(null)
          setCarregando(true)
          try {
            const resultado = await aplicarFuncaoCientifica(
              operacaoBinariaPendente.codigo,
              operacaoBinariaPendente.operandoA,
              Number(visor),
            )
            setVisor(String(formatarResultado(resultado)))
            setExpressao('')
          } catch (error) {
            setErro(error.message)
          } finally {
            setCarregando(false)
            setOperacaoBinariaPendente(null)
          }
          break
        }

        if (!expressao && !visor.includes('%')) {
          break
        }
        setErro(null)
        setCarregando(true)
        try {
          const resultado = await calcularExpressao(`${expressao} ${visor}`.trim())
          setVisor(String(formatarResultado(resultado)))
          setExpressao('')
        } catch (error) {
          setErro(error.message)
        } finally {
          setCarregando(false)
        }
        break

      default:
        break
    }
  }, [expressao, visor, modoAngular, operacaoBinariaPendente])

  return { expressao, visor, erro, carregando, modoAngular, tratarTecla }
}
