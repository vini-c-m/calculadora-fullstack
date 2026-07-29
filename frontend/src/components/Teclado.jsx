import { TECLAS_BASICAS, TECLAS_CIENTIFICAS } from '../config/teclado'
import Botao from './Botao'
import estilos from './Teclado.module.css'

function Teclado({ modo, onTecla, modoAngular, teclaFisicaAtiva }) {
  const cientifica = modo === 'CIENTIFICA'

  return (
    <div className={estilos.corpo}>
      <div
        className={`${estilos.painelCientifico} ${cientifica ? estilos.painelCientificoAberto : ''}`}
        role="group"
        aria-label="Funções científicas"
        aria-hidden={!cientifica}
        inert={!cientifica || undefined}
      >
        {TECLAS_CIENTIFICAS.map((tecla, indice) => {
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

      <div className={estilos.painelBasico} role="group" aria-label="Teclado numérico">
        {TECLAS_BASICAS.map((tecla, indice) => (
          <Botao
            key={`${tecla.acao}-${tecla.rotulo}-${indice}`}
            tecla={tecla}
            rotulo={tecla.rotulo}
            onClick={onTecla}
            ativa={tecla.acao === teclaFisicaAtiva}
          />
        ))}
      </div>
    </div>
  )
}

export default Teclado
