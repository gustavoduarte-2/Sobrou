import { useState, type FormEvent } from 'react'
import { CheckCircle, Question, Warning, XCircle } from '@phosphor-icons/react'
import { api } from '../api'
import { lerValor, reais } from '../formato'
import type { Simulacao } from '../tipos'

const ICONES = { CABE_HOJE: CheckCircle, APERTA: Warning, NAO_CABE: XCircle }

export default function PossoComprar() {
  const [texto, setTexto] = useState('')
  const [resposta, setResposta] = useState<Simulacao | null>(null)
  const [erro, setErro] = useState('')

  async function simular(evento: FormEvent) {
    evento.preventDefault()
    setErro('')
    setResposta(null)
    const valor = lerValor(texto)
    if (valor === null || valor <= 0) return setErro('Informe o preço, por exemplo 120,00.')
    try {
      setResposta(await api<Simulacao>(`/simular?valor=${valor}`))
    } catch (e) {
      setErro((e as Error).message)
    }
  }

  const Desenho = resposta ? ICONES[resposta.veredito] : null
  return (
    <section className="cartao">
      <h2><Question size={24} weight="duotone" aria-hidden="true" /> Posso comprar?</h2>
      <form onSubmit={simular} className="linha-campo">
        <input aria-label="Preço" inputMode="decimal" value={texto} onChange={(e) => setTexto(e.target.value)} placeholder="Preço, ex.: 120,00" />
        <button className="botao contorno">Simular</button>
      </form>
      {erro && <p className="erro" role="alert">{erro}</p>}
      {resposta && Desenho ? (
        <div className={`veredito ${resposta.veredito}`} role="status">
          <Desenho size={30} weight="duotone" aria-hidden="true" />
          <div>
            <strong>{resposta.frase}</strong>
            {resposta.veredito === 'APERTA' && <span>Sem a compra seriam {reais(resposta.antesPorDia)} por dia.</span>}
          </div>
        </div>
      ) : <p className="apagado">Veja o efeito na sua cota antes de gastar. Nada é salvo.</p>}
    </section>
  )
}
