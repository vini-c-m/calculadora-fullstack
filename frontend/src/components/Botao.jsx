import estilos from './Botao.module.css'

function Botao({ tecla, rotulo, onClick, ativa }) {
  const classeExtra = tecla.classeExtra ? estilos[tecla.classeExtra] : ''

  return (
    <button
      type="button"
      className={`${estilos.botao} ${estilos[tecla.tipo]} ${classeExtra} ${ativa ? estilos.pressionada : ''}`}
      aria-label={rotulo}
      onClick={() => onClick(tecla)}
    >
      {rotulo}
    </button>
  )
}

export default Botao
