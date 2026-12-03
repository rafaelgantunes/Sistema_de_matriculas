import { useEffect, useState } from 'react'
import { api, mensagemDeErro } from '../api.js'
import { Alerta, Badge, Carregando, Ocupacao, Vazio } from '../components/ui.jsx'
import { formatarDataHora, rotulo } from '../format.js'

export default function ProfessorPage() {
  const [ofertas, setOfertas] = useState([])
  const [selecionada, setSelecionada] = useState(null)
  const [alunos, setAlunos] = useState([])
  const [carregando, setCarregando] = useState(true)
  const [carregandoAlunos, setCarregandoAlunos] = useState(false)
  const [alerta, setAlerta] = useState(null)

  useEffect(() => {
    api.get('/professores/me/ofertas')
      .then((lista) => {
        setOfertas(lista)
        if (lista.length > 0) selecionar(lista[0])
      })
      .catch((e) => setAlerta({ tipo: 'erro', texto: mensagemDeErro(e) }))
      .finally(() => setCarregando(false))
  }, [])

  async function selecionar(oferta) {
    setSelecionada(oferta)
    setCarregandoAlunos(true)
    try {
      setAlunos(await api.get(`/professores/me/ofertas/${oferta.id}/alunos`))
    } catch (e) {
      setAlerta({ tipo: 'erro', texto: mensagemDeErro(e) })
    } finally {
      setCarregandoAlunos(false)
    }
  }

  if (carregando) return <Carregando />

  const porSemestre = ofertas.reduce((grupos, o) => {
    (grupos[o.semestre] ??= []).push(o)
    return grupos
  }, {})

  return (
    <div className="pagina">
      <div className="pagina-cabecalho">
        <div>
          <h1>Minhas disciplinas</h1>
          <p className="subtitulo">Consulte os alunos matriculados em cada disciplina que você leciona.</p>
        </div>
      </div>

      <Alerta alerta={alerta} onFechar={() => setAlerta(null)} />

      {ofertas.length === 0 ? (
        <Vazio>Você não está alocado em nenhuma disciplina.</Vazio>
      ) : (
        <div className="mestre-detalhe">
          <aside className="lista-lateral">
            {Object.entries(porSemestre).map(([semestre, lista]) => (
              <div key={semestre}>
                <h3 className="lista-grupo">Semestre {semestre}</h3>
                {lista.map((o) => (
                  <button
                    key={o.id}
                    className={`item-lateral ${selecionada?.id === o.id ? 'ativo' : ''}`}
                    onClick={() => selecionar(o)}
                  >
                    <span className="item-titulo">{o.disciplinaNome}</span>
                    <span className="item-meta">
                      <span className="codigo">{o.disciplinaCodigo}</span>
                      <span>{o.totalMatriculados} aluno(s)</span>
                      <Badge valor={o.status} />
                    </span>
                  </button>
                ))}
              </div>
            ))}
          </aside>

          {selecionada && (
            <section className="card">
              <div className="card-cabecalho">
                <div>
                  <h2>{selecionada.disciplinaNome}</h2>
                  <p className="subtitulo">
                    {selecionada.disciplinaCodigo} · {selecionada.creditos} créditos · semestre {selecionada.semestre}
                  </p>
                </div>
                <Badge valor={selecionada.status} />
              </div>
              <Ocupacao total={selecionada.totalMatriculados} max={selecionada.maxAlunos} min={selecionada.minAlunos} />

              {carregandoAlunos ? <Carregando /> : alunos.length === 0 ? (
                <Vazio>Nenhum aluno matriculado nesta disciplina.</Vazio>
              ) : (
                <div className="tabela-container">
                  <table>
                    <thead><tr><th>#</th><th>Aluno</th><th>Matrícula</th><th>E-mail</th><th>Tipo</th><th>Inscrito em</th></tr></thead>
                    <tbody>
                      {alunos.map((a, i) => (
                        <tr key={a.matriculaId}>
                          <td>{i + 1}</td>
                          <td>{a.nome}</td>
                          <td><span className="codigo">{a.matricula}</span></td>
                          <td>{a.email}</td>
                          <td>{rotulo(a.tipo)}</td>
                          <td>{formatarDataHora(a.dataMatricula)}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </section>
          )}
        </div>
      )}
    </div>
  )
}
