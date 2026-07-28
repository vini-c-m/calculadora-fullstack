import { useState } from 'react'
import Display from '../components/Display'
import Teclado from '../components/Teclado'
import { useCalculadora } from '../hooks/useCalculadora'
import { useKeyboard } from '../hooks/useKeyboard'
import estilos from './Home.module.css'

function Home() {
  const { expressao, visor, erro, carregando, modoAngular, tratarTecla } = useCalculadora()
  const [teclaFisicaAtiva, setTeclaFisicaAtiva] = useState(null)

  useKeyboard((tecla) => {
    setTeclaFisicaAtiva(tecla.acao)
    tratarTecla(tecla)
    setTimeout(() => setTeclaFisicaAtiva(null), 130)
  })

  return (
    <div className={estilos.calculadora}>
      <Display expressao={expressao} visor={visor} erro={erro} carregando={carregando} />
      <Teclado onTecla={tratarTecla} modoAngular={modoAngular} teclaFisicaAtiva={teclaFisicaAtiva} />
    </div>
  )
}

export default Home
