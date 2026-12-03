import { rotulo } from '../format.js'

/** Selo colorido para status de oferta, matrícula e currículo. */
export function Badge({ valor }) {
  return <span className={`badge badge-${String(valor).toLowerCase()}`}>{rotulo(valor)}</span>
}

/** Mensagem de sucesso/erro com botão para fechar. */
export function Alerta({ alerta, onFechar }) {
  if (!alerta) return null
  return (
    <div className={`alerta alerta-${alerta.tipo}`} role={alerta.tipo === 'erro' ? 'alert' : 'status'}>
      <span>{alerta.texto}</span>
      <button className="alerta-fechar" onClick={onFechar} aria-label="Fechar">×</button>
    </div>
  )
}

/** Barra de ocupação da disciplina (x de 60 vagas), com marcação do mínimo de 3 alunos. */
export function Ocupacao({ total, max, min }) {
  const pct = Math.min(100, (total / max) * 100)
  const abaixoMinimo = total < min
  return (
    <div className="ocupacao" title={`${total} de ${max} vagas ocupadas (mínimo ${min} para a disciplina ocorrer)`}>
      <div className="ocupacao-barra">
        <div className={`ocupacao-preenchida ${abaixoMinimo ? 'abaixo' : ''}`} style={{ width: `${pct}%` }} />
      </div>
      <span className="ocupacao-texto">{total}/{max}</span>
    </div>
  )
}

export function Vazio({ children }) {
  return <div className="vazio">{children}</div>
}

export function Carregando() {
  return <div className="vazio">Carregando…</div>
}
