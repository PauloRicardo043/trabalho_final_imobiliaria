
<template>
  <header class="cabecalho">
    <div class="container menu">
      <RouterLink to="/" class="logo">
        <img src="./assets/logo-next-house.png" alt="NextHouse Imobiliária — início" />
      </RouterLink>

      <nav>
        <RouterLink to="/">Vitrine</RouterLink>

        <!-- Visitante -->
        <RouterLink v-if="!logado" to="/login">
          Entrar
        </RouterLink>

        <!-- Usuário autenticado -->
        <template v-else>
          <!-- Administrador -->
          <RouterLink
            v-if="perfil === 'ROLE_ADMIN'"
            to="/admin"
          >
            Painel Administrativo
          </RouterLink>

          <!-- Corretor -->
          <RouterLink
            v-else-if="perfil === 'ROLE_CORRETOR'"
            to="/corretor"
          >
            Painel do Corretor
          </RouterLink>

          <!-- Cliente -->
          <RouterLink
            v-else-if="perfil === 'ROLE_USER'"
            to="/cliente"
          >
            Minha Área
          </RouterLink>

          <RouterLink
            v-if="perfil === 'ROLE_ADMIN' || perfil === 'ROLE_CORRETOR'"
            to="/cadastros"
          >
            Cadastros
          </RouterLink>

          <button type="button" @click="sair">
            Sair
          </button>
        </template>
      </nav>
    </div>
  </header>

  <main>
    <RouterView />
  </main>
</template>

<script setup>
import { ref, watch } from 'vue'
import {
  useRoute,
  useRouter,
  RouterLink,
  RouterView
} from 'vue-router'

import {
  estaLogado,
  obterPerfil,
  realizarLogout
} from './services/auth'

const router = useRouter()
const route = useRoute()

const logado = ref(estaLogado())
const perfil = ref(obterPerfil())

function atualizarMenu() {
  logado.value = estaLogado()
  perfil.value = obterPerfil()
}

function sair() {
  realizarLogout()
  atualizarMenu()
  router.push('/')
}

// Atualiza o menu quando a rota muda.
watch(() => route.path, atualizarMenu)
</script>
