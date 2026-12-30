export type Tipo = 'GASTO' | 'ENTRADA'

export interface Conta { id: number; nome: string; saldoInicial: number; saldo: number }
export interface Categoria {
  id: number; nome: string; tipo: Tipo; icone: string; cor: string; palavras: string; limiteMensal: number | null
}
export interface Lancamento {
  id: number; tipo: Tipo; descricao: string; valor: number; data: string
  contaId: number; conta: string; categoriaId: number; categoria: string; icone: string; cor: string; fixa: boolean
}
export interface ContaFixa {
  id: number; nome: string; valor: number; diaVencimento: number; contaId: number; categoriaId: number
  icone: string; cor: string; vencimento: string; paga: boolean
}
export interface Folga {
  saldo: number; fixasEmAberto: number; meta: number; livre: number
  diasRestantes: number; cotaDoDia: number; gastoHoje: number; restaHoje: number
}
export interface Resumo {
  hoje: string; mes: string; mesAtual: boolean; saldo: number; entradas: number; gastos: number; folga: Folga
  categorias: { id: number; nome: string; icone: string; cor: string; total: number; limite: number | null }[]
  historico: { data: string; saldo: number }[]
  recentes: Lancamento[]
  fixas: ContaFixa[]
  demo: boolean
}
export interface Rascunho {
  tipo: Tipo; descricao: string; valor: number | null; data: string
  contaId: number | null; categoriaId: number | null; avisos: string[]
}
export interface Simulacao {
  veredito: 'CABE_HOJE' | 'APERTA' | 'NAO_CABE'; antesPorDia: number; depoisPorDia: number; falta: number; frase: string
}
