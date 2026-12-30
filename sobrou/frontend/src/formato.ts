const moeda = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' })

export const reais = (valor: number) => moeda.format(valor)

/** "2027-01-12" -> "12 jan" (sem new Date(texto), que mudaria o dia pelo fuso). */
export function dataCurta(iso: string): string {
  const [, mes, dia] = iso.split('-').map(Number)
  return `${dia} ${['jan', 'fev', 'mar', 'abr', 'mai', 'jun', 'jul', 'ago', 'set', 'out', 'nov', 'dez'][mes - 1]}`
}

export function nomeDoMes(mes: string): string {
  const [ano, m] = mes.split('-').map(Number)
  const nome = new Intl.DateTimeFormat('pt-BR', { month: 'long' }).format(new Date(ano, m - 1, 1))
  return `${nome.charAt(0).toUpperCase()}${nome.slice(1)} de ${ano}`
}

export function mudarMes(mes: string, passo: number): string {
  const [ano, m] = mes.split('-').map(Number)
  const data = new Date(ano, m - 1 + passo, 1)
  return `${data.getFullYear()}-${String(data.getMonth() + 1).padStart(2, '0')}`
}

/** Aceita "25", "25,90", "1.250,90" e "25.90". Devolve null se não for um valor. */
export function lerValor(texto: string): number | null {
  let limpo = texto.replace(/R\$|\s/g, '')
  if (limpo.includes(',')) limpo = limpo.replace(/\./g, '').replace(',', '.')
  else if (/^-?\d{1,3}(\.\d{3})+$/.test(limpo)) limpo = limpo.replace(/\./g, '')
  return /^-?\d+(\.\d{1,2})?$/.test(limpo) ? Number(limpo) : null
}

export const valorParaCampo = (valor: number | null) => (valor === null ? '' : valor.toFixed(2).replace('.', ','))
