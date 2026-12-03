import { useCallback, useEffect, useMemo, useState } from 'react'
import { api, mensagemDeErro } from '../api.js'
import { Alerta, Badge, Carregando, Ocupacao, Vazio } from '../components/ui.jsx'
import { formatarData, formatarDataHora, formatarMoeda, rotulo } from '../format.js'

const LIMITES = { OBRIGATORIA: 4, OPTATIVA: 2 }

export default function AlunoPage() {
  const [curriculo, setCurriculo] = useState(null)
  const [ofertas, setOfertas] = useState([])
  const [matriculas, setMatriculas] = useState([])
  const [cobrancas, setCobrancas] = useState([])
  const [carregando, setCarregando] = useState(true)
  const [processando, setProcessando] = useState(null)
  const [alerta, setAlerta] = useState(null)

  const carregar = useCallback(async () => {
    try {
      const [c, o, m, cob] = await Promise.all([
        api.get('/curriculos/aberto'),
        api.get('/ofertas/disponiveis'),
        api.get('/matriculas/minhas'),
        api.get('/cobrancas/minhas'),
      ])
      setCurriculo(c)
      setOfertas(o)
      setMatriculas(m)
      setCobrancas(cob)
    } catch (e) {
      setAlerta({ tipo: 'erro', texto: mensagemDeErro(e) })
    } finally {
      setCarregando(false)
    }
  }, [])

  useEffect(() => { carregar() }, [carregar])

  // Matrículas vigentes no semestre aberto (1ª opções ativas e alternativas em reserva), indexadas pela oferta.
  const ativasDoSemestre = useMemo(
    () => matriculas.filter((m) => ['ATIVA', 'RESERVA'].includes(m.status) && m.oferta?.curriculoId === curriculo?.id),
    [matriculas, curriculo],
  )
  const ativaPorOferta = useMemo(
    () => Object.fromEntries(ativasDoSemestre.map((m) => [m.oferta.id, m])),
    [ativasDoSemestre],
  )
  const contagem = {
    OBRIGATORIA: ativasDoSemestre.filter((m) => m.tipo === 'OBRIGATORIA').length,
    OPTATIVA: ativasDoSemestre.filter((m) => m.tipo === 'OPTATIVA').length,
  }
  const historico = matriculas.filter((m) => !ativasDoSemestre.includes(m))
  const cobrancaAtual = cobrancas.find((c) => c.semestre === curriculo?.semestre)

  const matricular = async (oferta, tipo) => {
    setProcessando(oferta.id + tipo)
    setAlerta(null)
    try {
      await api.post('/matriculas', { ofertaId: oferta.id, tipo })
      setAlerta({ tipo: 'sucesso', texto: `Matrícula em "${oferta.disciplinaNome}" realizada como ${rotulo(tipo).toLowerCase()}.` })
      await carregar()
    } catch (e) {
      setAlerta({ tipo: 'erro', texto: mensagemDeErro(e) })
    } finally {
      setProcessando(null)
    }
  }

  const cancelar = async (matricula) => {
    if (!confirm(`Cancelar a matrícula em "${matricula.oferta.disciplinaNome}"?`)) return
    setProcessando(matricula.id)
    setAlerta(null)
    try {
      await api.del(`/matriculas/${matricula.id}`)
      setAlerta({ tipo: 'sucesso', texto: `Matrícula em "${matricula.oferta.disciplinaNome}" cancelada.` })
      await carregar()
    } catch (e) {
      setAlerta({ tipo: 'erro', texto: mensagemDeErro(e) })
    } finally {
      setProcessando(null)
    }
  }

  if (carregando) return <Carregando />

  return (
    <div className="pagina">
      <div className="pagina-cabecalho">
        <div>
          <h1>Minhas matrículas</h1>
          {curriculo ? (
            <p className="subtitulo">
              Semestre <strong>{curriculo.semestre}</strong> · período de matrículas de{' '}
              {formatarData(curriculo.periodoMatricula.dataInicio)} a {formatarData(curriculo.periodoMatricula.dataFim)}
            </p>
          ) : (
            <p className="subtitulo">Não há período de matrículas aberto no momento.</p>
          )}
        </div>
      </div>

      <Alerta alerta={alerta} onFechar={() => setAlerta(null)} />

      {curriculo && (
        <div className="resumo-grid">
          <div className="resumo-card">
            <span className="resumo-rotulo">Obrigatórias (1ª opção)</span>
            <span className="resumo-valor">{contagem.OBRIGATORIA}<small>/{LIMITES.OBRIGATORIA}</small></span>
          </div>
          <div className="resumo-card">
            <span className="resumo-rotulo">Alternativas (optativas)</span>
            <span className="resumo-valor">{contagem.OPTATIVA}<small>/{LIMITES.OPTATIVA}</small></span>
          </div>
          <div className="resumo-card">
            <span className="resumo-rotulo">Cobrança do semestre</span>
            <span className="resumo-valor">{formatarMoeda(cobrancaAtual?.valorTotal)}</span>
          </div>
        </div>
      )}

      {curriculo && (
        <section className="card">
          <h2>Disciplinas em que estou matriculado — {curriculo.semestre}</h2>
          {ativasDoSemestre.length === 0 ? (
            <Vazio>Você ainda não se matriculou em nenhuma disciplina deste semestre.</Vazio>
          ) : (
            <div className="tabela-container">
              <table>
                <thead>
                  <tr><th>Disciplina</th><th>Professor</th><th>Tipo</th><th>Situação</th><th>Alunos</th><th>Valor</th><th /></tr>
                </thead>
                <tbody>
                  {ativasDoSemestre.map((m) => (
                    <tr key={m.id}>
                      <td><span className="codigo">{m.oferta.disciplinaCodigo}</span> {m.oferta.disciplinaNome}</td>
                      <td>{m.oferta.professorNome}</td>
                      <td><span className={`tipo tipo-${m.tipo.toLowerCase()}`}>{rotulo(m.tipo)}</span></td>
                      <td><Badge valor={m.status} /></td>
                      <td><Ocupacao total={m.oferta.totalMatriculados} max={m.oferta.maxAlunos} min={m.oferta.minAlunos} /></td>
                      <td>{formatarMoeda(m.oferta.valor)}</td>
                      <td className="acoes">
                        <button className="btn btn-perigo btn-sm" disabled={processando === m.id} onClick={() => cancelar(m)}>
                          Cancelar
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </section>
      )}

      {curriculo && (
        <section className="card">
          <h2>Disciplinas ofertadas</h2>
          <p className="ajuda">
            Disciplinas do seu curso. Escolha até 4 como <strong>1ª opção</strong> (obrigatórias) e até 2
            <strong> alternativas</strong> (optativas). A 1ª opção ocupa a vaga na hora; a alternativa fica em reserva e,
            no encerramento do período, substitui uma 1ª opção cuja disciplina for cancelada (só é cobrada se for usada).
            Cada disciplina aceita no máximo 60 alunos e só ocorre se tiver pelo menos 3 inscritos ao final do período.
          </p>
          {ofertas.length === 0 ? <Vazio>Nenhuma disciplina ofertada.</Vazio> : (
            <div className="tabela-container">
              <table>
                <thead>
                  <tr><th>Disciplina</th><th>Créditos</th><th>Professor</th><th>Alunos</th><th>Situação</th><th>Valor</th><th /></tr>
                </thead>
                <tbody>
                  {ofertas.map((o) => {
                    const minha = ativaPorOferta[o.id]
                    const fechada = o.status !== 'ABERTA'
                    const aceitaAlternativa = ['ABERTA', 'LOTADA'].includes(o.status)
                    return (
                      <tr key={o.id} className={minha ? 'linha-destaque' : ''}>
                        <td><span className="codigo">{o.disciplinaCodigo}</span> {o.disciplinaNome}</td>
                        <td>{o.creditos}</td>
                        <td>{o.professorNome}</td>
                        <td><Ocupacao total={o.totalMatriculados} max={o.maxAlunos} min={o.minAlunos} /></td>
                        <td><Badge valor={o.status} /></td>
                        <td>{formatarMoeda(o.valor)}</td>
                        <td className="acoes">
                          {minha ? (
                            <span className="ja-matriculado">✓ {minha.tipo === 'OBRIGATORIA' ? '1ª opção' : 'Alternativa'}</span>
                          ) : (
                            <>
                              <button
                                className="btn btn-primario btn-sm"
                                disabled={fechada || contagem.OBRIGATORIA >= LIMITES.OBRIGATORIA || processando !== null}
                                onClick={() => matricular(o, 'OBRIGATORIA')}
                              >1ª opção</button>
                              <button
                                className="btn btn-secundario btn-sm"
                                disabled={!aceitaAlternativa || contagem.OPTATIVA >= LIMITES.OPTATIVA || processando !== null}
                                onClick={() => matricular(o, 'OPTATIVA')}
                              >Alternativa</button>
                            </>
                          )}
                        </td>
                      </tr>
                    )
                  })}
                </tbody>
              </table>
            </div>
          )}
        </section>
      )}

      {cobrancas.length > 0 && (
        <section className="card">
          <h2>Cobranças</h2>
          <p className="ajuda">
            Valores enviados ao Sistema de Cobranças a cada matrícula ou cancelamento. Alternativas em reserva
            não são cobradas.
          </p>
          {cobrancas.map((c) => (
            <div key={c.id} className="cobranca">
              <div className="cobranca-cabecalho">
                <strong>Semestre {c.semestre}</strong>
                <span>Atualizada em {formatarDataHora(c.dataAtualizacao)}</span>
              </div>
              {c.itens.length === 0 ? <Vazio>Nenhuma disciplina a cobrar.</Vazio> : (
                <ul className="cobranca-itens">
                  {c.itens.map((i) => (
                    <li key={i.disciplinaId}><span>{i.codigo} — {i.nome}</span><span>{formatarMoeda(i.valor)}</span></li>
                  ))}
                  <li className="cobranca-total"><span>Total</span><span>{formatarMoeda(c.valorTotal)}</span></li>
                </ul>
              )}
            </div>
          ))}
        </section>
      )}

      {historico.length > 0 && (
        <section className="card">
          <h2>Histórico</h2>
          <div className="tabela-container">
            <table>
              <thead><tr><th>Semestre</th><th>Disciplina</th><th>Tipo</th><th>Situação</th><th>Data</th></tr></thead>
              <tbody>
                {historico.map((m) => (
                  <tr key={m.id}>
                    <td>{m.oferta?.semestre}</td>
                    <td>{m.oferta?.disciplinaNome}</td>
                    <td>{rotulo(m.tipo)}</td>
                    <td><Badge valor={m.status} /></td>
                    <td>{formatarDataHora(m.dataCancelamento ?? m.dataMatricula)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </section>
      )}
    </div>
  )
}
