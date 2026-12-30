import { useEffect, useState } from 'react'
import { CaretLeft, CaretRight, DownloadSimple, MagnifyingGlass } from '@phosphor-icons/react'
import { api } from '../api'
import { mudarMes, nomeDoMes, reais } from '../formato'
import type { Lancamento, Tipo } from '../tipos'
import Lista from '../componentes/Lista'

export default function Extrato({ mesInicial, versao, editar, apagar }: {
  mesInicial: string; versao: number; editar: (l: Lancamento) => void; apagar: (l: Lancamento) => void
}) {
  const [mes, setMes] = useState(mesInicial)
  const [itens, setItens] = useState<Lancamento[]>([])
  const [filtro, setFiltro] = useState<Tipo | ''>('')
  const [busca, setBusca] = useState('')
  const [erro, setErro] = useState('')

  useEffect(() => {
    let atual = true // ignora a resposta de um mês que já não está na tela
    api<Lancamento[]>(`/lancamentos?mes=${mes}`)
      .then((r) => { if (atual) { setItens(r); setErro('') } })
      .catch((e: Error) => { if (atual) setErro(e.message) })
    return () => { atual = false }
  }, [mes, versao])

  const termo = busca.toLocaleLowerCase('pt-BR')
  const visiveis = itens.filter((l) =>
    (!filtro || l.tipo === filtro) && `${l.descricao} ${l.categoria} ${l.conta}`.toLocaleLowerCase('pt-BR').includes(termo))
  const total = visiveis.reduce((soma, l) => soma + Math.round(l.valor * 100) * (l.tipo === 'ENTRADA' ? 1 : -1), 0) / 100

  return (
    <section className="cartao">
      <div className="barra-extrato">
        <div className="mes">
          <button type="button" className="botao-icone" onClick={() => setMes(mudarMes(mes, -1))} aria-label="Mês anterior"><CaretLeft size={20} /></button>
          <h2>{nomeDoMes(mes)}</h2>
          <button type="button" className="botao-icone" onClick={() => setMes(mudarMes(mes, 1))} disabled={mes >= mesInicial} aria-label="Próximo mês"><CaretRight size={20} /></button>
        </div>
        <a className="botao claro" href={`/api/lancamentos.csv?mes=${mes}`}><DownloadSimple size={18} aria-hidden="true" /> Baixar CSV</a>
      </div>
      <div className="filtros">
        <label className="busca"><MagnifyingGlass size={18} aria-hidden="true" />
          <input aria-label="Buscar" value={busca} onChange={(e) => setBusca(e.target.value)} placeholder="Buscar" />
        </label>
        <div className="alternar" role="group" aria-label="Filtrar">
          {([['', 'Tudo'], ['ENTRADA', 'Entradas'], ['GASTO', 'Gastos']] as const).map(([valor, nome]) => (
            <button type="button" key={nome} aria-pressed={filtro === valor} onClick={() => setFiltro(valor)}>{nome}</button>
          ))}
        </div>
        <p>Total na lista: <b>{reais(total)}</b></p>
      </div>
      {erro && <p className="erro" role="alert">{erro}</p>}
      <Lista itens={visiveis} editar={editar} apagar={apagar} />
    </section>
  )
}
