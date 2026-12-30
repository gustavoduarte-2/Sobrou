import { CheckCircle, Trash } from '@phosphor-icons/react'
import { dataCurta, reais } from '../formato'
import type { ContaFixa } from '../tipos'
import Icone from './Icone'

export default function ListaFixas({ itens, hoje, pagar, apagar }: {
  itens: ContaFixa[]; hoje: string; pagar: (f: ContaFixa) => void; apagar?: (f: ContaFixa) => void
}) {
  if (itens.length === 0) return <p className="apagado">Nenhuma conta fixa cadastrada.</p>
  return (
    <ul className="lista">
      {itens.map((f) => (
        <li key={f.id}>
          <Icone nome={f.icone} cor={f.cor} />
          <div className="meio">
            <strong>{f.nome}</strong>
            <span className={!f.paga && f.vencimento < hoje ? 'atrasada' : ''}>
              {f.paga ? 'Paga neste mês' : f.vencimento < hoje ? `Venceu em ${dataCurta(f.vencimento)}` : `Vence em ${dataCurta(f.vencimento)}`}
            </span>
          </div>
          <b className="valor">{reais(f.valor)}</b>
          {f.paga
            ? <CheckCircle size={26} weight="duotone" className="pago" aria-label="Paga" />
            : <button type="button" className="botao pequeno" onClick={() => pagar(f)}>Pagar</button>}
          {apagar && <button type="button" className="botao-icone" onClick={() => apagar(f)} aria-label={`Excluir ${f.nome}`}><Trash size={18} /></button>}
        </li>
      ))}
    </ul>
  )
}
