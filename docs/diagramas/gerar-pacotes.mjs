// Gera o diagrama de pacotes UML do back-end (modelo de arquitetura) em SVG, sem dependências externas.
// Uso: node docs/diagramas/gerar-pacotes.mjs
// Cada seta tracejada é uma dependência «use»: o pacote de origem usa classes do pacote de destino.
import { writeFileSync } from 'node:fs'
import { dirname, join } from 'node:path'
import { fileURLToPath } from 'node:url'

const AQUI = dirname(fileURLToPath(import.meta.url))
const COR = { linha: '#334155', pacote: '#eff6ff', borda: '#1d4ed8', texto: '#0f172a', externo: '#f8fafc' }
const L = 340 // largura de um pacote
const A = 200 // altura de um pacote
const COLUNAS = [50, 470, 890]
const LINHAS = [160, 450, 740]

const esc = (s) => s.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;')

const pacotes = {
  dto: { col: 0, lin: 0, nome: 'dto', classes: ['LoginRequest · LoginResponse · UsuarioResponse', 'AlunoRequest/Response · ProfessorRequest/Response', 'SecretarioRequest/Response · CursoRequest', 'DisciplinaRequest · CurriculoRequest', 'OfertaRequest/Response · MatriculaRequest/Response', 'AlunoMatriculadoResponse · CobrancaResponse', 'EncerramentoResponse · ErroResponse'] },
  controller: { col: 1, lin: 0, nome: 'controller', classes: ['AuthController · AlunoController', 'ProfessorController · SecretarioController', 'CursoController · DisciplinaController', 'CurriculoController · OfertaController', 'MatriculaController · CobrancaController'] },
  security: { col: 2, lin: 0, nome: 'security', classes: ['TokenService (JWT HS256)'] },
  exception: { col: 0, lin: 1, nome: 'exception', classes: ['RegraNegocioException', 'RecursoNaoEncontradoException', 'CredenciaisInvalidasException', 'GlobalExceptionHandler'] },
  service: { col: 1, lin: 1, nome: 'service', classes: ['AuthService · UsuarioService', 'AlunoService · ProfessorService · SecretarioService', 'CursoService · DisciplinaService', 'CurriculoService · MatriculaService', 'CobrancaService · OfertaAssembler', 'EncerramentoAutomatico (@Scheduled)'] },
  config: { col: 2, lin: 1, nome: 'config', classes: ['SecurityConfig', 'DataSeeder'] },
  integration: { col: 0, lin: 2, nome: 'integration', classes: ['«interface» SistemaCobrancas', 'SistemaCobrancasSimulado'] },
  model: { col: 1, lin: 2, nome: 'model', classes: ['Usuario · Aluno · Professor · Secretario', 'Curso · Disciplina', 'Curriculo · PeriodoMatricula · Oferta', 'Matricula · Cobranca · ItemCobranca', 'Perfil · StatusCurriculo · StatusOferta', 'TipoMatricula · StatusMatricula'] },
  repository: { col: 2, lin: 2, nome: 'repository', classes: ['AlunoRepository · ProfessorRepository', 'SecretarioRepository · CursoRepository', 'DisciplinaRepository · CurriculoRepository', 'OfertaRepository · MatriculaRepository', 'CobrancaRepository', '(Spring Data MongoDB)'] },
}

const dependencias = [
  ['controller', 'service'], ['controller', 'dto'],
  ['service', 'dto'], ['service', 'model'], ['service', 'repository'], ['service', 'integration'],
  ['service', 'exception'], ['service', 'security'],
  ['config', 'security'], ['config', 'service'], ['config', 'repository'], ['config', 'model'],
  ['repository', 'model'], ['integration', 'model'], ['integration', 'repository'],
  ['model', 'exception'], ['exception', 'dto'],
]
// Dependências com rota manual (para não atravessar outro pacote).
const rotas = {
  'integration>repository': [[COLUNAS[0] + L / 2, LINHAS[2] + A], [COLUNAS[0] + L / 2, LINHAS[2] + A + 30],
    [COLUNAS[2] + L / 2, LINHAS[2] + A + 30], [COLUNAS[2] + L / 2, LINHAS[2] + A]],
}

function retangulo(p) {
  return { x: COLUNAS[p.col], y: LINHAS[p.lin], w: L, h: A }
}

// Interseção da reta centro→alvo com a borda do retângulo.
function borda(r, px, py) {
  const cx = r.x + r.w / 2
  const cy = r.y + r.h / 2
  const dx = px - cx
  const dy = py - cy
  const t = Math.min(Math.abs((r.w / 2) / (dx || 1e-9)), Math.abs((r.h / 2) / (dy || 1e-9)))
  return [cx + dx * t, cy + dy * t]
}

function pacote(p) {
  const r = retangulo(p)
  const abaL = 130
  const linhas = p.classes.map((c, i) =>
    `<text x="${r.x + 14}" y="${r.y + 54 + i * 19}" class="classe">${esc(c)}</text>`).join('')
  return `
  <rect x="${r.x}" y="${r.y - 26}" width="${abaL}" height="26" fill="${COR.pacote}" stroke="${COR.borda}" stroke-width="1.5"/>
  <text x="${r.x + 12}" y="${r.y - 8}" class="nome">${esc(p.nome)}</text>
  <rect x="${r.x}" y="${r.y}" width="${r.w}" height="${r.h}" fill="${COR.pacote}" stroke="${COR.borda}" stroke-width="1.5"/>
  ${linhas}`
}

function dependencia([de, para]) {
  const rota = rotas[`${de}>${para}`]
  let pontos
  if (rota) {
    pontos = rota
  } else {
    const a = retangulo(pacotes[de])
    const b = retangulo(pacotes[para])
    const ca = [a.x + a.w / 2, a.y + a.h / 2]
    const cb = [b.x + b.w / 2, b.y + b.h / 2]
    pontos = [borda(a, ...cb), borda(b, ...ca)]
    // pequena folga para a seta não encostar na aba do pacote de destino
  }
  const d = pontos.map((p, i) => `${i ? 'L' : 'M'}${p[0].toFixed(1)},${p[1].toFixed(1)}`).join(' ')
  return `<path d="${d}" fill="none" stroke="${COR.linha}" stroke-width="1.3" stroke-dasharray="7 4" marker-end="url(#seta)"/>`
}

const largura = 1280
const altura = 1040
const svg = `<svg xmlns="http://www.w3.org/2000/svg" width="${largura}" height="${altura}" viewBox="0 0 ${largura} ${altura}" font-family="Segoe UI, Inter, Arial, sans-serif">
  <defs>
    <marker id="seta" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="10" markerHeight="10" orient="auto-start-reverse">
      <path d="M0,0 L10,5 L0,10" fill="none" stroke="${COR.linha}" stroke-width="1.6"/>
    </marker>
    <style>
      .titulo { font-size: 18px; font-weight: 700; fill: ${COR.texto}; }
      .nome { font-size: 14px; font-weight: 700; fill: ${COR.borda}; }
      .classe { font-size: 12.5px; fill: ${COR.texto}; }
      .externo { font-size: 14px; font-weight: 700; fill: #334155; }
      .legenda { font-size: 12px; fill: #475569; }
    </style>
  </defs>
  <rect width="100%" height="100%" fill="#fff"/>
  <text x="24" y="32" class="titulo">Diagrama de Pacotes — back-end (v3)</text>
  <rect x="20" y="70" width="190" height="24" fill="${COR.externo}" stroke="${COR.linha}" stroke-width="1.3"/>
  <text x="30" y="87" class="externo">br.pucminas.matriculas</text>
  <rect x="20" y="94" width="${largura - 40}" height="${altura - 150}" fill="${COR.externo}" stroke="${COR.linha}" stroke-width="1.3"/>
  ${dependencias.map(dependencia).join('\n  ')}
  ${Object.values(pacotes).map(pacote).join('\n')}
  <text x="24" y="${altura - 24}" class="legenda">Seta tracejada = dependência «use» (o pacote de origem usa classes do pacote de destino). Camadas: controller → service → model/repository; integration isola o Sistema de Cobranças externo.</text>
</svg>
`
writeFileSync(join(AQUI, 'v3/pacotes.svg'), svg)
console.log('gerado: v3/pacotes.svg')
