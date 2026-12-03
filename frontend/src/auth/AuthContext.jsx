import { createContext, useCallback, useContext, useEffect, useState } from 'react'
import { api, getToken, setToken, setUnauthorizedHandler } from '../api.js'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [usuario, setUsuario] = useState(null)
  const [carregando, setCarregando] = useState(Boolean(getToken()))

  const logout = useCallback(() => {
    setToken(null)
    setUsuario(null)
  }, [])

  useEffect(() => {
    setUnauthorizedHandler(logout)
    if (!getToken()) return
    // Restaura a sessão a partir do token salvo.
    api.get('/auth/me')
      .then(setUsuario)
      .catch(logout)
      .finally(() => setCarregando(false))
  }, [logout])

  const login = async (login, senha) => {
    const resposta = await api.post('/auth/login', { login, senha })
    setToken(resposta.token)
    setUsuario(resposta.usuario)
    return resposta.usuario
  }

  return (
    <AuthContext.Provider value={{ usuario, carregando, login, logout }}>
      {children}
    </AuthContext.Provider>
  )
}

// eslint-disable-next-line react-refresh/only-export-components
export function useAuth() {
  return useContext(AuthContext)
}
