import { useState } from 'react'
import Display from '../components/Display'
import Teclado from '../components/Teclado'
import SeletorModo from '../components/SeletorModo'
import BarraJanela from '../components/BarraJanela'
import { useCalculadora } from '../hooks/useCalculadora'
import { useKeyboard } from '../hooks/useKeyboard'
import estilos from './Home.module.css'

function Home() {
  const { expressao, visor, erro, carregando, modoAngular, tratarTecla } = useCalculadora()
  const [teclaFisicaAtiva, setTeclaFisicaAtiva] = useState(null)
  const [modoCalculadora, setModoCalculadora] = useState('BASICA')

  useKeyboard((tecla) => {
    setTeclaFisicaAtiva(tecla.acao)
    tratarTecla(tecla)
    setTimeout(() => setTeclaFisicaAtiva(null), 130)
  })

  function alternarModoCalculadora(novoModo) {
    setModoCalculadora(novoModo)
    window.calculadoraDesktop?.setModo(novoModo)
  }

  return (
    <div className={estilos.calculadora}>
      <BarraJanela />
      <Display expressao={expressao} visor={visor} erro={erro} carregando={carregando} />
      <Teclado
        modo={modoCalculadora}
        onTecla={tratarTecla}
        modoAngular={modoAngular}
        teclaFisicaAtiva={teclaFisicaAtiva}
      />
      <SeletorModo modo={modoCalculadora} aoAlternar={alternarModoCalculadora} />
    </div>
  )
}

export default Home
