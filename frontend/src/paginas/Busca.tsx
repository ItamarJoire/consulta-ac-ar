import { useEffect, useState, type FormEvent } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import { api, formatarCnpj, rotuloStatus, STATUS, UFS, type AcResumo, type ArResumo, type Pagina } from '../api'

type Tipo = 'acs' | 'ars'

export function Busca() {
  const [params, setParams] = useSearchParams()
  const tipo: Tipo = params.get('tipo') === 'ars' ? 'ars' : 'acs'
  const [resultado, setResultado] = useState<Pagina<AcResumo | ArResumo>>()
  const [erro, setErro] = useState<string>()

  useEffect(() => {
    const filtros = {
      nome: params.get('nome') ?? undefined,
      uf: params.get('uf') ?? undefined,
      status: params.get('status') ?? undefined,
      nivel: tipo === 'acs' ? (params.get('nivel') ?? undefined) : undefined,
      page: params.get('page') ?? undefined,
    }
    setErro(undefined)
    const chamada: Promise<Pagina<AcResumo | ArResumo>> =
      tipo === 'acs' ? api.buscarAcs(filtros) : api.buscarArs(filtros)
    chamada.then(setResultado).catch((e: Error) => setErro(e.message))
  }, [params, tipo])

  function filtrar(e: FormEvent<HTMLFormElement>) {
    e.preventDefault()
    const dados = new FormData(e.currentTarget)
    const novos = new URLSearchParams({ tipo })
    for (const [k, v] of dados.entries()) if (typeof v === 'string' && v) novos.set(k, v)
    setParams(novos)
  }

  function irParaPagina(p: number) {
    const novos = new URLSearchParams(params)
    novos.set('page', String(p))
    setParams(novos)
  }

  return (
    <section>
      <nav className="abas">
        <button className={tipo === 'acs' ? 'ativa' : ''} onClick={() => setParams({ tipo: 'acs' })}>
          Autoridades Certificadoras
        </button>
        <button className={tipo === 'ars' ? 'ativa' : ''} onClick={() => setParams({ tipo: 'ars' })}>
          Autoridades de Registro
        </button>
      </nav>

      <form className="filtros" onSubmit={filtrar} key={tipo}>
        <input name="nome" placeholder="Nome contém…" defaultValue={params.get('nome') ?? ''} maxLength={100} />
        <select name="uf" defaultValue={params.get('uf') ?? ''}>
          <option value="">UF</option>
          {UFS.map((uf) => (
            <option key={uf}>{uf}</option>
          ))}
        </select>
        <select name="status" defaultValue={params.get('status') ?? ''}>
          <option value="">Status</option>
          {STATUS.map((s) => (
            <option key={s} value={s}>
              {rotuloStatus(s)}
            </option>
          ))}
        </select>
        {tipo === 'acs' && (
          <select name="nivel" defaultValue={params.get('nivel') ?? ''}>
            <option value="">Nível</option>
            <option value="RAIZ">Raiz</option>
            <option value="PRIMEIRO">1º nível</option>
            <option value="SEGUNDO">2º nível</option>
          </select>
        )}
        <button type="submit">Buscar</button>
      </form>

      {erro && <p className="erro">{erro}</p>}
      {resultado && (
        <>
          <p className="total">{resultado.total} resultado(s)</p>
          <table>
            <thead>
              <tr>
                <th>Nome</th>
                <th>CNPJ</th>
                <th>{tipo === 'acs' ? 'Nível' : 'AC vinculada'}</th>
                <th>UF</th>
                <th>Status</th>
              </tr>
            </thead>
            <tbody>
              {resultado.itens.map((item) => (
                <tr key={item.id}>
                  <td>{'nivel' in item ? <Link to={`/acs/${item.id}`}>{item.nome}</Link> : item.nome}</td>
                  <td>{formatarCnpj(item.cnpj)}</td>
                  <td>{'nivel' in item ? item.nivel : <Link to={`/acs/${item.acId}`}>{item.acNome}</Link>}</td>
                  <td>{item.uf}</td>
                  <td>
                    <span className={`status ${item.status}`}>{rotuloStatus(item.status)}</span>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
          {resultado.totalPaginas > 1 && (
            <div className="paginacao">
              <button disabled={resultado.pagina === 0} onClick={() => irParaPagina(resultado.pagina - 1)}>
                Anterior
              </button>
              <span>
                Página {resultado.pagina + 1} de {resultado.totalPaginas}
              </span>
              <button
                disabled={resultado.pagina + 1 >= resultado.totalPaginas}
                onClick={() => irParaPagina(resultado.pagina + 1)}
              >
                Próxima
              </button>
            </div>
          )}
        </>
      )}
    </section>
  )
}
