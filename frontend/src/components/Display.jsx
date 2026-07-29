import estilos from './Display.module.css'
import { formatarNumeroBR } from '../utils/formatoNumerico'

function renderizarExpressao(expressao) {
  if (!expressao) return ' '

  const tokens = expressao.trim().split(' ').map(formatarNumeroBR)
  const ultimo = tokens.pop()

  if (tokens.length === 0) return <span className={estilos.tokenPendente}>{ultimo}</span>

  return (
    <>
      {tokens.join(' ')} <span className={estilos.tokenPendente}>{ultimo}</span>
    </>
  )
}

function Display({ expressao, visor, erro, carregando }) {
  const valorExibido = carregando ? '...' : erro ?? formatarNumeroBR(visor)

  return (
    <div className={`${estilos.tela} ${erro ? estilos.telaErro : ''}`}>
      <span className={estilos.expressao}>{erro ? ' ' : renderizarExpressao(expressao)}</span>
      <span
        key={valorExibido}
        data-testid="tela-valor"
        className={`${estilos.valor} ${estilos.valorAnimado}`}
      >
        {valorExibido}
      </span>
    </div>
  )
}

export default Display
