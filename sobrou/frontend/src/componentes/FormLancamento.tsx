import { useState, type FormEvent } from 'react'
import { api } from '../api'
import { lerValor, valorParaCampo } from '../formato'
import type { Categoria, Conta, Rascunho, Tipo } from '../tipos'

export interface Inicial extends Rascunho { id?: number }

/** Serve para lançar, conferir o que a frase virou e editar. */
export default function FormLancamento({ inicial, contas, categorias, hoje, salvo, cancelar }: {
  inicial: Inicial; contas: Conta[]; categorias: Categoria[]; hoje: string; salvo: () => void; cancelar: () => void
}) {
  const [tipo, setTipo] = useState<Tipo>(inicial.tipo)
  const [descricao, setDescricao] = useState(inicial.descricao)
  const [valor, setValor] = useState(valorParaCampo(inicial.valor))
  const [data, setData] = useState(inicial.data)
  const [contaId, setContaId] = useState(inicial.contaId ?? contas[0]?.id)
  const [categoriaId, setCategoriaId] = useState(inicial.categoriaId)
  const [erro, setErro] = useState('')
  const [enviando, setEnviando] = useState(false)

  const opcoes = categorias.filter((c) => c.tipo === tipo)
  const categoria = opcoes.find((c) => c.id === categoriaId) ?? opcoes[opcoes.length - 1]

  async function salvar(evento: FormEvent) {
    evento.preventDefault()
    const numero = lerValor(valor)
    if (numero === null || numero <= 0) return setErro('Informe um valor, por exemplo 25,90.')
    setEnviando(true)
    try {
      const corpo = { tipo, descricao: descricao.trim() || categoria.nome, valor: numero, data, contaId, categoriaId: categoria.id }
      await api(inicial.id ? `/lancamentos/${inicial.id}` : '/lancamentos', inicial.id ? 'PUT' : 'POST', corpo)
      salvo()
    } catch (e) {
      setErro((e as Error).message)
      setEnviando(false)
    }
  }

  return (
    <form className="formulario" onSubmit={salvar} noValidate>
      {inicial.avisos.map((aviso) => <p key={aviso} className="aviso">{aviso}</p>)}
      <div className="alternar" role="group" aria-label="Tipo">
        <button type="button" aria-pressed={tipo === 'GASTO'} onClick={() => setTipo('GASTO')}>Gasto</button>
        <button type="button" aria-pressed={tipo === 'ENTRADA'} onClick={() => setTipo('ENTRADA')}>Entrada</button>
      </div>
      <label>Valor (R$)
        <input inputMode="decimal" value={valor} onChange={(e) => setValor(e.target.value)} placeholder="0,00" />
      </label>
      <label>Descrição
        <input value={descricao} maxLength={80} onChange={(e) => setDescricao(e.target.value)} />
      </label>
      <label>Categoria
        <select value={categoria?.id} onChange={(e) => setCategoriaId(Number(e.target.value))}>
          {opcoes.map((c) => <option key={c.id} value={c.id}>{c.nome}</option>)}
        </select>
      </label>
      <label>Conta
        <select value={contaId} onChange={(e) => setContaId(Number(e.target.value))}>
          {contas.map((c) => <option key={c.id} value={c.id}>{c.nome}</option>)}
        </select>
      </label>
      <label>Data
        <input type="date" value={data} max={hoje} onChange={(e) => setData(e.target.value)} />
      </label>
      {erro && <p className="erro" role="alert">{erro}</p>}
      <div className="acoes">
        <button type="button" className="botao claro" onClick={cancelar}>Cancelar</button>
        <button className="botao" disabled={enviando}>Salvar</button>
      </div>
    </form>
  )
}
