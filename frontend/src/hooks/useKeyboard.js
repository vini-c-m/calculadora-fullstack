import { useEffect } from 'react'
import { TECLAS } from '../config/teclado'

const TECLA_APAGAR = { rotulo: 'Backspace', tipo: 'funcao', acao: 'apagar' }

function buscarTecla(acao, rotulo) {
  return TECLAS.find((tecla) => tecla.acao === acao && (rotulo === undefined || tecla.rotulo === rotulo))
}

function mapearTeclaFisica(key) {
  if (key >= '0' && key <= '9') return buscarTecla('digito', key)
  if (key === '.') return buscarTecla('digito', '.')
  if (key === '+') return buscarTecla('somar')
  if (key === '-') return buscarTecla('subtrair')
  if (key === '*') return buscarTecla('multiplicar')
  if (key === '/') return buscarTecla('dividir')
  if (key === '%') return buscarTecla('porcentagem')
  if (key === 'Enter' || key === '=') return buscarTecla('igual')
  if (key === 'Backspace') return TECLA_APAGAR
  if (key === 'Escape' || key === 'Delete') return buscarTecla('limpar')
  return undefined
}

export function useKeyboard(onTecla) {
  useEffect(() => {
    function tratarKeyDown(evento) {
      const tecla = mapearTeclaFisica(evento.key)
      if (!tecla) return
      evento.preventDefault()
      onTecla(tecla)
    }

    window.addEventListener('keydown', tratarKeyDown)
    return () => window.removeEventListener('keydown', tratarKeyDown)
  }, [onTecla])
}
