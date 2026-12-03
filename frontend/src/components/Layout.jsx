import { useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext.jsx'
import { rotulo } from '../format.js'

export default function Layout({ children }) {
  const { usuario, logout } = useAuth()
  const navigate = useNavigate()

  const sair = () => {
    logout()
    navigate('/login', { replace: true })
  }

  return (
    <div className="app">
      <header className="topbar">
        <div className="topbar-marca">
          <span className="topbar-logo" aria-hidden="true">🎓</span>
          <span>Sistema de Matrículas</span>
        </div>
        <div className="topbar-usuario">
          <div className="topbar-nome">
            <strong>{usuario.nome}</strong>
            <span className="perfil-tag">{rotulo(usuario.perfil)}</span>
          </div>
          <button className="btn btn-ghost" onClick={sair}>Sair</button>
        </div>
      </header>
      <main className="conteudo">{children}</main>
    </div>
  )
}
