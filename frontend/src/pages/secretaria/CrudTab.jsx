import { useCallback, useEffect, useState } from 'react'
import { api, mensagemDeErro } from '../../api.js'
import { Alerta, Carregando, Vazio } from '../../components/ui.jsx'

/**
 * Tela genérica de cadastro (listar, incluir, editar e excluir) usada pela secretaria
 * para alunos, professores, cursos e disciplinas.
 */
export default function CrudTab({ titulo, singular, endpoint, colunas, campos, formVazio, paraForm, paraPayload, onAlterado }) {
  const [itens, setItens] = useState([])
  const [carregando, setCarregando] = useState(true)
  const [form, setForm] = useState(null)
  const [editandoId, setEditandoId] = useState(null)
  const [salvando, setSalvando] = useState(false)
  const [alerta, setAlerta] = useState(null)
  const [filtro, setFiltro] = useState('')

  const carregar = useCallback(async () => {
    try {
      setItens(await api.get(endpoint))
    } catch (e) {
      setAlerta({ tipo: 'erro', texto: mensagemDeErro(e) })
    } finally {
      setCarregando(false)
    }
  }, [endpoint])

  useEffect(() => { carregar() }, [carregar])

  const novo = () => { setEditandoId(null); setForm({ ...formVazio }); setAlerta(null) }
  const editar = (item) => { setEditandoId(item.id); setForm(paraForm(item)); setAlerta(null) }
  const fechar = () => { setForm(null); setEditandoId(null) }

  const salvar = async (e) => {
    e.preventDefault()
    setSalvando(true)
    setAlerta(null)
    try {
      const payload = paraPayload(form)
      if (editandoId) await api.put(`${endpoint}/${editandoId}`, payload)
      else await api.post(endpoint, payload)
      setAlerta({ tipo: 'sucesso', texto: `${singular} ${editandoId ? 'atualizado(a)' : 'cadastrado(a)'} com sucesso.` })
      fechar()
      await carregar()
      onAlterado?.()
    } catch (err) {
      setAlerta({ tipo: 'erro', texto: mensagemDeErro(err) })
    } finally {
      setSalvando(false)
    }
  }

  const excluir = async (item) => {
    if (!confirm(`Excluir ${singular.toLowerCase()} "${item.nome}"?`)) return
    setAlerta(null)
    try {
      await api.del(`${endpoint}/${item.id}`)
      setAlerta({ tipo: 'sucesso', texto: `${singular} excluído(a).` })
      await carregar()
      onAlterado?.()
    } catch (err) {
      setAlerta({ tipo: 'erro', texto: mensagemDeErro(err) })
    }
  }

  const termo = filtro.trim().toLowerCase()
  const visiveis = termo
    ? itens.filter((i) => JSON.stringify(i).toLowerCase().includes(termo))
    : itens

  return (
    <div>
      <div className="secao-cabecalho">
        <h2>{titulo} <span className="contador">{itens.length}</span></h2>
        <div className="secao-acoes">
          <input className="busca" placeholder="Buscar…" value={filtro} onChange={(e) => setFiltro(e.target.value)} />
          <button className="btn btn-primario" onClick={novo}>+ Novo(a) {singular.toLowerCase()}</button>
        </div>
      </div>

      <Alerta alerta={alerta} onFechar={() => setAlerta(null)} />

      {form && (
        <form className="card formulario" onSubmit={salvar}>
          <h3>{editandoId ? `Editar ${singular.toLowerCase()}` : `Novo(a) ${singular.toLowerCase()}`}</h3>
          <div className="form-grid">
            {campos.map((c) => (
              <Campo
                key={c.nome}
                campo={c}
                valor={form[c.nome]}
                editando={Boolean(editandoId)}
                onChange={(v) => setForm((f) => ({ ...f, [c.nome]: v }))}
              />
            ))}
          </div>
          <div className="form-acoes">
            <button type="button" className="btn btn-ghost" onClick={fechar}>Cancelar</button>
            <button className="btn btn-primario" disabled={salvando}>{salvando ? 'Salvando…' : 'Salvar'}</button>
          </div>
        </form>
      )}

      {carregando ? <Carregando /> : visiveis.length === 0 ? <Vazio>Nenhum registro encontrado.</Vazio> : (
        <div className="card sem-padding">
          <div className="tabela-container">
            <table>
              <thead>
                <tr>{colunas.map((c) => <th key={c.rotulo}>{c.rotulo}</th>)}<th /></tr>
              </thead>
              <tbody>
                {visiveis.map((item) => (
                  <tr key={item.id}>
                    {colunas.map((c) => <td key={c.rotulo}>{c.render(item)}</td>)}
                    <td className="acoes">
                      <button className="btn btn-ghost btn-sm" onClick={() => editar(item)}>Editar</button>
                      <button className="btn btn-perigo-ghost btn-sm" onClick={() => excluir(item)}>Excluir</button>
                    </td>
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

function Campo({ campo, valor, editando, onChange }) {
  const obrigatorio = campo.obrigatorio && !(campo.opcionalNaEdicao && editando)
  const ajuda = editando && campo.ajudaEdicao ? campo.ajudaEdicao : campo.ajuda

  if (campo.tipo === 'multiselect') {
    const selecionados = valor ?? []
    const alternar = (id) => onChange(
      selecionados.includes(id) ? selecionados.filter((s) => s !== id) : [...selecionados, id],
    )
    return (
      <fieldset className="campo campo-largo">
        <span>{campo.rotulo}</span>
        <div className="checkbox-grid">
          {campo.opcoes.map((o) => (
            <label key={o.valor} className="checkbox">
              <input type="checkbox" checked={selecionados.includes(o.valor)} onChange={() => alternar(o.valor)} />
              {o.rotulo}
            </label>
          ))}
        </div>
      </fieldset>
    )
  }

  return (
    <label className="campo">
      <span>{campo.rotulo}{obrigatorio && ' *'}</span>
      {campo.tipo === 'select' ? (
        <select value={valor ?? ''} required={obrigatorio} onChange={(e) => onChange(e.target.value)}>
          <option value="">Selecione…</option>
          {campo.opcoes.map((o) => <option key={o.valor} value={o.valor}>{o.rotulo}</option>)}
        </select>
      ) : (
        <input
          type={campo.tipo ?? 'text'}
          value={valor ?? ''}
          required={obrigatorio}
          step={campo.step}
          min={campo.min}
          autoComplete={campo.tipo === 'password' ? 'new-password' : 'off'}
          onChange={(e) => onChange(e.target.value)}
        />
      )}
      {ajuda && <small className="campo-ajuda">{ajuda}</small>}
    </label>
  )
}
