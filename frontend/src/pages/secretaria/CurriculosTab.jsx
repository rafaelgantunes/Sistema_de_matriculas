import { useCallback, useEffect, useState } from 'react'
import { api, mensagemDeErro } from '../../api.js'
import { Alerta, Badge, Carregando, Ocupacao, Vazio } from '../../components/ui.jsx'
import { formatarData, rotulo } from '../../format.js'

const formVazio = { semestre: '', dataInicio: '', dataFim: '' }

/**
 * Geração do currículo semestral: cadastro do semestre e período de matrículas,
 * inclusão das disciplinas ofertadas (com professor), abertura e encerramento das matrículas.
 */
export default function CurriculosTab() {
  const [curriculos, setCurriculos] = useState(null)
  const [selecionado, setSelecionado] = useState(null)
  const [form, setForm] = useState(null)
  const [alerta, setAlerta] = useState(null)

  const carregar = useCallback(async (idParaSelecionar) => {
    try {
      const lista = await api.get('/curriculos')
      setCurriculos(lista)
      setSelecionado((atual) => {
        const id = idParaSelecionar ?? atual?.id
        return lista.find((c) => c.id === id) ?? lista[0] ?? null
      })
    } catch (e) {
      setCurriculos([])
      setAlerta({ tipo: 'erro', texto: mensagemDeErro(e) })
    }
  }, [])

  useEffect(() => { carregar() }, [carregar])

  const mostrarErro = useCallback((texto) => setAlerta({ tipo: 'erro', texto }), [])

  const salvarCurriculo = async (e) => {
    e.preventDefault()
    setAlerta(null)
    try {
      const salvo = form.id
        ? await api.put(`/curriculos/${form.id}`, form)
        : await api.post('/curriculos', form)
      setForm(null)
      setAlerta({ tipo: 'sucesso', texto: `Currículo ${salvo.semestre} salvo.` })
      await carregar(salvo.id)
    } catch (err) {
      setAlerta({ tipo: 'erro', texto: mensagemDeErro(err) })
    }
  }

  if (!curriculos) return <Carregando />

  return (
    <div>
      <div className="secao-cabecalho">
        <h2>Currículos <span className="contador">{curriculos.length}</span></h2>
        <button className="btn btn-primario" onClick={() => setForm({ ...formVazio })}>+ Novo currículo</button>
      </div>

      <Alerta alerta={alerta} onFechar={() => setAlerta(null)} />

      {form && (
        <form className="card formulario" onSubmit={salvarCurriculo}>
          <h3>{form.id ? `Editar currículo ${form.semestre}` : 'Novo currículo semestral'}</h3>
          <div className="form-grid">
            <label className="campo">
              <span>Semestre *</span>
              <input placeholder="2027/1" value={form.semestre} required pattern="\d{4}/[12]"
                onChange={(e) => setForm({ ...form, semestre: e.target.value })} />
              <small className="campo-ajuda">Formato AAAA/1 ou AAAA/2.</small>
            </label>
            <label className="campo">
              <span>Início das matrículas *</span>
              <input type="date" value={form.dataInicio} required onChange={(e) => setForm({ ...form, dataInicio: e.target.value })} />
            </label>
            <label className="campo">
              <span>Fim das matrículas *</span>
              <input type="date" value={form.dataFim} required onChange={(e) => setForm({ ...form, dataFim: e.target.value })} />
            </label>
          </div>
          <div className="form-acoes">
            <button type="button" className="btn btn-ghost" onClick={() => setForm(null)}>Cancelar</button>
            <button className="btn btn-primario">Salvar</button>
          </div>
        </form>
      )}

      {curriculos.length === 0 ? <Vazio>Nenhum currículo cadastrado. Crie o currículo do próximo semestre.</Vazio> : (
        <div className="mestre-detalhe">
          <aside className="lista-lateral">
            {curriculos.map((c) => (
              <button key={c.id} className={`item-lateral ${selecionado?.id === c.id ? 'ativo' : ''}`} onClick={() => setSelecionado(c)}>
                <span className="item-titulo">Semestre {c.semestre}</span>
                <span className="item-meta">
                  <Badge valor={c.status} />
                </span>
              </button>
            ))}
          </aside>
          {selecionado && (
            <DetalheCurriculo
              key={selecionado.id}
              curriculo={selecionado}
              onEditar={() => setForm({
                id: selecionado.id,
                semestre: selecionado.semestre,
                dataInicio: selecionado.periodoMatricula.dataInicio,
                dataFim: selecionado.periodoMatricula.dataFim,
              })}
              onAlterado={(mensagem) => {
                if (mensagem) setAlerta({ tipo: 'sucesso', texto: mensagem })
                carregar(selecionado.id)
              }}
              onErro={mostrarErro}
            />
          )}
        </div>
      )}
    </div>
  )
}

function DetalheCurriculo({ curriculo, onEditar, onAlterado, onErro }) {
  const [ofertas, setOfertas] = useState(null)
  const [disciplinas, setDisciplinas] = useState([])
  const [professores, setProfessores] = useState([])
  const [nova, setNova] = useState({ disciplinaId: '', professorId: '' })
  const [alunosDe, setAlunosDe] = useState(null)
  const [alunos, setAlunos] = useState([])

  const encerrado = curriculo.status === 'MATRICULAS_ENCERRADAS'

  const carregarOfertas = useCallback(async () => {
    try {
      setOfertas(await api.get(`/curriculos/${curriculo.id}/ofertas`))
    } catch (e) {
      setOfertas([])
      onErro(mensagemDeErro(e))
    }
  }, [curriculo.id, onErro])

  useEffect(() => {
    carregarOfertas()
    api.get('/disciplinas').then(setDisciplinas).catch(() => {})
    api.get('/professores').then(setProfessores).catch(() => {})
  }, [carregarOfertas])

  const executar = async (acao, mensagem) => {
    try {
      const resultado = await acao()
      await carregarOfertas()
      onAlterado(typeof mensagem === 'function' ? mensagem(resultado) : mensagem)
    } catch (e) {
      onErro(mensagemDeErro(e))
    }
  }

  const adicionar = (e) => {
    e.preventDefault()
    executar(async () => {
      await api.post(`/curriculos/${curriculo.id}/ofertas`, nova)
      setNova({ disciplinaId: '', professorId: '' })
    }, 'Disciplina incluída no currículo.')
  }

  const abrir = () => {
    if (!confirm(`Abrir as matrículas do semestre ${curriculo.semestre}? Os alunos poderão se matricular durante o período definido.`)) return
    executar(() => api.post(`/curriculos/${curriculo.id}/abrir-matriculas`), `Matrículas do semestre ${curriculo.semestre} abertas.`)
  }

  const encerrar = () => {
    if (!confirm(
      `Encerrar o período de matrículas de ${curriculo.semestre}?\n\n` +
      'Disciplinas com pelo menos 3 alunos ficarão ATIVAS; as demais serão CANCELADAS. ' +
      'As alternativas substituem as 1ª opções canceladas e as cobranças dos alunos afetados serão atualizadas. ' +
      '(Isto também acontece automaticamente após a data de fim do período.) Esta ação não pode ser desfeita.',
    )) return
    executar(
      () => api.post(`/curriculos/${curriculo.id}/encerrar-matriculas`),
      (r) => `Período encerrado: ${r.ofertasAtivas} disciplina(s) ativa(s), ${r.ofertasCanceladas} cancelada(s), ` +
        `${r.matriculasCanceladas} matrícula(s) cancelada(s), ${r.alternativasUtilizadas} alternativa(s) utilizada(s) ` +
        `e ${r.alternativasNaoUtilizadas} não utilizada(s).`,
    )
  }

  const excluirCurriculo = () => {
    if (!confirm(`Excluir o currículo ${curriculo.semestre}?`)) return
    executar(() => api.del(`/curriculos/${curriculo.id}`), 'Currículo excluído.')
  }

  const remover = (o) => {
    if (!confirm(`Remover "${o.disciplinaNome}" do currículo?`)) return
    executar(() => api.del(`/ofertas/${o.id}`), 'Disciplina removida do currículo.')
  }

  const verAlunos = async (o) => {
    setAlunosDe(o)
    try {
      setAlunos(await api.get(`/ofertas/${o.id}/alunos`))
    } catch (e) {
      onErro(mensagemDeErro(e))
    }
  }

  const jaOfertadas = new Set(ofertas?.map((o) => o.disciplinaId))

  return (
    <section className="card">
      <div className="card-cabecalho">
        <div>
          <h2>Semestre {curriculo.semestre}</h2>
          <p className="subtitulo">
            Período de matrículas: {formatarData(curriculo.periodoMatricula.dataInicio)} a {formatarData(curriculo.periodoMatricula.dataFim)}
          </p>
        </div>
        <Badge valor={curriculo.status} />
      </div>

      <div className="barra-acoes">
        {!encerrado && <button className="btn btn-ghost" onClick={onEditar}>Editar período</button>}
        {curriculo.status === 'EM_ELABORACAO' && (
          <>
            <button className="btn btn-primario" onClick={abrir}>Abrir matrículas</button>
            <button className="btn btn-perigo-ghost" onClick={excluirCurriculo}>Excluir</button>
          </>
        )}
        {curriculo.status === 'MATRICULAS_ABERTAS' && (
          <button className="btn btn-perigo" onClick={encerrar}>Encerrar período de matrículas</button>
        )}
      </div>

      <h3>Disciplinas ofertadas</h3>
      {!encerrado && (
        <form className="form-inline" onSubmit={adicionar}>
          <select required value={nova.disciplinaId} onChange={(e) => setNova({ ...nova, disciplinaId: e.target.value })}>
            <option value="">Disciplina…</option>
            {disciplinas.filter((d) => !jaOfertadas.has(d.id)).map((d) => (
              <option key={d.id} value={d.id}>{d.codigo} — {d.nome}</option>
            ))}
          </select>
          <select required value={nova.professorId} onChange={(e) => setNova({ ...nova, professorId: e.target.value })}>
            <option value="">Professor…</option>
            {professores.map((p) => <option key={p.id} value={p.id}>{p.nome}</option>)}
          </select>
          <button className="btn btn-primario">Incluir</button>
        </form>
      )}

      {!ofertas ? <Carregando /> : ofertas.length === 0 ? <Vazio>Nenhuma disciplina incluída neste currículo.</Vazio> : (
        <div className="tabela-container">
          <table>
            <thead><tr><th>Disciplina</th><th>Professor</th><th>Alunos</th><th>Situação</th><th /></tr></thead>
            <tbody>
              {ofertas.map((o) => (
                <tr key={o.id}>
                  <td><span className="codigo">{o.disciplinaCodigo}</span> {o.disciplinaNome}</td>
                  <td>{o.professorNome}</td>
                  <td><Ocupacao total={o.totalMatriculados} max={o.maxAlunos} min={o.minAlunos} /></td>
                  <td><Badge valor={o.status} /></td>
                  <td className="acoes">
                    <button className="btn btn-ghost btn-sm" onClick={() => verAlunos(o)}>Alunos</button>
                    {!encerrado && o.totalMatriculados === 0 && (
                      <button className="btn btn-perigo-ghost btn-sm" onClick={() => remover(o)}>Remover</button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {alunosDe && (
        <div className="painel-alunos">
          <div className="card-cabecalho">
            <h3>Alunos em {alunosDe.disciplinaNome}</h3>
            <button className="btn btn-ghost btn-sm" onClick={() => setAlunosDe(null)}>Fechar</button>
          </div>
          {alunos.length === 0 ? <Vazio>Nenhum aluno com matrícula ativa.</Vazio> : (
            <ul className="lista-simples">
              {alunos.map((a) => (
                <li key={a.matriculaId}><span className="codigo">{a.matricula}</span> {a.nome} <small>({rotulo(a.tipo)})</small></li>
              ))}
            </ul>
          )}
        </div>
      )}
    </section>
  )
}
