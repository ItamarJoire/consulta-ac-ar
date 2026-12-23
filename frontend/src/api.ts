// Cliente da API. O navegador nunca recebe token: a sessão vive no servidor (padrão BFF)
// e só um cookie HttpOnly viaja. Para escritas, devolvemos o token CSRF no header.

export type Status = 'EM_CREDENCIAMENTO' | 'CREDENCIADA' | 'SUSPENSA' | 'DESCREDENCIADA' | 'EXTINTA'
export type Nivel = 'RAIZ' | 'PRIMEIRO' | 'SEGUNDO'

export interface Pagina<T> {
  itens: T[]
  pagina: number
  tamanho: number
  total: number
  totalPaginas: number
}

export interface AcResumo {
  id: string
  nome: string
  cnpj: string
  nivel: Nivel
  status: Status
  uf: string
}

export interface ArResumo {
  id: string
  nome: string
  cnpj: string
  status: Status
  uf: string
  municipio: string
  acId: string
  acNome: string
}

export interface AcDetalhe extends AcResumo {
  site: string | null
  dataCredenciamento: string | null
  atualizadoEm: string
  versao: number
  cadeia: AcResumo[]
  subordinadas: AcResumo[]
  ars: ArResumo[]
}

export interface Historico {
  statusAnterior: Status | null
  statusNovo: Status
  motivo: string | null
  ocorridoEm: string
}

export interface Usuario {
  autenticado: boolean
  nome: string | null
  papeis: string[]
}

export class ErroApi extends Error {
  constructor(
    public readonly status: number,
    mensagem: string,
  ) {
    super(mensagem)
  }
}

export const STATUS: Status[] = ['EM_CREDENCIAMENTO', 'CREDENCIADA', 'SUSPENSA', 'DESCREDENCIADA', 'EXTINTA']
export const UFS = 'AC AL AP AM BA CE DF ES GO MA MT MS MG PA PB PR PE PI RJ RN RS RO RR SC SP SE TO'.split(' ')

export function rotuloStatus(s: Status): string {
  return s.replace('_', ' ').toLowerCase().replace(/^\w/, (c) => c.toUpperCase())
}

export function formatarCnpj(c: string): string {
  return c.length === 14 ? `${c.slice(0, 2)}.${c.slice(2, 5)}.${c.slice(5, 8)}/${c.slice(8, 12)}-${c.slice(12)}` : c
}

function lerCookie(nome: string): string | undefined {
  return document.cookie
    .split('; ')
    .find((c) => c.startsWith(nome + '='))
    ?.split('=')[1]
}

async function requisitar<T>(caminho: string, init: RequestInit = {}): Promise<T> {
  const metodo = (init.method ?? 'GET').toUpperCase()
  const headers = new Headers(init.headers)
  headers.set('Accept', 'application/json')
  if (metodo !== 'GET') {
    const csrf = lerCookie('XSRF-TOKEN')
    if (csrf) headers.set('X-XSRF-TOKEN', decodeURIComponent(csrf))
    if (init.body) headers.set('Content-Type', 'application/json')
  }
  const resposta = await fetch(caminho, { ...init, headers, credentials: 'same-origin' })
  if (!resposta.ok) {
    let detalhe = `Erro ${resposta.status}`
    try {
      const problema = await resposta.json()
      detalhe = problema.detail ?? problema.title ?? detalhe
    } catch {
      /* resposta sem corpo */
    }
    throw new ErroApi(resposta.status, detalhe)
  }
  return resposta.status === 204 ? (undefined as T) : resposta.json()
}

function query(filtros: Record<string, string | number | undefined>): string {
  const p = new URLSearchParams()
  Object.entries(filtros).forEach(([k, v]) => v !== undefined && v !== '' && p.set(k, String(v)))
  return p.toString()
}

export const api = {
  eu: () => requisitar<Usuario>('/api/me'),
  buscarAcs: (f: Record<string, string | number | undefined>) =>
    requisitar<Pagina<AcResumo>>(`/api/public/acs?${query(f)}`),
  buscarArs: (f: Record<string, string | number | undefined>) =>
    requisitar<Pagina<ArResumo>>(`/api/public/ars?${query(f)}`),
  detalharAc: (id: string) => requisitar<AcDetalhe>(`/api/public/acs/${encodeURIComponent(id)}`),
  historico: (id: string) => requisitar<Historico[]>(`/api/public/acs/${encodeURIComponent(id)}/historico`),
  mudarStatusAc: (id: string, status: Status, motivo: string) =>
    requisitar<void>(`/api/acs/${encodeURIComponent(id)}/status`, {
      method: 'POST',
      body: JSON.stringify({ status, motivo }),
    }),
  sair: () => requisitar<void>('/api/logout', { method: 'POST' }),
}
