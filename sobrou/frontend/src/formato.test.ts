import { describe, expect, it } from 'vitest'
import { dataCurta, lerValor, mudarMes } from './formato'

describe('lerValor', () => {
  it('entende os jeitos comuns de escrever dinheiro', () => {
    expect(lerValor('25')).toBe(25)
    expect(lerValor('25,90')).toBe(25.9)
    expect(lerValor('R$ 1.250,90')).toBe(1250.9)
    expect(lerValor('1.000')).toBe(1000)
    expect(lerValor('25.90')).toBe(25.9)
  })
  it('recusa o que não é valor', () => {
    expect(lerValor('')).toBeNull()
    expect(lerValor('abc')).toBeNull()
    expect(lerValor('1,234')).toBeNull()
  })
})

describe('datas', () => {
  it('não muda o dia por causa do fuso e vira o ano', () => {
    expect(dataCurta('2027-01-01')).toBe('1 jan')
    expect(mudarMes('2027-01', -1)).toBe('2026-12')
  })
})
