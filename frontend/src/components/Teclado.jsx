import { TECLAS } from '../config/teclado'
import Botao from './Botao'
import estilos from './Teclado.module.css'

function Teclado({ onTecla, modoAngular, teclaFisicaAtiva }) {
  return (
    <div className={estilos.teclado} role="group" aria-label="Teclado da calculadora">
      {TECLAS.map((tecla, indice) => {
        const rotulo = tecla.acao === 'alternarModoAngular' ? modoAngular : tecla.rotulo
        return (
          <Botao
            key={`${tecla.acao}-${tecla.rotulo}-${indice}`}
            tecla={tecla}
            rotulo={rotulo}
            onClick={onTecla}
            ativa={tecla.acao === teclaFisicaAtiva}
          />
        )
      })}
    </div>
  )
}

export default Teclado
