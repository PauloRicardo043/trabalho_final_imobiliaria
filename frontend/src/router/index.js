
import { createRouter, createWebHistory } from 'vue-router'

import VitrineView from '../views/VitrineView.vue'
import ImovelDetalheView from '../views/ImovelDetalheView.vue'
import LoginView from '../views/LoginView.vue'
import AdminView from '../views/AdminView.vue'
import ClienteView from '../views/ClienteView.vue'
import CorretorView from '../views/CorretorView.vue'
import CadastrosView from '../views/CadastrosView.vue'

import { obterToken, obterPerfil } from '../services/auth'

const routes = [
  {
    path: '/',
    component: VitrineView
  },
  {
    path: '/imovel/:id',
    component: ImovelDetalheView
  },
  {
    path: '/login',
    component: LoginView
  },
  {
    path: '/admin',
    component: AdminView,
    meta: { perfil: 'ROLE_ADMIN' }
  },
  {
    path: '/cliente',
    component: ClienteView,
    meta: { perfil: 'ROLE_USER' }
  },
  {
    path: '/corretor',
    component: CorretorView,
    meta: { perfil: 'ROLE_CORRETOR' }
  },
  {
    path: '/cadastros',
    component: CadastrosView,
    meta: { perfis: ['ROLE_ADMIN', 'ROLE_CORRETOR'] }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

function rotaDoPerfil(perfil) {
  if (perfil === 'ROLE_ADMIN') return '/admin'
  if (perfil === 'ROLE_USER') return '/cliente'
  if (perfil === 'ROLE_CORRETOR') return '/corretor'

  return '/login'
}

router.beforeEach((to) => {
  const token = obterToken()
  const perfil = obterPerfil()
  const perfisPermitidos = to.meta.perfis ||
    (to.meta.perfil ? [to.meta.perfil] : [])

  // Rota protegida sem autenticação
  if (perfisPermitidos.length && !token) {
    return '/login'
  }

  // Perfil sem permissão para acessar a rota
  if (perfisPermitidos.length && !perfisPermitidos.includes(perfil)) {
    const destino = rotaDoPerfil(perfil)

    if (destino === to.path) {
      return '/login'
    }

    return destino
  }

  // Usuário autenticado não precisa voltar ao login
  if (to.path === '/login' && token) {
    return rotaDoPerfil(perfil)
  }
})

export default router
