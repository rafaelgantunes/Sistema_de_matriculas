import { useState } from 'react'
import { Navigate, useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext.jsx'
import { mensagemDeErro } from '../api.js'
import { ROTA_INICIAL } from '../rotas.js'

export default function LoginPage() {
  const { usuario, login } = useAuth()
  const navigate = useNavigate()
  const [form, setForm] = useState({ login: '', senha: '' })
  const [erro, setErro] = useState('')
  const [enviando, setEnviando] = useState(false)

  if (usuario) return <Navigate to={ROTA_INICIAL[usuario.perfil]} replace />

  const entrar = async (e) => {
    e.preventDefault()
    setErro('')
    setEnviando(true)
    try {
      const u = await login(form.login.trim(), form.senha)
      navigate(ROTA_INICIAL[u.perfil], { replace: true })
    } catch (err) {
      setErro(mensagemDeErro(err))
    } finally {
      setEnviando(false)
    }
  }

  return (
    <div className="login-pagina">
      <form className="login-card" onSubmit={entrar}>
        <div className="login-cabecalho">
          <span className="login-logo" aria-hidden="true">🎓</span>
          <h1>Sistema de Matrículas</h1>
          <p>Acesse com o seu usuário e senha.</p>
        </div>

        <label className="campo">
          <span>Usuário</span>
          <input
            autoFocus
            autoComplete="username"
            value={form.login}
            onChange={(e) => setForm({ ...form, login: e.target.value })}
            required
          />
        </label>
        <label className="campo">
          <span>Senha</span>
          <input
            type="password"
            autoComplete="current-password"
            value={form.senha}
            onChange={(e) => setForm({ ...form, senha: e.target.value })}
            required
          />
        </label>

        {erro && <div className="alerta alerta-erro" role="alert">{erro}</div>}

        <button className="btn btn-primario btn-bloco" disabled={enviando}>
          {enviando ? 'Entrando…' : 'Entrar'}
        </button>

        <details className="login-dica">
          <summary>Usuários de demonstração</summary>
          <ul>
            <li><code>secretaria</code> / <code>secretaria123</code></li>
            <li><code>prof.mariana</code> / <code>prof123</code></li>
            <li><code>aluno</code> / <code>aluno123</code></li>
          </ul>
        </details>
      </form>
    </div>
  )
}
