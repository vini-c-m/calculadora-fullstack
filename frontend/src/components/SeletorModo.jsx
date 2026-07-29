import estilos from './SeletorModo.module.css'

function SeletorModo({ modo, aoAlternar }) {
  const cientifica = modo === 'CIENTIFICA'
  const rotulo = cientifica ? '◄ Básica' : 'Científica ►'
  const proximoModo = cientifica ? 'BASICA' : 'CIENTIFICA'

  return (
    <button
      type="button"
      className={estilos.seletor}
      onClick={() => aoAlternar(proximoModo)}
      aria-label={rotulo}
    >
      {rotulo}
    </button>
  )
}

export default SeletorModo
