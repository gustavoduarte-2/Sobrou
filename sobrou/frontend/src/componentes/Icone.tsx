import {
  Basket, BookOpen, Briefcase, Bus, FilmSlate, ForkKnife, Heartbeat, House, Laptop, Receipt,
  ShoppingBag, SquaresFour,
} from '@phosphor-icons/react'

const icones = {
  mercado: Basket, comida: ForkKnife, transporte: Bus, casa: House, contas: Receipt, estudos: BookOpen,
  lazer: FilmSlate, saude: Heartbeat, compras: ShoppingBag, salario: Briefcase, freela: Laptop, outros: SquaresFour,
}

/** Ícone da categoria dentro de um quadradinho da cor dela. */
export default function Icone({ nome, cor }: { nome: string; cor: string }) {
  const Desenho = icones[nome as keyof typeof icones] ?? SquaresFour
  return (
    <span className="selo" style={{ color: cor }} aria-hidden="true">
      <Desenho size={22} weight="duotone" />
    </span>
  )
}
