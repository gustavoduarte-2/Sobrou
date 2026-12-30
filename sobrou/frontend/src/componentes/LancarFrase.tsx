import { useState, type FormEvent } from 'react'
import { ArrowRight, ChatCircleText } from '@phosphor-icons/react'
import { api } from '../api'
import type { Rascunho } from '../tipos'

const EXEMPLOS = ['gastei 18,50 no lanche', 'paguei 80 de gasolina ontem', 'recebi 350 de freela']

export default function LancarFrase({ conferir }: { conferir: (r: Rascunho) => void }) {
  const [frase, setFrase] = useState('')
  const [erro, setErro] = useState('')

  async function enviar(evento: FormEvent) {
    evento.preventDefault()
    setErro('')
    try {
      conferir(await api<Rascunho>('/lancamentos/interpretar', 'POST', { frase }))
      setFrase('')
    } catch (e) {
      setErro((e as Error).message)
    }
  }

  return (
    <section className="cartao frase">
      <h2><ChatCircleText size={24} weight="duotone" aria-hidden="true" /> Conte o que aconteceu</h2>
      <form onSubmit={enviar} className="linha-campo">
        <input aria-label="Frase" value={frase} maxLength={200} onChange={(e) => setFrase(e.target.value)}
          placeholder="gastei 25 no mercado ontem" />
        <button className="botao">Conferir <ArrowRight size={18} weight="bold" aria-hidden="true" /></button>
      </form>
      {erro && <p className="erro" role="alert">{erro}</p>}
      <div className="exemplos">
        {EXEMPLOS.map((e) => <button type="button" key={e} onClick={() => setFrase(e)}>{e}</button>)}
      </div>
    </section>
  )
}
