import { dataCurta, reais } from '../formato'

/** Gráfico de linha feito à mão em SVG: um ponto por dia. */
export default function GraficoSaldo({ pontos }: { pontos: { data: string; saldo: number }[] }) {
  if (pontos.length < 2) return <p className="apagado">O gráfico aparece a partir do segundo dia do mês.</p>

  const valores = pontos.map((p) => p.saldo)
  const menor = Math.min(0, ...valores)
  const maior = Math.max(1, ...valores)
  const x = (i: number) => (i / (pontos.length - 1)) * 600
  const y = (v: number) => 170 - ((v - menor) / (maior - menor)) * 160
  const linha = pontos.map((p, i) => `${i ? 'L' : 'M'}${x(i).toFixed(1)} ${y(p.saldo).toFixed(1)}`).join(' ')
  const ultimo = pontos[pontos.length - 1]

  return (
    <figure className="grafico">
      <svg viewBox="-6 0 612 180" preserveAspectRatio="xMidYMid meet" role="img" aria-label={`Saldo no mês, hoje ${reais(ultimo.saldo)}`}>
        <line x1="0" x2="600" y1={y(0)} y2={y(0)} stroke="#3a3e4a" strokeDasharray="4 5" />
        <path d={`${linha} L600 ${y(menor)} L0 ${y(menor)} Z`} fill="#e1fd32" opacity="0.1" />
        <path d={linha} fill="none" stroke="#e1fd32" strokeWidth="2.5" strokeLinejoin="round" />
        <rect x={x(pontos.length - 1) - 5} y={y(ultimo.saldo) - 5} width="10" height="10" fill="#e1fd32" />
      </svg>
      <figcaption><span>{dataCurta(pontos[0].data)}</span><span>{dataCurta(ultimo.data)}</span></figcaption>
    </figure>
  )
}
