
import { fileURLToPath, URL } from 'node:url'

import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import vueDevTools from 'vite-plugin-vue-devtools'

export default defineConfig({
  plugins: [
    vue(),
    vueDevTools(),
  ],

  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url)),
    },
  },

  server: {
    proxy: {
      '/imoveis': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },

      '/bairros': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },

      '/tipos_imoveis': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },

      '/fotos': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },

      '/users': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },

      '/public': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },

      '/ofertas': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },

      '/contratos': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },

      '/favoritos': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
    },
  },
})
