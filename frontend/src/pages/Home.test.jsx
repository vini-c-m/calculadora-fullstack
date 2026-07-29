import { fireEvent, render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import Home from './Home'
import {
  aplicarFuncaoCientifica,
  aplicarFuncaoLogaritmica,
  aplicarFuncaoTrigonometrica,
  calcularExpressao,
} from '../services/calculadoraService'

vi.mock('../services/calculadoraService', () => ({
  calcularExpressao: vi.fn(),
  aplicarFuncaoTrigonometrica: vi.fn(),
  aplicarFuncaoLogaritmica: vi.fn(),
  aplicarFuncaoCientifica: vi.fn(),
}))

function valorDoVisor(container) {
  return container.querySelector('[data-testid="tela-valor"]').textContent
}

async function abrirModoCientifico(user) {
  await user.click(screen.getByRole('button', { name: 'Científica ►' }))
}

beforeEach(() => {
  calcularExpressao.mockReset()
  aplicarFuncaoTrigonometrica.mockReset()
  aplicarFuncaoLogaritmica.mockReset()
  aplicarFuncaoCientifica.mockReset()
})

describe('Home', () => {
  it('digita numeros clicando nos botoes do teclado', async () => {
    const user = userEvent.setup()
    const { container } = render(<Home />)

    await user.click(screen.getByRole('button', { name: '7' }))
    await user.click(screen.getByRole('button', { name: '8' }))

    expect(valorDoVisor(container)).toBe('78')
  })

  it('digita numeros usando o teclado fisico', () => {
    const { container } = render(<Home />)

    fireEvent.keyDown(window, { key: '4' })
    fireEvent.keyDown(window, { key: '2' })

    expect(valorDoVisor(container)).toBe('42')
  })

  it('combina clique e teclado fisico para montar e resolver uma expressao', async () => {
    calcularExpressao.mockResolvedValueOnce(10)
    const user = userEvent.setup()
    const { container } = render(<Home />)

    await user.click(screen.getByRole('button', { name: '7' }))
    fireEvent.keyDown(window, { key: '+' })
    await user.click(screen.getByRole('button', { name: '3' }))
    fireEvent.keyDown(window, { key: 'Enter' })

    await waitFor(() => expect(calcularExpressao).toHaveBeenCalledWith('7 + 3'))
    await waitFor(() => expect(valorDoVisor(container)).toBe('10'))
  })

  it('apaga o ultimo caractere do visor com Backspace', async () => {
    const user = userEvent.setup()
    const { container } = render(<Home />)

    await user.click(screen.getByRole('button', { name: '5' }))
    await user.click(screen.getByRole('button', { name: '6' }))
    fireEvent.keyDown(window, { key: 'Backspace' })

    expect(valorDoVisor(container)).toBe('5')
  })

  it('limpa o visor e a expressao com Escape', async () => {
    const user = userEvent.setup()
    const { container } = render(<Home />)

    await user.click(screen.getByRole('button', { name: '5' }))
    await user.click(screen.getByRole('button', { name: '+' }))
    await user.click(screen.getByRole('button', { name: '3' }))
    fireEvent.keyDown(window, { key: 'Escape' })

    expect(valorDoVisor(container)).toBe('0')
    expect(screen.queryByText('5 +')).not.toBeInTheDocument()
  })

  it('inverte o sinal do visor com o botao +/-', async () => {
    const user = userEvent.setup()
    const { container } = render(<Home />)

    await user.click(screen.getByRole('button', { name: '5' }))
    await user.click(screen.getByRole('button', { name: '+/-' }))

    expect(valorDoVisor(container)).toBe('-5')
  })

  it('exibe a mensagem de erro quando o backend rejeita o calculo', async () => {
    calcularExpressao.mockRejectedValueOnce(new Error('Não é possível dividir por zero.'))
    const user = userEvent.setup()
    const { container } = render(<Home />)

    await user.click(screen.getByRole('button', { name: '1' }))
    await user.click(screen.getByRole('button', { name: '÷' }))
    await user.click(screen.getByRole('button', { name: '0' }))
    await user.click(screen.getByRole('button', { name: '=' }))

    await waitFor(() => expect(valorDoVisor(container)).toBe('Não é possível dividir por zero.'))
  })

  describe('modos de operação', () => {
    it('inicia no modo básico, sem os botões de funções científicas', () => {
      render(<Home />)

      expect(screen.getByRole('button', { name: 'Científica ►' })).toBeInTheDocument()
      expect(screen.queryByRole('button', { name: 'sin' })).not.toBeInTheDocument()
      expect(screen.queryByRole('button', { name: 'DEG' })).not.toBeInTheDocument()
      expect(screen.queryByRole('button', { name: 'xʸ' })).not.toBeInTheDocument()
    })

    it('abre o modo científico ao clicar em Científica e volta ao básico ao clicar em ◄ Básica', async () => {
      const user = userEvent.setup()
      render(<Home />)

      await abrirModoCientifico(user)

      expect(screen.getByRole('button', { name: 'sin' })).toBeInTheDocument()
      expect(screen.getByRole('button', { name: '◄ Básica' })).toBeInTheDocument()

      await user.click(screen.getByRole('button', { name: '◄ Básica' }))

      expect(screen.queryByRole('button', { name: 'sin' })).not.toBeInTheDocument()
      expect(screen.getByRole('button', { name: 'Científica ►' })).toBeInTheDocument()
    })

    it('mantém o valor do visor ao alternar entre os modos', async () => {
      const user = userEvent.setup()
      const { container } = render(<Home />)

      await user.click(screen.getByRole('button', { name: '4' }))
      await user.click(screen.getByRole('button', { name: '2' }))
      expect(valorDoVisor(container)).toBe('42')

      await abrirModoCientifico(user)
      expect(valorDoVisor(container)).toBe('42')

      await user.click(screen.getByRole('button', { name: '◄ Básica' }))
      expect(valorDoVisor(container)).toBe('42')
    })
  })

  describe('formatação numérica (pt-BR)', () => {
    it('agrupa milhar no visor enquanto o usuário digita', async () => {
      const user = userEvent.setup()
      const { container } = render(<Home />)

      for (const digito of ['1', '0', '0', '0']) {
        await user.click(screen.getByRole('button', { name: digito }))
      }

      expect(valorDoVisor(container)).toBe('1.000')
    })

    it('formata um resultado negativo com separador de milhar', async () => {
      const user = userEvent.setup()
      const { container } = render(<Home />)

      for (const digito of ['5', '0', '0', '0']) {
        await user.click(screen.getByRole('button', { name: digito }))
      }
      await user.click(screen.getByRole('button', { name: '+/-' }))

      expect(valorDoVisor(container)).toBe('-5.000')
    })
  })

  it('inicia no modo DEG e alterna para RAD ao clicar no seletor', async () => {
    const user = userEvent.setup()
    render(<Home />)
    await abrirModoCientifico(user)

    expect(screen.getByRole('button', { name: 'DEG' })).toBeInTheDocument()

    await user.click(screen.getByRole('button', { name: 'DEG' }))

    expect(screen.getByRole('button', { name: 'RAD' })).toBeInTheDocument()
  })

  it('calcula o seno do valor no visor enviando o modo angular DEG', async () => {
    aplicarFuncaoTrigonometrica.mockResolvedValueOnce(0.5)
    const user = userEvent.setup()
    const { container } = render(<Home />)
    await abrirModoCientifico(user)

    await user.click(screen.getByRole('button', { name: '3' }))
    await user.click(screen.getByRole('button', { name: '0' }))
    await user.click(screen.getByRole('button', { name: 'sin' }))

    await waitFor(() =>
      expect(aplicarFuncaoTrigonometrica).toHaveBeenCalledWith('SIN', 30, 'DEG'),
    )
    await waitFor(() => expect(valorDoVisor(container)).toBe('0,5'))
  })

  it('calcula o cosseno enviando o modo angular RAD apos alternar o seletor', async () => {
    aplicarFuncaoTrigonometrica.mockResolvedValueOnce(1)
    const user = userEvent.setup()
    const { container } = render(<Home />)
    await abrirModoCientifico(user)

    await user.click(screen.getByRole('button', { name: 'DEG' }))
    await user.click(screen.getByRole('button', { name: '0' }))
    await user.click(screen.getByRole('button', { name: 'cos' }))

    await waitFor(() =>
      expect(aplicarFuncaoTrigonometrica).toHaveBeenCalledWith('COS', 0, 'RAD'),
    )
    await waitFor(() => expect(valorDoVisor(container)).toBe('1'))
  })

  it('exibe erro quando o backend rejeita a tangente por ser indefinida', async () => {
    aplicarFuncaoTrigonometrica.mockRejectedValueOnce(
      new Error('A tangente não é definida para este ângulo.'),
    )
    const user = userEvent.setup()
    const { container } = render(<Home />)
    await abrirModoCientifico(user)

    await user.click(screen.getByRole('button', { name: '9' }))
    await user.click(screen.getByRole('button', { name: '0' }))
    await user.click(screen.getByRole('button', { name: 'tan' }))

    await waitFor(() =>
      expect(valorDoVisor(container)).toBe('A tangente não é definida para este ângulo.'),
    )
  })

  it('calcula o log na base 10 do valor no visor', async () => {
    aplicarFuncaoLogaritmica.mockResolvedValueOnce(2)
    const user = userEvent.setup()
    const { container } = render(<Home />)
    await abrirModoCientifico(user)

    await user.click(screen.getByRole('button', { name: '1' }))
    await user.click(screen.getByRole('button', { name: '0' }))
    await user.click(screen.getByRole('button', { name: '0' }))
    await user.click(screen.getByRole('button', { name: 'log' }))

    await waitFor(() => expect(aplicarFuncaoLogaritmica).toHaveBeenCalledWith('LOG', 100))
    await waitFor(() => expect(valorDoVisor(container)).toBe('2'))
  })

  it('calcula o logaritmo natural do valor no visor', async () => {
    aplicarFuncaoLogaritmica.mockResolvedValueOnce(0)
    const user = userEvent.setup()
    const { container } = render(<Home />)
    await abrirModoCientifico(user)

    await user.click(screen.getByRole('button', { name: '1' }))
    await user.click(screen.getByRole('button', { name: 'ln' }))

    await waitFor(() => expect(aplicarFuncaoLogaritmica).toHaveBeenCalledWith('LN', 1))
    await waitFor(() => expect(valorDoVisor(container)).toBe('0'))
  })

  it('exibe erro quando o backend rejeita o log de um valor invalido', async () => {
    aplicarFuncaoLogaritmica.mockRejectedValueOnce(
      new Error('Não é possível calcular logaritmo de valor menor ou igual a zero.'),
    )
    const user = userEvent.setup()
    const { container } = render(<Home />)
    await abrirModoCientifico(user)

    await user.click(screen.getByRole('button', { name: '0' }))
    await user.click(screen.getByRole('button', { name: 'log' }))

    await waitFor(() =>
      expect(valorDoVisor(container)).toBe(
        'Não é possível calcular logaritmo de valor menor ou igual a zero.',
      ),
    )
  })

  it('calcula a raiz quadrada do valor no visor', async () => {
    aplicarFuncaoCientifica.mockResolvedValueOnce(3)
    const user = userEvent.setup()
    const { container } = render(<Home />)
    await abrirModoCientifico(user)

    await user.click(screen.getByRole('button', { name: '9' }))
    await user.click(screen.getByRole('button', { name: '√x' }))

    await waitFor(() => expect(aplicarFuncaoCientifica).toHaveBeenCalledWith('SQRT', 9))
    await waitFor(() => expect(valorDoVisor(container)).toBe('3'))
  })

  it('calcula a raiz cubica do valor no visor', async () => {
    aplicarFuncaoCientifica.mockResolvedValueOnce(3)
    const user = userEvent.setup()
    const { container } = render(<Home />)
    await abrirModoCientifico(user)

    await user.click(screen.getByRole('button', { name: '2' }))
    await user.click(screen.getByRole('button', { name: '7' }))
    await user.click(screen.getByRole('button', { name: '∛x' }))

    await waitFor(() => expect(aplicarFuncaoCientifica).toHaveBeenCalledWith('CBRT', 27))
    await waitFor(() => expect(valorDoVisor(container)).toBe('3'))
  })

  it('calcula o valor absoluto do valor no visor', async () => {
    aplicarFuncaoCientifica.mockResolvedValueOnce(5)
    const user = userEvent.setup()
    const { container } = render(<Home />)
    await abrirModoCientifico(user)

    await user.click(screen.getByRole('button', { name: '5' }))
    await user.click(screen.getByRole('button', { name: '+/-' }))
    await user.click(screen.getByRole('button', { name: '|x|' }))

    await waitFor(() => expect(aplicarFuncaoCientifica).toHaveBeenCalledWith('ABS', -5))
    await waitFor(() => expect(valorDoVisor(container)).toBe('5'))
  })

  it('calcula o fatorial do valor no visor', async () => {
    aplicarFuncaoCientifica.mockResolvedValueOnce(120)
    const user = userEvent.setup()
    const { container } = render(<Home />)
    await abrirModoCientifico(user)

    await user.click(screen.getByRole('button', { name: '5' }))
    await user.click(screen.getByRole('button', { name: 'n!' }))

    await waitFor(() => expect(aplicarFuncaoCientifica).toHaveBeenCalledWith('FACTORIAL', 5))
    await waitFor(() => expect(valorDoVisor(container)).toBe('120'))
  })

  it('calcula a potencia informando base e expoente em duas etapas', async () => {
    aplicarFuncaoCientifica.mockResolvedValueOnce(8)
    const user = userEvent.setup()
    const { container } = render(<Home />)
    await abrirModoCientifico(user)

    await user.click(screen.getByRole('button', { name: '2' }))
    await user.click(screen.getByRole('button', { name: 'xʸ' }))
    await user.click(screen.getByRole('button', { name: '3' }))
    await user.click(screen.getByRole('button', { name: '=' }))

    await waitFor(() => expect(aplicarFuncaoCientifica).toHaveBeenCalledWith('POWER', 2, 3))
    await waitFor(() => expect(valorDoVisor(container)).toBe('8'))
  })

  it('exibe erro quando o backend rejeita a potencia com base negativa e expoente fracionario', async () => {
    aplicarFuncaoCientifica.mockRejectedValueOnce(
      new Error('Não é possível calcular potência de base negativa com expoente fracionário.'),
    )
    const user = userEvent.setup()
    const { container } = render(<Home />)
    await abrirModoCientifico(user)

    await user.click(screen.getByRole('button', { name: '4' }))
    await user.click(screen.getByRole('button', { name: '+/-' }))
    await user.click(screen.getByRole('button', { name: 'xʸ' }))
    await user.click(screen.getByRole('button', { name: '5' }))
    await user.click(screen.getByRole('button', { name: '.' }))
    await user.click(screen.getByRole('button', { name: '5' }))
    await user.click(screen.getByRole('button', { name: '=' }))

    await waitFor(() =>
      expect(valorDoVisor(container)).toBe(
        'Não é possível calcular potência de base negativa com expoente fracionário.',
      ),
    )
  })
})
