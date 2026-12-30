import { useState, type FormEvent } from 'react'
import { api } from '../api'
import { lerValor, reais } from '../formato'
import type { Categoria, Conta, ContaFixa, Resumo } from '../tipos'
import ListaFixas from '../componentes/ListaFixas'

export default function Fixas({ resumo, contas, categorias, mudou, pagar, apagar }: {
  resumo: Resumo; contas: Conta[]; categorias: Categoria[]
  mudou: () => void; pagar: (f: ContaFixa) => void; apagar: (f: ContaFixa) => void
}) {
  const gastos = categorias.filter((c) => c.tipo === 'GASTO')
  const [nome, setNome] = useState('')
  const [valor, setValor] = useState('')
  const [dia, setDia] = useState('10')
  const [categoriaId, setCategoriaId] = useState(gastos.find((c) => c.nome === 'Contas')?.id ?? gastos[0]?.id)
  const [contaId, setContaId] = useState(contas[0]?.id)
  const [erro, setErro] = useState('')

  async function criar(evento: FormEvent) {
    evento.preventDefault()
    const numero = lerValor(valor)
    if (numero === null || numero <= 0) return setErro('Informe um valor, por exemplo 99,90.')
    try {
      await api('/fixas', 'POST', { nome, valor: numero, diaVencimento: Number(dia), categoriaId, contaId })
      setNome(''); setValor(''); setErro('')
      mudou()
    } catch (e) {
      setErro((e as Error).message)
    }
  }

  return (
    <div className="grade duas">
      <section className="cartao">
        <h2>Neste mês</h2>
        <p className="apagado">Em aberto: <b>{reais(resumo.folga.fixasEmAberto)}</b>. Esse valor já fica separado da sua cota.</p>
        <ListaFixas itens={resumo.fixas} hoje={resumo.hoje} pagar={pagar} apagar={apagar} />
      </section>
      <section className="cartao">
        <h2>Nova conta fixa</h2>
        <form className="formulario" onSubmit={criar} noValidate>
          <label>Nome<input value={nome} maxLength={40} onChange={(e) => setNome(e.target.value)} placeholder="Internet" /></label>
          <label>Valor (R$)<input inputMode="decimal" value={valor} onChange={(e) => setValor(e.target.value)} placeholder="99,90" /></label>
          <label>Dia do vencimento<input type="number" min={1} max={31} value={dia} onChange={(e) => setDia(e.target.value)} /></label>
          <label>Categoria<select value={categoriaId} onChange={(e) => setCategoriaId(Number(e.target.value))}>
            {gastos.map((c) => <option key={c.id} value={c.id}>{c.nome}</option>)}
          </select></label>
          <label>Sai da conta<select value={contaId} onChange={(e) => setContaId(Number(e.target.value))}>
            {contas.map((c) => <option key={c.id} value={c.id}>{c.nome}</option>)}
          </select></label>
          {erro && <p className="erro" role="alert">{erro}</p>}
          <button className="botao">Adicionar</button>
        </form>
      </section>
    </div>
  )
}
