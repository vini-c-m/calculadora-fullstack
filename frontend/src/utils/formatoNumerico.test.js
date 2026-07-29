import { describe, expect, it } from 'vitest'
import { formatarNumeroBR } from './formatoNumerico'

describe('formatarNumeroBR', () => {
  it('mantém números pequenos sem separador de milhar', () => {
    expect(formatarNumeroBR('0')).toBe('0')
    expect(formatarNumeroBR('7')).toBe('7')
    expect(formatarNumeroBR('999')).toBe('999')
  })

  it('agrupa milhar, milhão e bilhão com ponto', () => {
    expect(formatarNumeroBR('1000')).toBe('1.000')
    expect(formatarNumeroBR('10000')).toBe('10.000')
    expect(formatarNumeroBR('1000000')).toBe('1.000.000')
    expect(formatarNumeroBR('1000000000')).toBe('1.000.000.000')
  })

  it('troca o ponto decimal por vírgula', () => {
    expect(formatarNumeroBR('1234.56')).toBe('1.234,56')
    expect(formatarNumeroBR('3.141592')).toBe('3,141592')
    expect(formatarNumeroBR('0.5')).toBe('0,5')
  })

  it('preserva o sinal de negativo', () => {
    expect(formatarNumeroBR('-5000')).toBe('-5.000')
    expect(formatarNumeroBR('-0.5')).toBe('-0,5')
    expect(formatarNumeroBR('-0')).toBe('-0')
  })

  it('preserva o sufixo de porcentagem', () => {
    expect(formatarNumeroBR('50%')).toBe('50%')
    expect(formatarNumeroBR('1000%')).toBe('1.000%')
  })

  it('lida com estados parciais de digitação sem arredondar', () => {
    expect(formatarNumeroBR('123.')).toBe('123,')
    expect(formatarNumeroBR('1000.')).toBe('1.000,')
    expect(formatarNumeroBR('1000.50')).toBe('1.000,50')
  })

  it('devolve strings vazias ou não numéricas sem alterar', () => {
    expect(formatarNumeroBR('')).toBe('')
    expect(formatarNumeroBR('Não é possível dividir por zero.')).toBe(
      'Não é possível dividir por zero.',
    )
  })
})
