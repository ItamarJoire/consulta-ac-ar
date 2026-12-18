import { describe, expect, it } from 'vitest'
import { formatarCnpj, rotuloStatus } from './api'

describe('formatação', () => {
  it('formata CNPJ numérico e alfanumérico', () => {
    expect(formatarCnpj('11111111000191')).toBe('11.111.111/0001-91')
    expect(formatarCnpj('12ABC34501DE35')).toBe('12.ABC.345/01DE-35')
  })

  it('gera rótulo legível de status', () => {
    expect(rotuloStatus('EM_CREDENCIAMENTO')).toBe('Em credenciamento')
  })
})
