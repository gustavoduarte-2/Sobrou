import { useEffect, type ReactNode } from 'react'
import { X } from '@phosphor-icons/react'

export default function Modal({ titulo, fechar, children }: { titulo: string; fechar: () => void; children: ReactNode }) {
  useEffect(() => {
    const tecla = (e: KeyboardEvent) => { if (e.key === 'Escape') fechar() }
    window.addEventListener('keydown', tecla)
    return () => window.removeEventListener('keydown', tecla)
  }, [fechar])

  return (
    <div className="fundo-modal" onMouseDown={(e) => { if (e.target === e.currentTarget) fechar() }}>
      <div className="modal" role="dialog" aria-modal="true" aria-label={titulo}>
        <header>
          <h2>{titulo}</h2>
          <button type="button" className="botao-icone" onClick={fechar} aria-label="Fechar"><X size={20} /></button>
        </header>
        {children}
      </div>
    </div>
  )
}

export function Confirmar({ titulo, texto, acao, perigo, confirmar, fechar }: {
  titulo: string; texto: string; acao: string; perigo?: boolean; confirmar: () => void; fechar: () => void
}) {
  return (
    <Modal titulo={titulo} fechar={fechar}>
      <p>{texto}</p>
      <div className="acoes">
        <button type="button" className="botao claro" onClick={fechar}>Cancelar</button>
        <button type="button" className={perigo ? 'botao perigo' : 'botao'} onClick={() => { fechar(); confirmar() }}>{acao}</button>
      </div>
    </Modal>
  )
}
