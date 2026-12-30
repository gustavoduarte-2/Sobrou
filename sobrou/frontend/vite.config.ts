import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

export default defineConfig({
  plugins: [react()],
  // no modo de desenvolvimento, /api é repassado para o Java
  server: { proxy: { '/api': 'http://127.0.0.1:8080' } },
  // o build vai para dentro do Java, que serve a tela e a API juntas
  build: { outDir: '../backend/src/main/resources/static', emptyOutDir: true },
})
