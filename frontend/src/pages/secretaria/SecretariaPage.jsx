import { useCallback, useEffect, useState } from 'react'
import { api } from '../../api.js'
import { formatarMoeda } from '../../format.js'
import CrudTab from './CrudTab.jsx'
import CurriculosTab from './CurriculosTab.jsx'
import CobrancasTab from './CobrancasTab.jsx'

const ABAS = [
  { id: 'curriculos', rotulo: 'Currículo semestral' },
  { id: 'disciplinas', rotulo: 'Disciplinas' },
  { id: 'cursos', rotulo: 'Cursos' },
  { id: 'alunos', rotulo: 'Alunos' },
  { id: 'professores', rotulo: 'Professores' },
  { id: 'secretarios', rotulo: 'Usuários da secretaria' },
  { id: 'cobrancas', rotulo: 'Cobranças' },
]

const camposUsuario = [
  { nome: 'nome', rotulo: 'Nome', obrigatorio: true },
  { nome: 'email', rotulo: 'E-mail', tipo: 'email' },
  { nome: 'login', rotulo: 'Login', obrigatorio: true },
  {
    nome: 'senha', rotulo: 'Senha', tipo: 'password', obrigatorio: true, opcionalNaEdicao: true,
    ajuda: 'Mínimo de 6 caracteres.', ajudaEdicao: 'Deixe em branco para manter a senha atual.',
  },
]

export default function SecretariaPage() {
  const [aba, setAba] = useState('curriculos')
  const [cursos, setCursos] = useState([])
  const [disciplinas, setDisciplinas] = useState([])

  // Listas usadas como opções nos formulários (curso do aluno, disciplinas do curso).
  const carregarApoio = useCallback(() => {
    api.get('/cursos').then(setCursos).catch(() => {})
    api.get('/disciplinas').then(setDisciplinas).catch(() => {})
  }, [])

  useEffect(() => { carregarApoio() }, [carregarApoio])

  const nomeDisciplina = Object.fromEntries(disciplinas.map((d) => [d.id, d.nome]))

  return (
    <div className="pagina">
      <div className="pagina-cabecalho">
        <div>
          <h1>Secretaria</h1>
          <p className="subtitulo">Gere o currículo de cada semestre e mantenha disciplinas, cursos, professores e alunos.</p>
        </div>
      </div>

      <nav className="abas" role="tablist">
        {ABAS.map((a) => (
          <button
            key={a.id}
            role="tab"
            aria-selected={aba === a.id}
            className={`aba ${aba === a.id ? 'ativa' : ''}`}
            onClick={() => setAba(a.id)}
          >{a.rotulo}</button>
        ))}
      </nav>

      {aba === 'curriculos' && <CurriculosTab />}

      {aba === 'disciplinas' && (
        <CrudTab
          titulo="Disciplinas"
          singular="Disciplina"
          endpoint="/disciplinas"
          onAlterado={carregarApoio}
          colunas={[
            { rotulo: 'Código', render: (d) => <span className="codigo">{d.codigo}</span> },
            { rotulo: 'Nome', render: (d) => d.nome },
            { rotulo: 'Créditos', render: (d) => d.creditos },
            { rotulo: 'Valor', render: (d) => formatarMoeda(d.valor) },
          ]}
          campos={[
            { nome: 'codigo', rotulo: 'Código', obrigatorio: true },
            { nome: 'nome', rotulo: 'Nome', obrigatorio: true },
            { nome: 'creditos', rotulo: 'Créditos', tipo: 'number', min: 1, obrigatorio: true },
            { nome: 'valor', rotulo: 'Valor (R$)', tipo: 'number', step: '0.01', min: 0, obrigatorio: true },
          ]}
          formVazio={{ codigo: '', nome: '', creditos: 4, valor: '' }}
          paraForm={(d) => ({ codigo: d.codigo, nome: d.nome, creditos: d.creditos, valor: d.valor })}
          paraPayload={(f) => ({ ...f, creditos: Number(f.creditos), valor: Number(f.valor) })}
        />
      )}

      {aba === 'cursos' && (
        <CrudTab
          titulo="Cursos"
          singular="Curso"
          endpoint="/cursos"
          onAlterado={carregarApoio}
          colunas={[
            { rotulo: 'Nome', render: (c) => c.nome },
            { rotulo: 'Créditos', render: (c) => c.creditos },
            {
              rotulo: 'Disciplinas',
              render: (c) => (
                <span className="lista-curta" title={c.disciplinaIds.map((id) => nomeDisciplina[id]).join(', ')}>
                  {c.disciplinaIds.length} disciplina(s)
                </span>
              ),
            },
          ]}
          campos={[
            { nome: 'nome', rotulo: 'Nome', obrigatorio: true },
            { nome: 'creditos', rotulo: 'Número de créditos', tipo: 'number', min: 1, obrigatorio: true },
            {
              nome: 'disciplinaIds', rotulo: 'Disciplinas que constituem o curso', tipo: 'multiselect',
              opcoes: disciplinas.map((d) => ({ valor: d.id, rotulo: `${d.codigo} — ${d.nome}` })),
            },
          ]}
          formVazio={{ nome: '', creditos: '', disciplinaIds: [] }}
          paraForm={(c) => ({ nome: c.nome, creditos: c.creditos, disciplinaIds: c.disciplinaIds })}
          paraPayload={(f) => ({ ...f, creditos: Number(f.creditos) })}
        />
      )}

      {aba === 'alunos' && (
        <CrudTab
          titulo="Alunos"
          singular="Aluno"
          endpoint="/alunos"
          colunas={[
            { rotulo: 'Matrícula', render: (a) => <span className="codigo">{a.matricula}</span> },
            { rotulo: 'Nome', render: (a) => a.nome },
            { rotulo: 'Curso', render: (a) => a.cursoNome ?? '—' },
            { rotulo: 'Login', render: (a) => a.login },
            { rotulo: 'E-mail', render: (a) => a.email },
          ]}
          campos={[
            { nome: 'matricula', rotulo: 'Número de matrícula', obrigatorio: true },
            ...camposUsuario,
            {
              nome: 'cursoId', rotulo: 'Curso', tipo: 'select', obrigatorio: true,
              opcoes: cursos.map((c) => ({ valor: c.id, rotulo: c.nome })),
            },
          ]}
          formVazio={{ matricula: '', nome: '', email: '', login: '', senha: '', cursoId: '' }}
          paraForm={(a) => ({ matricula: a.matricula, nome: a.nome, email: a.email, login: a.login, senha: '', cursoId: a.cursoId })}
          paraPayload={(f) => f}
        />
      )}

      {aba === 'professores' && (
        <CrudTab
          titulo="Professores"
          singular="Professor"
          endpoint="/professores"
          colunas={[
            { rotulo: 'Nome', render: (p) => p.nome },
            { rotulo: 'Departamento', render: (p) => p.departamento ?? '—' },
            { rotulo: 'Login', render: (p) => p.login },
            { rotulo: 'E-mail', render: (p) => p.email },
          ]}
          campos={[...camposUsuario, { nome: 'departamento', rotulo: 'Departamento' }]}
          formVazio={{ nome: '', email: '', login: '', senha: '', departamento: '' }}
          paraForm={(p) => ({ nome: p.nome, email: p.email, login: p.login, senha: '', departamento: p.departamento })}
          paraPayload={(f) => f}
        />
      )}

      {aba === 'secretarios' && (
        <CrudTab
          titulo="Usuários da secretaria"
          singular="Usuário"
          endpoint="/secretarios"
          colunas={[
            { rotulo: 'Nome', render: (s) => s.nome },
            { rotulo: 'Login', render: (s) => s.login },
            { rotulo: 'E-mail', render: (s) => s.email ?? '—' },
          ]}
          campos={camposUsuario}
          formVazio={{ nome: '', email: '', login: '', senha: '' }}
          paraForm={(s) => ({ nome: s.nome, email: s.email, login: s.login, senha: '' })}
          paraPayload={(f) => f}
        />
      )}

      {aba === 'cobrancas' && <CobrancasTab />}
    </div>
  )
}
