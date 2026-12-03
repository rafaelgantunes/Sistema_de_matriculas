// Gera os diagramas de casos de uso (notação UML) em SVG, sem dependências externas.
// Uso: node docs/diagramas/gerar-casos-de-uso.mjs
// Para alterar um diagrama, edite os dados (atores, casos de uso, associações) abaixo e execute novamente.
import { writeFileSync } from 'node:fs'
import { dirname, join } from 'node:path'
import { fileURLToPath } from 'node:url'

const AQUI = dirname(fileURLToPath(import.meta.url))
const COR = { linha: '#334155', caso: '#eff6ff', borda: '#1d4ed8', texto: '#0f172a', sistema: '#f8fafc' }
const RX = 138
const RY = 28

const esc = (s) => s.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;')

function ator(a) {
  const { x, y, nome, estereotipo } = a
  const corpo = `
    <circle cx="${x}" cy="${y - 34}" r="11" fill="#fff" stroke="${COR.linha}" stroke-width="2"/>
    <line x1="${x}" y1="${y - 23}" x2="${x}" y2="${y + 6}" stroke="${COR.linha}" stroke-width="2"/>
    <line x1="${x - 18}" y1="${y - 13}" x2="${x + 18}" y2="${y - 13}" stroke="${COR.linha}" stroke-width="2"/>
    <line x1="${x}" y1="${y + 6}" x2="${x - 15}" y2="${y + 30}" stroke="${COR.linha}" stroke-width="2"/>
    <line x1="${x}" y1="${y + 6}" x2="${x + 15}" y2="${y + 30}" stroke="${COR.linha}" stroke-width="2"/>`
  const rotulo = (estereotipo ? `<text x="${x}" y="${y + 50}" class="estereotipo">«${estereotipo}»</text>` : '') +
    `<text x="${x}" y="${y + (estereotipo ? 66 : 50)}" class="ator">${esc(nome)}</text>`
  return corpo + rotulo
}

function caso(c) {
  const linhas = c.nome.split('\n')
  const texto = linhas.map((l, i) =>
    `<text x="${c.x}" y="${c.y + 5 + (i - (linhas.length - 1) / 2) * 15}" class="caso">${esc(l)}</text>`).join('')
  return `<ellipse cx="${c.x}" cy="${c.y}" rx="${RX}" ry="${RY}" fill="${COR.caso}" stroke="${COR.borda}" stroke-width="1.5"/>${texto}`
}

/** Associação ator–caso de uso: liga o ator à extremidade da elipse voltada para ele (evita cruzar outros casos). */
function associacao(a, c) {
  const alvoY = a.y - 5
  const ladoEsquerdo = a.x < c.x
  const ex = ladoEsquerdo ? c.x - RX : c.x + RX
  const ax = a.x + (ladoEsquerdo ? 24 : -24)
  return `<line x1="${ax}" y1="${alvoY}" x2="${ex}" y2="${c.y}" stroke="${COR.linha}" stroke-width="1.4"/>`
}

/** Dependência «include»/«extend» como poligonal tracejada com seta aberta no destino. */
function dependencia({ pontos, rotulo, posRotulo, vertical }) {
  const d = pontos.map((p, i) => `${i ? 'L' : 'M'}${p[0]},${p[1]}`).join(' ')
  let texto = ''
  if (rotulo) {
    const [x, y] = posRotulo
    const giro = vertical ? ` transform="rotate(-90 ${x} ${y})"` : ''
    texto = `<text x="${x}" y="${y}" class="estereotipo"${giro}>«${rotulo}»</text>`
  }
  return `<path d="${d}" fill="none" stroke="${COR.linha}" stroke-width="1.3" stroke-dasharray="6 4" marker-end="url(#seta-aberta)"/>${texto}`
}

/** Generalização entre atores (triângulo vazado no ator pai). */
function generalizacao(pontos) {
  const d = pontos.map((p, i) => `${i ? 'L' : 'M'}${p[0]},${p[1]}`).join(' ')
  return `<path d="${d}" fill="none" stroke="${COR.linha}" stroke-width="1.4" marker-end="url(#triangulo)"/>`
}

function gerar({ arquivo, titulo, largura, altura, sistema, atores, casos, associacoes, dependencias, generalizacoes }) {
  const porId = Object.fromEntries(casos.map((c) => [c.id, c]))
  const atorPorId = Object.fromEntries(atores.map((a) => [a.id, a]))
  const svg = `<svg xmlns="http://www.w3.org/2000/svg" width="${largura}" height="${altura}" viewBox="0 0 ${largura} ${altura}" font-family="Segoe UI, Inter, Arial, sans-serif">
  <defs>
    <marker id="seta-aberta" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="9" markerHeight="9" orient="auto-start-reverse">
      <path d="M0,0 L10,5 L0,10" fill="none" stroke="${COR.linha}" stroke-width="1.5"/>
    </marker>
    <marker id="triangulo" viewBox="0 0 12 12" refX="11" refY="6" markerWidth="13" markerHeight="13" orient="auto-start-reverse">
      <path d="M0,0 L12,6 L0,12 Z" fill="#fff" stroke="${COR.linha}" stroke-width="1.3"/>
    </marker>
    <style>
      .caso { font-size: 13px; text-anchor: middle; fill: ${COR.texto}; }
      .ator { font-size: 14px; font-weight: 600; text-anchor: middle; fill: ${COR.texto}; }
      .estereotipo { font-size: 11.5px; font-style: italic; text-anchor: middle; fill: #475569; }
      .titulo { font-size: 18px; font-weight: 700; fill: ${COR.texto}; }
      .sistema { font-size: 15px; font-weight: 700; text-anchor: middle; fill: ${COR.borda}; }
    </style>
  </defs>
  <rect width="100%" height="100%" fill="#fff"/>
  <text x="24" y="34" class="titulo">${esc(titulo)}</text>
  <rect x="${sistema.x}" y="${sistema.y}" width="${sistema.w}" height="${sistema.h}" rx="14" fill="${COR.sistema}" stroke="${COR.linha}" stroke-width="1.5"/>
  <text x="${sistema.x + sistema.w / 2}" y="${sistema.y + 26}" class="sistema">Sistema de Matrículas</text>
  ${(generalizacoes ?? []).map(generalizacao).join('\n  ')}
  ${associacoes.map(([a, c]) => associacao(atorPorId[a], porId[c])).join('\n  ')}
  ${(dependencias ?? []).map(dependencia).join('\n  ')}
  ${casos.map(caso).join('\n  ')}
  ${atores.map(ator).join('\n  ')}
</svg>
`
  writeFileSync(join(AQUI, arquivo), svg)
  console.log('gerado:', arquivo)
}

// ---------------------------------------------------------------------------
// v1 — modelo de análise inicial (a partir da descrição do Product Owner)
// ---------------------------------------------------------------------------
gerar({
  arquivo: 'v1/casos-de-uso.svg',
  titulo: 'Diagrama de Casos de Uso — v1 (análise inicial)',
  largura: 1180,
  altura: 700,
  sistema: { x: 280, y: 60, w: 630, h: 620 },
  atores: [
    { id: 'usuario', nome: 'Usuário', x: 150, y: 150 },
    { id: 'aluno', nome: 'Aluno', x: 170, y: 330 },
    { id: 'professor', nome: 'Professor', x: 110, y: 560 },
    { id: 'secretaria', nome: 'Secretaria', x: 1060, y: 340 },
    { id: 'cobrancas', nome: 'Sistema de Cobranças', estereotipo: 'sistema', x: 1060, y: 590 },
  ],
  generalizacoes: [
    [[170, 285], [158, 210]],
    [[110, 515], [144, 210]],
    [[1060, 295], [1060, 48], [150, 48], [150, 104]],
  ],
  casos: [
    { id: 'login', nome: 'Efetuar login', x: 440, y: 145 },
    { id: 'matricular', nome: 'Matricular-se em disciplinas', x: 440, y: 290 },
    { id: 'cancelar', nome: 'Cancelar matrícula', x: 440, y: 370 },
    { id: 'alunos', nome: 'Consultar alunos\nmatriculados', x: 440, y: 560 },
    { id: 'curriculo', nome: 'Gerar currículo do semestre', x: 750, y: 220 },
    { id: 'disciplinas', nome: 'Manter disciplinas', x: 750, y: 300 },
    { id: 'professores', nome: 'Manter professores', x: 750, y: 380 },
    { id: 'manterAlunos', nome: 'Manter alunos', x: 750, y: 460 },
    { id: 'notificar', nome: 'Notificar cobrança', x: 750, y: 590 },
  ],
  associacoes: [
    ['usuario', 'login'],
    ['aluno', 'matricular'], ['aluno', 'cancelar'],
    ['professor', 'alunos'],
    ['secretaria', 'curriculo'], ['secretaria', 'disciplinas'],
    ['secretaria', 'professores'], ['secretaria', 'manterAlunos'],
    ['cobrancas', 'notificar'],
  ],
  dependencias: [
    { pontos: [[578, 290], [595, 290], [595, 590], [612 - 1, 590]], rotulo: 'include', posRotulo: [590, 470], vertical: true },
  ],
})

// ---------------------------------------------------------------------------
// v3 — revisão: alternativas, curso do aluno, encerramento automático, usuários da secretaria
// ---------------------------------------------------------------------------
{
  const LX3 = 495
  const RX3 = 820
  const CANAL3 = 657
  gerar({
    arquivo: 'v3/casos-de-uso.svg',
    titulo: 'Diagrama de Casos de Uso — v3 (revisado)',
    largura: 1300,
    altura: 1110,
    sistema: { x: 330, y: 60, w: 650, h: 1030 },
    atores: [
      { id: 'usuario', nome: 'Usuário', x: 160, y: 150 },
      { id: 'aluno', nome: 'Aluno', x: 180, y: 420 },
      { id: 'professor', nome: 'Professor', x: 120, y: 860 },
      { id: 'tempo', nome: 'Tempo', estereotipo: 'sistema', x: 1150, y: 200 },
      { id: 'secretaria', nome: 'Secretaria', x: 1150, y: 560 },
      { id: 'cobrancas', nome: 'Sistema de Cobranças', estereotipo: 'sistema', x: 1150, y: 975 },
    ],
    casos: [
      { id: 'login', nome: 'UC01 Efetuar login', x: LX3, y: 145 },
      { id: 'ofertas', nome: 'UC02 Consultar disciplinas\nofertadas do seu curso', x: LX3, y: 290 },
      { id: 'matricular', nome: 'UC03 Matricular-se (4 de 1ª opção\n+ 2 alternativas)', x: LX3, y: 375 },
      { id: 'cancelar', nome: 'UC04 Cancelar matrícula', x: LX3, y: 460 },
      { id: 'minhas', nome: 'UC05 Consultar matrículas\ne cobranças', x: LX3, y: 545 },
      { id: 'alunos', nome: 'UC06 Consultar alunos\nmatriculados por disciplina', x: LX3, y: 860 },
      { id: 'encerrar', nome: 'UC09 Encerrar período (ativar/\ncancelar disciplinas, alternativas)', x: RX3, y: 210 },
      { id: 'curriculo', nome: 'UC07 Gerar currículo do\nsemestre (ofertas)', x: RX3, y: 292 },
      { id: 'abrir', nome: 'UC08 Abrir período de matrículas', x: RX3, y: 374 },
      { id: 'manterAlunos', nome: 'UC11 Manter alunos', x: RX3, y: 456 },
      { id: 'manterProf', nome: 'UC12 Manter professores', x: RX3, y: 538 },
      { id: 'manterCursos', nome: 'UC13 Manter cursos', x: RX3, y: 620 },
      { id: 'manterDisc', nome: 'UC14 Manter disciplinas', x: RX3, y: 702 },
      { id: 'manterSec', nome: 'UC16 Manter usuários\nda secretaria', x: RX3, y: 784 },
      { id: 'cobrancasSec', nome: 'UC15 Consultar cobranças', x: RX3, y: 866 },
      { id: 'notificar', nome: 'UC10 Notificar Sistema\nde Cobranças', x: RX3, y: 975 },
    ],
    generalizacoes: [
      [[180, 375], [168, 210]],
      [[120, 815], [154, 210]],
      [[1150, 515], [1150, 480], [1250, 480], [1250, 48], [160, 48], [160, 104]],
    ],
    associacoes: [
      ['usuario', 'login'],
      ['aluno', 'ofertas'], ['aluno', 'matricular'], ['aluno', 'cancelar'], ['aluno', 'minhas'],
      ['professor', 'alunos'],
      ['tempo', 'encerrar'],
      ['secretaria', 'encerrar'], ['secretaria', 'curriculo'], ['secretaria', 'abrir'],
      ['secretaria', 'manterAlunos'], ['secretaria', 'manterProf'], ['secretaria', 'manterCursos'],
      ['secretaria', 'manterDisc'], ['secretaria', 'manterSec'], ['secretaria', 'cobrancasSec'],
      ['cobrancas', 'notificar'],
    ],
    dependencias: [
      { pontos: [[LX3 + RX, 375], [CANAL3, 375], [CANAL3, 975], [RX3 - RX - 1, 975]], rotulo: 'include', posRotulo: [CANAL3 - 5, 720], vertical: true },
      { pontos: [[LX3 + RX, 460], [CANAL3, 460], [CANAL3, 975], [RX3 - RX - 1, 975]] },
      { pontos: [[RX3 - RX, 210], [CANAL3, 210], [CANAL3, 975], [RX3 - RX - 1, 975]] },
    ],
  })
}

// ---------------------------------------------------------------------------
// v2 — versão revisada e implementada
// ---------------------------------------------------------------------------
const LX = 495 // coluna de casos de uso do aluno/professor
const RX2 = 820 // coluna de casos de uso da secretaria
const CANAL = 657 // corredor vertical entre as colunas para as dependências «include»
gerar({
  arquivo: 'v2/casos-de-uso.svg',
  titulo: 'Diagrama de Casos de Uso — v2 (implementado)',
  largura: 1300,
  altura: 1010,
  sistema: { x: 330, y: 60, w: 650, h: 930 },
  atores: [
    { id: 'usuario', nome: 'Usuário', x: 160, y: 150 },
    { id: 'aluno', nome: 'Aluno', x: 180, y: 420 },
    { id: 'professor', nome: 'Professor', x: 120, y: 790 },
    { id: 'secretaria', nome: 'Secretaria', x: 1150, y: 470 },
    { id: 'cobrancas', nome: 'Sistema de Cobranças', estereotipo: 'sistema', x: 1150, y: 890 },
  ],
  casos: [
    { id: 'login', nome: 'UC01 Efetuar login', x: LX, y: 145 },
    { id: 'ofertas', nome: 'UC02 Consultar disciplinas ofertadas', x: LX, y: 290 },
    { id: 'matricular', nome: 'UC03 Matricular-se em disciplina\n(4 obrigatórias + 2 optativas)', x: LX, y: 375 },
    { id: 'cancelar', nome: 'UC04 Cancelar matrícula', x: LX, y: 460 },
    { id: 'minhas', nome: 'UC05 Consultar matrículas\ne cobranças', x: LX, y: 545 },
    { id: 'alunos', nome: 'UC06 Consultar alunos\nmatriculados por disciplina', x: LX, y: 790 },
    { id: 'curriculo', nome: 'UC07 Gerar currículo do\nsemestre (ofertas)', x: RX2, y: 200 },
    { id: 'abrir', nome: 'UC08 Abrir período de matrículas', x: RX2, y: 282 },
    { id: 'encerrar', nome: 'UC09 Encerrar período\n(ativar/cancelar disciplinas)', x: RX2, y: 364 },
    { id: 'manterAlunos', nome: 'UC11 Manter alunos', x: RX2, y: 446 },
    { id: 'manterProf', nome: 'UC12 Manter professores', x: RX2, y: 528 },
    { id: 'manterCursos', nome: 'UC13 Manter cursos', x: RX2, y: 610 },
    { id: 'manterDisc', nome: 'UC14 Manter disciplinas', x: RX2, y: 692 },
    { id: 'cobrancasSec', nome: 'UC15 Consultar cobranças', x: RX2, y: 774 },
    { id: 'notificar', nome: 'UC10 Notificar Sistema\nde Cobranças', x: RX2, y: 890 },
  ],
  generalizacoes: [
    [[180, 375], [168, 210]],
    [[120, 745], [154, 210]],
    [[1150, 425], [1150, 48], [160, 48], [160, 104]],
  ],
  associacoes: [
    ['usuario', 'login'],
    ['aluno', 'ofertas'], ['aluno', 'matricular'], ['aluno', 'cancelar'], ['aluno', 'minhas'],
    ['professor', 'alunos'],
    ['secretaria', 'curriculo'], ['secretaria', 'abrir'], ['secretaria', 'encerrar'],
    ['secretaria', 'manterAlunos'], ['secretaria', 'manterProf'], ['secretaria', 'manterCursos'],
    ['secretaria', 'manterDisc'], ['secretaria', 'cobrancasSec'],
    ['cobrancas', 'notificar'],
  ],
  dependencias: [
    // UC03, UC04 e UC09 incluem UC10 (corredor vertical compartilhado, rótulo único no tronco).
    { pontos: [[LX + RX, 375], [CANAL, 375], [CANAL, 890], [RX2 - RX - 1, 890]], rotulo: 'include', posRotulo: [CANAL - 5, 700], vertical: true },
    { pontos: [[LX + RX, 460], [CANAL, 460], [CANAL, 890], [RX2 - RX - 1, 890]] },
    { pontos: [[RX2 - RX, 364], [CANAL, 364], [CANAL, 890], [RX2 - RX - 1, 890]] },
  ],
})
