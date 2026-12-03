import { Navigate, Route, Routes } from 'react-router-dom'
import { useAuth } from './auth/AuthContext.jsx'
import Layout from './components/Layout.jsx'
import LoginPage from './pages/LoginPage.jsx'
import AlunoPage from './pages/AlunoPage.jsx'
import ProfessorPage from './pages/ProfessorPage.jsx'
import SecretariaPage from './pages/secretaria/SecretariaPage.jsx'
import { ROTA_INICIAL } from './rotas.js'

/** Só permite acesso a usuários autenticados com o perfil exigido. */
function Protegida({ perfil, children }) {
  const { usuario, carregando } = useAuth()
  if (carregando) return <div className="tela-carregando">Carregando…</div>
  if (!usuario) return <Navigate to="/login" replace />
  if (usuario.perfil !== perfil) return <Navigate to={ROTA_INICIAL[usuario.perfil]} replace />
  return <Layout>{children}</Layout>
}

export default function App() {
  const { usuario, carregando } = useAuth()

  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route path="/aluno" element={<Protegida perfil="ALUNO"><AlunoPage /></Protegida>} />
      <Route path="/professor" element={<Protegida perfil="PROFESSOR"><ProfessorPage /></Protegida>} />
      <Route path="/secretaria" element={<Protegida perfil="SECRETARIA"><SecretariaPage /></Protegida>} />
      <Route
        path="*"
        element={
          carregando ? <div className="tela-carregando">Carregando…</div>
            : <Navigate to={usuario ? ROTA_INICIAL[usuario.perfil] : '/login'} replace />
        }
      />
    </Routes>
  )
}
