import { useCallback, useEffect, useState, type FormEvent } from 'react'
import { Link, useParams } from 'react-router-dom'
import {
  api,
  formatarCnpj,
  rotuloStatus,
  STATUS,
  type AcDetalhe,
  type Historico,
  type Status,
  type Usuario,
} from '../api'

export function DetalheAc({ usuario }: { usuario: Usuario }) {
  const { id = '' } = useParams()
  const [ac, setAc] = useState<AcDetalhe>()
  const [historico, setHistorico] = useState<Historico[]>([])
  const [erro, setErro] = useState<string>()

  const carregar = useCallback(() => {
    api.detalharAc(id).then(setAc).catch((e: Error) => setErro(e.message))
    api.historico(id).then(setHistorico).catch(() => setHistorico([]))
  }, [id])

  useEffect(carregar, [carregar])

  if (erro) return <p className="erro">{erro}</p>
  if (!ac) return <p>Carregando…</p>

  return (
    <section>
      <p className="cadeia">
        {ac.cadeia.map((s) => (
          <span key={s.id}>
            <Link to={`/acs/${s.id}`}>{s.nome}</Link> ›{' '}
          </span>
        ))}
        <strong>{ac.nome}</strong>
      </p>
      <h1>{ac.nome}</h1>
      <dl className="ficha">
        <dt>CNPJ</dt>
        <dd>{formatarCnpj(ac.cnpj)}</dd>
        <dt>Nível</dt>
        <dd>{ac.nivel}</dd>
        <dt>Status</dt>
        <dd>
          <span className={`status ${ac.status}`}>{rotuloStatus(ac.status)}</span>
        </dd>
        <dt>UF</dt>
        <dd>{ac.uf}</dd>
        <dt>Credenciada em</dt>
        <dd>{ac.dataCredenciamento ?? '—'}</dd>
        <dt>Site</dt>
        <dd>
          {ac.site ? (
            <a href={ac.site} rel="noopener noreferrer" target="_blank">
              {ac.site}
            </a>
          ) : (
            '—'
          )}
        </dd>
      </dl>

      {usuario.papeis.includes('GESTOR') && <MudarStatus ac={ac} aoConcluir={carregar} />}

      <h2>ACs subordinadas ({ac.subordinadas.length})</h2>
      <ul>
        {ac.subordinadas.map((s) => (
          <li key={s.id}>
            <Link to={`/acs/${s.id}`}>{s.nome}</Link> · {rotuloStatus(s.status)}
          </li>
        ))}
      </ul>

      <h2>ARs vinculadas ({ac.ars.length})</h2>
      <ul>
        {ac.ars.map((r) => (
          <li key={r.id}>
            {r.nome} · {r.municipio}/{r.uf} · {rotuloStatus(r.status)}
          </li>
        ))}
      </ul>

      <h2>Histórico de status</h2>
      <ul>
        {historico.map((h, i) => (
          <li key={i}>
            {new Date(h.ocorridoEm).toLocaleString('pt-BR')}:{' '}
            {h.statusAnterior ? rotuloStatus(h.statusAnterior) : 'início'} → {rotuloStatus(h.statusNovo)}
            {h.motivo && <em> ({h.motivo})</em>}
          </li>
        ))}
      </ul>
    </section>
  )
}

function MudarStatus({ ac, aoConcluir }: { ac: AcDetalhe; aoConcluir: () => void }) {
  const [mensagem, setMensagem] = useState<string>()

  async function enviar(e: FormEvent<HTMLFormElement>) {
    e.preventDefault()
    const dados = new FormData(e.currentTarget)
    try {
      await api.mudarStatusAc(ac.id, dados.get('status') as Status, String(dados.get('motivo')))
      setMensagem('Status alterado.')
      aoConcluir()
    } catch (erro) {
      setMensagem((erro as Error).message)
    }
  }

  return (
    <form className="gestor" onSubmit={enviar}>
      <h2>Mudar status (gestor)</h2>
      <select name="status" required>
        {STATUS.filter((s) => s !== ac.status).map((s) => (
          <option key={s} value={s}>
            {rotuloStatus(s)}
          </option>
        ))}
      </select>
      <textarea name="motivo" required minLength={10} maxLength={1000} placeholder="Motivo e ato normativo" />
      <button type="submit">Aplicar</button>
      {mensagem && <p>{mensagem}</p>}
    </form>
  )
}
