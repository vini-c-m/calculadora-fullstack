import { renderHook, fireEvent } from '@testing-library/react'
import { describe, expect, it, vi } from 'vitest'
import { useKeyboard } from './useKeyboard'
import { TECLAS } from '../config/teclado'

function teclaPorAcao(acao, rotulo) {
  return TECLAS.find((tecla) => tecla.acao === acao && (rotulo === undefined || tecla.rotulo === rotulo))
}

describe('useKeyboard', () => {
  it('mapeia digitos numericos e ponto decimal', () => {
    const onTecla = vi.fn()
    renderHook(() => useKeyboard(onTecla))

    fireEvent.keyDown(window, { key: '7' })
    expect(onTecla).toHaveBeenCalledWith(teclaPorAcao('digito', '7'))

    fireEvent.keyDown(window, { key: '.' })
    expect(onTecla).toHaveBeenCalledWith(teclaPorAcao('digito', '.'))
  })

  it('mapeia os quatro operadores e a porcentagem', () => {
    const onTecla = vi.fn()
    renderHook(() => useKeyboard(onTecla))

    fireEvent.keyDown(window, { key: '+' })
    expect(onTecla).toHaveBeenCalledWith(teclaPorAcao('somar'))

    fireEvent.keyDown(window, { key: '-' })
    expect(onTecla).toHaveBeenCalledWith(teclaPorAcao('subtrair'))

    fireEvent.keyDown(window, { key: '*' })
    expect(onTecla).toHaveBeenCalledWith(teclaPorAcao('multiplicar'))

    fireEvent.keyDown(window, { key: '/' })
    expect(onTecla).toHaveBeenCalledWith(teclaPorAcao('dividir'))

    fireEvent.keyDown(window, { key: '%' })
    expect(onTecla).toHaveBeenCalledWith(teclaPorAcao('porcentagem'))
  })

  it('mapeia Enter e = para a tecla de igual', () => {
    const onTecla = vi.fn()
    renderHook(() => useKeyboard(onTecla))

    fireEvent.keyDown(window, { key: 'Enter' })
    fireEvent.keyDown(window, { key: '=' })

    expect(onTecla).toHaveBeenNthCalledWith(1, teclaPorAcao('igual'))
    expect(onTecla).toHaveBeenNthCalledWith(2, teclaPorAcao('igual'))
  })

  it('mapeia Backspace para a acao de apagar', () => {
    const onTecla = vi.fn()
    renderHook(() => useKeyboard(onTecla))

    fireEvent.keyDown(window, { key: 'Backspace' })

    expect(onTecla).toHaveBeenCalledWith({ rotulo: 'Backspace', tipo: 'funcao', acao: 'apagar' })
  })

  it('mapeia Escape e Delete para a acao de limpar', () => {
    const onTecla = vi.fn()
    renderHook(() => useKeyboard(onTecla))

    fireEvent.keyDown(window, { key: 'Escape' })
    fireEvent.keyDown(window, { key: 'Delete' })

    expect(onTecla).toHaveBeenNthCalledWith(1, teclaPorAcao('limpar'))
    expect(onTecla).toHaveBeenNthCalledWith(2, teclaPorAcao('limpar'))
  })

  it('ignora teclas sem mapeamento', () => {
    const onTecla = vi.fn()
    renderHook(() => useKeyboard(onTecla))

    fireEvent.keyDown(window, { key: 'ArrowUp' })

    expect(onTecla).not.toHaveBeenCalled()
  })

  it('previne o comportamento padrao apenas para teclas mapeadas', () => {
    const onTecla = vi.fn()
    renderHook(() => useKeyboard(onTecla))

    const eventoMapeado = new KeyboardEvent('keydown', { key: '5', cancelable: true })
    window.dispatchEvent(eventoMapeado)
    expect(eventoMapeado.defaultPrevented).toBe(true)

    const eventoNaoMapeado = new KeyboardEvent('keydown', { key: 'ArrowUp', cancelable: true })
    window.dispatchEvent(eventoNaoMapeado)
    expect(eventoNaoMapeado.defaultPrevented).toBe(false)
  })

  it('remove o listener de teclado ao desmontar', () => {
    const onTecla = vi.fn()
    const { unmount } = renderHook(() => useKeyboard(onTecla))

    unmount()
    fireEvent.keyDown(window, { key: '5' })

    expect(onTecla).not.toHaveBeenCalled()
  })
})
