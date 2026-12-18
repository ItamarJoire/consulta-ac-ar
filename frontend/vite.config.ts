import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// Em desenvolvimento, o Vite repassa para a API local as rotas que o Nginx repassa em produção.
const api = { target: 'http://localhost:8080', changeOrigin: false }

export default defineConfig({
  plugins: [react()],
  server: {
    proxy: { '/api': api, '/oauth2': api, '/login/oauth2': api },
  },
})
