// Teste de carga base da F1 (k6). Mesmo roteiro em todas as fases, para comparar.
// Uso: k6 run --insecure-skip-tls-verify=false carga/busca-publica.js
// (confie na AC de laboratório no sistema, ou rode com SSL_CERT_FILE apontando para infra/pki/saida/ca.crt)
import http from 'k6/http'
import { check } from 'k6'

const BASE = __ENV.BASE_URL || 'https://acar.localhost'
const NOMES = ['exemplo', 'alfa', 'beta', 'digital', 'ar', 'centro']
const UFS = ['SP', 'RJ', 'DF', 'MG', '']

export const options = {
  stages: [
    { duration: '30s', target: 20 },
    { duration: '1m', target: 50 },
    { duration: '30s', target: 0 },
  ],
  thresholds: {
    http_req_failed: ['rate<0.01'],
    http_req_duration: ['p(95)<200', 'p(99)<500'],
  },
}

export default function () {
  const sorteio = Math.random()
  if (sorteio < 0.8) {
    const nome = NOMES[Math.floor(Math.random() * NOMES.length)]
    const uf = UFS[Math.floor(Math.random() * UFS.length)]
    const r = http.get(`${BASE}/api/public/acs?nome=${nome}&uf=${uf}`, { tags: { rota: 'busca' } })
    check(r, { 'busca 200': (x) => x.status === 200 })
  } else if (sorteio < 0.95) {
    const r = http.get(`${BASE}/api/public/acs/00000000-0000-0000-0000-000000000011`, { tags: { rota: 'detalhe' } })
    check(r, { 'detalhe 200': (x) => x.status === 200 })
  } else {
    const r = http.get(`${BASE}/api/public/acs/00000000-0000-0000-0000-000000000011/historico`, { tags: { rota: 'historico' } })
    check(r, { 'historico 200': (x) => x.status === 200 })
  }
}
