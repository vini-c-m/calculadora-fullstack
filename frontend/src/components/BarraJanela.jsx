import estilos from './BarraJanela.module.css'

function minimizar() {
  window.calculadoraDesktop?.minimizar()
}

function fechar() {
  window.close()
}

function BarraJanela() {
  return (
    <div className={estilos.barra}>
      <div className={estilos.controles}>
        <button
          type="button"
          className={estilos.controle}
          onClick={minimizar}
          aria-label="Minimizar janela"
        >
          −
        </button>
        <button
          type="button"
          className={`${estilos.controle} ${estilos.fechar}`}
          onClick={fechar}
          aria-label="Fechar janela"
        >
          ×
        </button>
      </div>
    </div>
  )
}

export default BarraJanela
