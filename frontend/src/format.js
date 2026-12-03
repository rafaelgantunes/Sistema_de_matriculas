const moeda = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' })

export const formatarMoeda = (valor) => moeda.format(Number(valor ?? 0))

/** "2027-01-15" -> "15/01/2027" (sem conversão de fuso). */
export function formatarData(iso) {
  if (!iso) return '—'
  const [a, m, d] = iso.slice(0, 10).split('-')
  return `${d}/${m}/${a}`
}

export function formatarDataHora(iso) {
  if (!iso) return '—'
  return new Date(iso).toLocaleString('pt-BR', { dateStyle: 'short', timeStyle: 'short' })
}

export const ROTULOS = {
  ABERTA: 'Aberta',
  LOTADA: 'Lotada',
  ATIVA: 'Ativa',
  CANCELADA: 'Cancelada',
  DISCIPLINA_CANCELADA: 'Disciplina cancelada',
  RESERVA: 'Reserva',
  ALTERNATIVA_NAO_UTILIZADA: 'Alternativa não utilizada',
  EM_ELABORACAO: 'Em elaboração',
  MATRICULAS_ABERTAS: 'Matrículas abertas',
  MATRICULAS_ENCERRADAS: 'Matrículas encerradas',
  OBRIGATORIA: 'Obrigatória (1ª opção)',
  OPTATIVA: 'Alternativa (optativa)',
  ALUNO: 'Aluno',
  PROFESSOR: 'Professor',
  SECRETARIA: 'Secretaria',
}

export const rotulo = (valor) => ROTULOS[valor] ?? valor
