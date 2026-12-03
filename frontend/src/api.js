// Cliente HTTP da API REST. Envia o token JWT no cabeçalho Authorization.
const BASE_URL = import.meta.env.VITE_API_URL || ''
const TOKEN_KEY = 'matriculas.token'

let onUnauthorized = () => {}

export function setUnauthorizedHandler(handler) {
  onUnauthorized = handler
}

export function getToken() {
  return localStorage.getItem(TOKEN_KEY)
}

export function setToken(token) {
  if (token) localStorage.setItem(TOKEN_KEY, token)
  else localStorage.removeItem(TOKEN_KEY)
}

export class ApiError extends Error {
  constructor(status, mensagem, campos) {
    super(mensagem)
    this.status = status
    this.campos = campos
  }
}

async function request(method, path, body) {
  const headers = {}
  const token = getToken()
  if (token) headers.Authorization = `Bearer ${token}`
  if (body !== undefined) headers['Content-Type'] = 'application/json'

  let response
  try {
    response = await fetch(`${BASE_URL}/api${path}`, {
      method,
      headers,
      body: body !== undefined ? JSON.stringify(body) : undefined,
    })
  } catch {
    throw new ApiError(0, 'Não foi possível conectar ao servidor. Verifique se o back-end está em execução.')
  }

  if (response.status === 401 && path !== '/auth/login') {
    onUnauthorized()
    throw new ApiError(401, 'Sua sessão expirou. Faça login novamente.')
  }
  if (response.status === 204) return null

  const text = await response.text()
  const data = text ? JSON.parse(text) : null
  if (!response.ok) {
    const fallback = response.status === 401 ? 'Usuário ou senha inválidos.' : `Erro ${response.status}`
    throw new ApiError(response.status, data?.mensagem || fallback, data?.campos)
  }
  return data
}

export const api = {
  get: (path) => request('GET', path),
  post: (path, body) => request('POST', path, body ?? {}),
  put: (path, body) => request('PUT', path, body),
  del: (path) => request('DELETE', path),
}

/** Monta uma mensagem amigável a partir de um erro da API (inclui erros de validação por campo). */
export function mensagemDeErro(e) {
  if (e instanceof ApiError && e.campos) {
    return `${e.message} ${Object.values(e.campos).join(' ')}`
  }
  return e?.message || 'Erro inesperado.'
}
