import { dataCurta, reais } from '../formato'
import type { ContaFixa, Rascunho, Resumo } from '../tipos'
import GraficoSaldo from '../componentes/GraficoSaldo'
import Icone from '../componentes/Icone'
import LancarFrase from '../componentes/LancarFrase'
import Lista from '../componentes/Lista'
import ListaFixas from '../componentes/ListaFixas'
import PossoComprar from '../componentes/PossoComprar'

export default function Inicio({ resumo, conferir, pagar }: {
  resumo: Resumo; conferir: (r: Rascunho) => void; pagar: (f: ContaFixa) => void
}) {
  const { folga } = resumo
  // parte da cota de hoje que ainda não foi usada (0 a 1), para desenhar o anel
  const parte = folga.cotaDoDia > 0 ? Math.max(0, Math.min(1, folga.restaHoje / folga.cotaDoDia)) : 0
  const passou = folga.restaHoje < 0
  const [ano, mes] = resumo.hoje.split('-').map(Number)
  const ultimoDia = `${resumo.mes}-${new Date(ano, mes, 0).getDate()}`
  const emAberto = resumo.fixas.filter((f) => !f.paga)

  return (
    <div className="grade inicio">
      <section className="cartao destaque">
        <h2>{passou ? 'Hoje você passou da cota em' : 'Hoje você ainda pode gastar'}</h2>
        <div className="destaque-meio">
          <p className={passou ? 'numero menos' : 'numero'} data-testid="resta-hoje">{reais(Math.abs(folga.restaHoje))}</p>
          <svg className="anel" viewBox="0 0 120 120" role="img" aria-label={`${Math.round(parte * 100)}% da cota de hoje disponível`}>
            <circle cx="60" cy="60" r="50" fill="none" stroke="#282b35" strokeWidth="10" />
            <circle cx="60" cy="60" r="50" fill="none" stroke="#e1fd32" strokeWidth="10"
              strokeDasharray={`${(parte * 314.16).toFixed(1)} 314.16`} transform="rotate(-90 60 60)" opacity={parte ? 1 : 0} />
            <text x="60" y="62" textAnchor="middle" fill="#f3f4f0">{Math.round(parte * 100)}%</text>
            <text x="60" y="80" textAnchor="middle" fill="#8b8fa0" className="miudo">de hoje</text>
          </svg>
        </div>
        <p>
          {folga.livre <= 0
            ? 'O dinheiro do mês já está todo comprometido.'
            : `Sua cota é de ${reais(folga.cotaDoDia)} por dia até ${dataCurta(ultimoDia)}.`}
        </p>
        <dl>
          <div><dt>Saldo</dt><dd>{reais(folga.saldo)}</dd></div>
          <div><dt>Contas a pagar</dt><dd>− {reais(folga.fixasEmAberto)}</dd></div>
          <div><dt>Guardado</dt><dd>− {reais(folga.meta)}</dd></div>
          <div><dt>Livre no mês</dt><dd>{reais(folga.livre)}</dd></div>
        </dl>
      </section>

      <section className="cartao saldo-dia">
        <h2>Seu saldo dia a dia</h2>
        <GraficoSaldo pontos={resumo.historico} />
      </section>

      <section className="cartao meses">
        <div><span>Entrou no mês</span><b className="mais">{reais(resumo.entradas)}</b></div>
        <div><span>Saiu no mês</span><b className="menos">{reais(resumo.gastos)}</b></div>
        <div><span>Saldo agora</span><b>{reais(resumo.saldo)}</b></div>
      </section>

      <LancarFrase conferir={conferir} />
      <PossoComprar />

      <div className="coluna">
      <section className="cartao">
        <h2>Para onde está indo</h2>
        {resumo.categorias.length === 0 && <p className="apagado">Os gastos do mês aparecem aqui.</p>}
        <ul className="barras">
          {resumo.categorias.slice(0, 6).map((c) => {
            const base = c.limite ?? resumo.gastos
            const largura = base > 0 ? Math.min(100, (c.total / base) * 100) : 0
            const estourou = c.limite !== null && c.total > c.limite
            return (
              <li key={c.id}>
                <Icone nome={c.icone} cor={c.cor} />
                <div>
                  <p><strong>{c.nome}</strong><span className={estourou ? 'atrasada' : ''}>{reais(c.total)}{c.limite !== null && ` de ${reais(c.limite)}`}</span></p>
                  <div className="trilho"><i style={{ width: `${largura}%`, background: estourou ? '#ff7a6b' : c.cor }} /></div>
                </div>
              </li>
            )
          })}
        </ul>
      </section>

      <section className="cartao">
        <h2>Contas a pagar</h2>
        {emAberto.length === 0
          ? <p className="apagado">Nada em aberto neste mês.</p>
          : <ListaFixas itens={emAberto} hoje={resumo.hoje} pagar={pagar} />}
      </section>

      </div>

      <section className="cartao">
        <h2>Últimos lançamentos</h2>
        <Lista itens={resumo.recentes} />
      </section>
    </div>
  )
}
