import { useCallback, useEffect, useState } from 'react'
import { CalendarCheck, ChartDonut, ListBullets, Plus, SlidersHorizontal } from '@phosphor-icons/react'
import { api } from './api'
import { dataCurta, reais } from './formato'
import type { Categoria, Conta, ContaFixa, Lancamento, Resumo } from './tipos'
import FormLancamento, { type Inicial } from './componentes/FormLancamento'
import Modal, { Confirmar } from './componentes/Modal'
import Ajustes from './paginas/Ajustes'
import Extrato from './paginas/Extrato'
import Fixas from './paginas/Fixas'
import Inicio from './paginas/Inicio'

const PAGINAS = [
  { id: 'inicio', nome: 'Início', Icone: ChartDonut },
  { id: 'extrato', nome: 'Extrato', Icone: ListBullets },
  { id: 'fixas', nome: 'Contas fixas', Icone: CalendarCheck },
  { id: 'ajustes', nome: 'Ajustes', Icone: SlidersHorizontal },
] as const

type Pagina = (typeof PAGINAS)[number]['id']
interface Pergunta { titulo: string; texto: string; acao: string; perigo?: boolean; fazer: () => Promise<void> }

const paginaDoEndereco = (): Pagina => PAGINAS.find((p) => `#${p.id}` === window.location.hash)?.id ?? 'inicio'

export default function App() {
  const [pagina, setPagina] = useState<Pagina>(paginaDoEndereco)
  const [dados, setDados] = useState<{ resumo: Resumo; contas: Conta[]; categorias: Categoria[] } | null>(null)
  const [versao, setVersao] = useState(0) // aumenta sempre que algo muda, para recarregar
  const [erro, setErro] = useState('')
  const [form, setForm] = useState<Inicial | null>(null)
  const [pergunta, setPergunta] = useState<Pergunta | null>(null)

  const mudou = useCallback(() => setVersao((v) => v + 1), [])
  const fecharForm = useCallback(() => setForm(null), [])
  const fecharPergunta = useCallback(() => setPergunta(null), [])

  useEffect(() => {
    const ouvir = () => setPagina(paginaDoEndereco())
    window.addEventListener('hashchange', ouvir)
    return () => window.removeEventListener('hashchange', ouvir)
  }, [])

  useEffect(() => {
    let atual = true
    Promise.all([api<Resumo>('/resumo'), api<Conta[]>('/contas'), api<Categoria[]>('/categorias')])
      .then(([resumo, contas, categorias]) => { if (atual) { setDados({ resumo, contas, categorias }); setErro('') } })
      .catch((e: Error) => { if (atual) setErro(e.message) })
    return () => { atual = false }
  }, [versao])

  async function executar(acao: () => Promise<void>) {
    try {
      await acao()
      setErro('')
      mudou()
    } catch (e) {
      setErro((e as Error).message)
    }
  }

  const pagar = (f: ContaFixa) => setPergunta({
    titulo: 'Marcar como paga?', acao: 'Pagar',
    texto: `Um gasto de ${reais(f.valor)} (${f.nome}) entra no extrato com a data de hoje.`,
    fazer: () => api(`/fixas/${f.id}/pagar`, 'POST'),
  })
  const apagarFixa = (f: ContaFixa) => setPergunta({
    titulo: 'Excluir conta fixa?', acao: 'Excluir', perigo: true,
    texto: `${f.nome} deixa de ser cobrada todo mês. O que já foi pago continua no extrato.`,
    fazer: () => api(`/fixas/${f.id}`, 'DELETE'),
  })
  const apagar = (l: Lancamento) => setPergunta({
    titulo: 'Apagar lançamento?', acao: 'Apagar', perigo: true,
    texto: `${l.descricao}, ${reais(l.valor)}, de ${dataCurta(l.data)}.`,
    fazer: () => api(`/lancamentos/${l.id}`, 'DELETE'),
  })
  const zerar = () => setPergunta({
    titulo: 'Apagar tudo?', acao: 'Apagar tudo', perigo: true,
    texto: 'Lançamentos, contas, contas fixas, meta e limites somem. Não dá para desfazer.',
    fazer: () => api('/dados', 'DELETE'),
  })

  if (!dados) {
    return <main className="carregando">{erro ? <p className="erro" role="alert">{erro}</p> : <p>Carregando…</p>}</main>
  }
  const { resumo, contas, categorias } = dados
  const titulo = PAGINAS.find((p) => p.id === pagina)!.nome

  return (
    <div className="app">
      <nav aria-label="Menu">
        <a className="marca" href="#inicio"><img src="/logo.svg" alt="" width="40" height="40" /><span>Sobrou</span></a>
        {PAGINAS.map(({ id, nome, Icone }) => (
          <a key={id} href={`#${id}`} aria-current={pagina === id ? 'page' : undefined}>
            <Icone size={24} weight={pagina === id ? 'fill' : 'duotone'} aria-hidden="true" /><span>{nome}</span>
          </a>
        ))}
      </nav>
      <main>
        <header className="topo">
          <div>
            <h1>{titulo}</h1>
            <p>Hoje é {dataCurta(resumo.hoje)}. Faltam {resumo.folga.diasRestantes} {resumo.folga.diasRestantes === 1 ? 'dia' : 'dias'} no mês, contando hoje.</p>
          </div>
          <button type="button" className="botao grande" onClick={() => setForm({
            tipo: 'GASTO', descricao: '', valor: null, data: resumo.hoje, contaId: null,
            categoriaId: categorias[0]?.id ?? null, avisos: [],
          })}><Plus size={20} weight="bold" aria-hidden="true" /> Lançar</button>
        </header>
        {resumo.demo && (
          <p className="faixa">Você está vendo dados de exemplo. <button type="button" onClick={zerar}>Começar com os meus</button></p>
        )}
        {erro && <p className="erro" role="alert">{erro}</p>}

        {pagina === 'inicio' && <Inicio resumo={resumo} conferir={(r) => setForm(r)} pagar={pagar} />}
        {pagina === 'extrato' && <Extrato mesInicial={resumo.hoje.slice(0, 7)} versao={versao} apagar={apagar} editar={(l) => setForm({ ...l, avisos: [] })} />}
        {pagina === 'fixas' && <Fixas resumo={resumo} contas={contas} categorias={categorias} mudou={mudou} pagar={pagar} apagar={apagarFixa} />}
        {/* a chave recria os campos depois de "começar do zero" */}
        {pagina === 'ajustes' && <Ajustes key={contas.map((c) => c.id).join()} resumo={resumo} contas={contas} categorias={categorias} mudou={mudou} zerar={zerar} />}
      </main>

      {form && (
        <Modal titulo={form.id ? 'Editar lançamento' : 'Conferir lançamento'} fechar={fecharForm}>
          <FormLancamento inicial={form} contas={contas} categorias={categorias} hoje={resumo.hoje}
            cancelar={fecharForm} salvo={() => { setForm(null); mudou() }} />
        </Modal>
      )}
      {pergunta && <Confirmar {...pergunta} confirmar={() => executar(pergunta.fazer)} fechar={fecharPergunta} />}
    </div>
  )
}
