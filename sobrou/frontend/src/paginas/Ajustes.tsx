import { useState, type FormEvent } from 'react'
import { api } from '../api'
import { lerValor, reais, valorParaCampo } from '../formato'
import type { Categoria, Conta, Resumo } from '../tipos'
import Icone from '../componentes/Icone'

/** Um campo de dinheiro com botão de salvar. */
function CampoValor({ rotulo, inicial, vazioOk, salvar }: {
  rotulo: string; inicial: number | null; vazioOk?: boolean; salvar: (valor: number | null) => Promise<void>
}) {
  const [texto, setTexto] = useState(valorParaCampo(inicial))
  const [estado, setEstado] = useState<{ ok: boolean; texto: string } | null>(null)

  async function enviar(evento: FormEvent) {
    evento.preventDefault()
    const valor = texto.trim() === '' && vazioOk ? null : lerValor(texto)
    if (valor === null && !(vazioOk && texto.trim() === '')) return setEstado({ ok: false, texto: 'Valor inválido.' })
    try {
      await salvar(valor)
      setEstado({ ok: true, texto: 'Salvo.' })
    } catch (e) {
      setEstado({ ok: false, texto: (e as Error).message })
    }
  }

  return (
    <form className="campo-valor" onSubmit={enviar}>
      <input aria-label={rotulo} inputMode="decimal" value={texto} placeholder={vazioOk ? 'sem limite' : '0,00'}
        onChange={(e) => { setTexto(e.target.value); setEstado(null) }} />
      <button className="botao pequeno claro">Salvar</button>
      {estado && <span className={estado.ok ? 'mais' : 'atrasada'} role="status">{estado.texto}</span>}
    </form>
  )
}

export default function Ajustes({ resumo, contas, categorias, mudou, zerar }: {
  resumo: Resumo; contas: Conta[]; categorias: Categoria[]; mudou: () => void; zerar: () => void
}) {
  const [nome, setNome] = useState('')
  const [erro, setErro] = useState('')

  async function criarConta(evento: FormEvent) {
    evento.preventDefault()
    try {
      await api('/contas', 'POST', { nome, saldoInicial: 0 })
      setNome(''); setErro('')
      mudou()
    } catch (e) {
      setErro((e as Error).message)
    }
  }

  return (
    <div className="grade duas">
      <section className="cartao">
        <h2>Quanto guardar por mês</h2>
        <p className="apagado">Esse dinheiro fica fora do que você pode gastar.</p>
        <CampoValor rotulo="Meta para guardar" inicial={resumo.folga.meta}
          salvar={async (v) => { await api('/meta', 'PUT', { valor: v }); mudou() }} />

        <h2>Contas</h2>
        <p className="apagado">O campo é o saldo inicial, o que havia antes do primeiro lançamento.</p>
        {contas.map((c) => (
          <div className="ajuste" key={c.id}>
            <div><strong>{c.nome}</strong><span>Agora: {reais(c.saldo)}</span></div>
            <CampoValor rotulo={`Saldo inicial de ${c.nome}`} inicial={c.saldoInicial}
              salvar={async (v) => { await api(`/contas/${c.id}`, 'PUT', { nome: c.nome, saldoInicial: v }); mudou() }} />
          </div>
        ))}
        <form className="linha-campo" onSubmit={criarConta}>
          <input aria-label="Nome da nova conta" value={nome} maxLength={40} onChange={(e) => setNome(e.target.value)} placeholder="Nova conta, ex.: Poupança" />
          <button className="botao">Criar</button>
        </form>
        {erro && <p className="erro" role="alert">{erro}</p>}
      </section>

      <section className="cartao">
        <h2>Limite por categoria</h2>
        <p className="apagado">Deixe vazio para não ter limite.</p>
        {categorias.filter((c) => c.tipo === 'GASTO').map((c) => (
          <div className="ajuste" key={c.id}>
            <Icone nome={c.icone} cor={c.cor} />
            <div><strong>{c.nome}</strong></div>
            <CampoValor rotulo={`Limite de ${c.nome}`} inicial={c.limiteMensal} vazioOk
              salvar={async (v) => { await api(`/categorias/${c.id}/limite`, 'PUT', { limite: v }); mudou() }} />
          </div>
        ))}
      </section>

      <section className="cartao">
        <h2>Começar do zero</h2>
        <p className="apagado">Apaga lançamentos, contas, contas fixas, meta e limites.</p>
        <button type="button" className="botao perigo" onClick={zerar}>Apagar tudo</button>
      </section>
    </div>
  )
}
