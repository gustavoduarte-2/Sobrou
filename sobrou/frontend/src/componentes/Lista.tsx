import { PencilSimple, Trash } from '@phosphor-icons/react'
import { dataCurta, reais } from '../formato'
import type { Lancamento } from '../tipos'
import Icone from './Icone'

export default function Lista({ itens, editar, apagar }: {
  itens: Lancamento[]; editar?: (l: Lancamento) => void; apagar?: (l: Lancamento) => void
}) {
  if (itens.length === 0) return <p className="apagado">Nenhum lançamento por aqui ainda.</p>
  return (
    <ul className="lista">
      {itens.map((l) => (
        <li key={l.id}>
          <Icone nome={l.icone} cor={l.cor} />
          <div className="meio">
            <strong>{l.descricao}</strong>
            <span>{dataCurta(l.data)} · {l.categoria} · {l.conta}</span>
          </div>
          <b className={l.tipo === 'ENTRADA' ? 'valor mais' : 'valor'}>{l.tipo === 'ENTRADA' ? '+' : '−'} {reais(l.valor)}</b>
          {editar && <button type="button" className="botao-icone" onClick={() => editar(l)} aria-label={`Editar ${l.descricao}`}><PencilSimple size={18} /></button>}
          {apagar && <button type="button" className="botao-icone" onClick={() => apagar(l)} aria-label={`Apagar ${l.descricao}`}><Trash size={18} /></button>}
        </li>
      ))}
    </ul>
  )
}
