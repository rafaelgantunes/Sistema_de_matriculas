import { useEffect, useState } from 'react'
import { api, mensagemDeErro } from '../../api.js'
import { Alerta, Carregando, Vazio } from '../../components/ui.jsx'
import { formatarDataHora, formatarMoeda } from '../../format.js'

/** Cobranças registradas no Sistema de Cobranças (notificado a cada matrícula/cancelamento). */
export default function CobrancasTab() {
  const [cobrancas, setCobrancas] = useState(null)
  const [alerta, setAlerta] = useState(null)

  useEffect(() => {
    api.get('/cobrancas')
      .then(setCobrancas)
      .catch((e) => { setCobrancas([]); setAlerta({ tipo: 'erro', texto: mensagemDeErro(e) }) })
  }, [])

  if (!cobrancas) return <Carregando />

  return (
    <div>
      <div className="secao-cabecalho">
        <h2>Cobranças <span className="contador">{cobrancas.length}</span></h2>
      </div>
      <p className="ajuda">
        Notificações enviadas pelo Sistema de Matrículas ao Sistema de Cobranças. Cada aluno possui uma cobrança
        por semestre, atualizada a cada matrícula, cancelamento ou cancelamento de disciplina.
      </p>
      <Alerta alerta={alerta} onFechar={() => setAlerta(null)} />
      {cobrancas.length === 0 ? <Vazio>Nenhuma cobrança registrada.</Vazio> : (
        <div className="card sem-padding">
          <div className="tabela-container">
            <table>
              <thead>
                <tr><th>Semestre</th><th>Aluno</th><th>Matrícula</th><th>Disciplinas</th><th>Total</th><th>Atualizada em</th></tr>
              </thead>
              <tbody>
                {cobrancas.map((c) => (
                  <tr key={c.id}>
                    <td>{c.semestre}</td>
                    <td>{c.alunoNome}</td>
                    <td><span className="codigo">{c.alunoMatricula}</span></td>
                    <td title={c.itens.map((i) => i.nome).join(', ')}>{c.itens.map((i) => i.codigo).join(', ') || '—'}</td>
                    <td><strong>{formatarMoeda(c.valorTotal)}</strong></td>
                    <td>{formatarDataHora(c.dataAtualizacao)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  )
}
