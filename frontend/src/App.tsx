import { useEffect, useState } from 'react'
import { Link, Route, Routes } from 'react-router-dom'
import { api, type Usuario } from './api'
import { Busca } from './paginas/Busca'
import { DetalheAc } from './paginas/DetalheAc'

export function App() {
  const [usuario, setUsuario] = useState<Usuario>({ autenticado: false, nome: null, papeis: [] })

  useEffect(() => {
    api.eu().then(setUsuario).catch(() => undefined)
  }, [])

  async function sair() {
    // O logout é POST com CSRF; a API encerra a sessão local e redireciona para o logout do Keycloak.
    await api.sair().catch(() => undefined)
    window.location.assign('/')
  }

  return (
    <>
      <header className="topo">
        <Link to="/" className="marca">
          Consulta AC/AR <span>laboratório</span>
        </Link>
        {usuario.autenticado ? (
          <div className="usuario">
            {usuario.nome} · {usuario.papeis.join(', ') || 'sem papel'}
            <button onClick={sair}>Sair</button>
          </div>
        ) : (
          // Navegação de página inteira: o login OIDC é conduzido pela API (BFF), não pelo JavaScript.
          <a className="botao" href="/oauth2/authorization/keycloak">
            Entrar (equipe ITI)
          </a>
        )}
      </header>
      <main>
        <Routes>
          <Route path="/" element={<Busca />} />
          <Route path="/acs/:id" element={<DetalheAc usuario={usuario} />} />
        </Routes>
      </main>
    </>
  )
}
