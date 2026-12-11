
<script setup>
import { ref } from 'vue'
import { useRouter, RouterLink } from 'vue-router'
import { cadastrarCliente, realizarLogin } from '../services/api'
import { salvarToken } from '../services/auth'

const router = useRouter()

const email = ref('')
const senha = ref('')
const carregando = ref(false)
const erro = ref('')
const sucesso = ref('')
const modoCadastro = ref(false)
const nome = ref('')
const confirmarSenha = ref('')

function alternarModo() {
  modoCadastro.value = !modoCadastro.value
  erro.value = ''
  sucesso.value = ''
  confirmarSenha.value = ''
}

async function cadastrar() {
  erro.value = ''
  sucesso.value = ''

  const formatoEmail = /^[^\s@]+@[^\s@]+\.[^\s@]+$/

  if (!nome.value.trim() || !email.value.trim() || !senha.value
      || !confirmarSenha.value) {
    erro.value = 'Preencha nome, e-mail e senha.'
    return
  }

  if (!formatoEmail.test(email.value)) {
    erro.value = 'Digite um endereço de e-mail válido.'
    return
  }

  if (senha.value.length < 6) {
    erro.value = 'A senha deve ter pelo menos 6 caracteres.'
    return
  }

  if (senha.value !== confirmarSenha.value) {
    erro.value = 'As senhas não coincidem.'
    return
  }

  carregando.value = true
  try {
    await cadastrarCliente(nome.value.trim(), email.value.trim(), senha.value)
    sucesso.value = 'Cadastro realizado! Faça login para continuar.'
    nome.value = ''
    senha.value = ''
    confirmarSenha.value = ''
    modoCadastro.value = false
  } catch (erroApi) {
    erro.value = erroApi.message || 'Não foi possível realizar o cadastro.'
  } finally {
    carregando.value = false
  }
}

async function entrar() {
  erro.value = ''

  if (!email.value.trim() || !senha.value) {
    erro.value = 'Preencha todos os campos.'
    return
  }

  const formatoEmail = /^[^\s@]+@[^\s@]+\.[^\s@]+$/

  if (!formatoEmail.test(email.value)) {
    erro.value = 'Digite um endereço de e-mail válido.'
    return
  }

  carregando.value = true

  try {
    const resposta = await realizarLogin(email.value, senha.value)

    if (!resposta?.token) {
      erro.value = 'O servidor não retornou um token válido.'
      return
    }

    const destinos = {
      ROLE_ADMIN: '/admin',
      ROLE_USER: '/cliente',
      ROLE_CORRETOR: '/corretor'
    }

    const destino = destinos[resposta.perfil]

    if (!destino) {
      erro.value = 'O servidor retornou um perfil de usuário inválido.'
      return
    }

    // Salva os dados da sessão após validar o perfil.
    salvarToken(resposta.token, resposta.tipo, resposta.perfil)

    // Redireciona para o painel correspondente.
    await router.replace(destino)

  } catch (erroApi) {
    if (erroApi.status === 401) {
      erro.value = 'E-mail ou senha incorretos.'
    } else {
      erro.value = erroApi.message || 'Não foi possível realizar o login.'
    }
  } finally {
    carregando.value = false
  }
}
</script>

<template>
  <main class="pagina-login">
    <form
      class="formulario"
      @submit.prevent="modoCadastro ? cadastrar() : entrar()"
    >
      <h1>{{ modoCadastro ? 'Criar conta' : 'Entrar' }}</h1>

      <p>
        {{
          modoCadastro
            ? 'Cadastre-se como cliente.'
            : 'Acesse sua conta para continuar.'
        }}
      </p>

      <template v-if="modoCadastro">
        <label for="nome">Nome</label>
        <input
          id="nome"
          v-model.trim="nome"
          type="text"
          placeholder="Seu nome completo"
          autocomplete="name"
          required
          maxlength="255"
        />
      </template>

      <label for="email">E-mail</label>
      <input
        id="email"
        v-model.trim="email"
        type="email"
        placeholder="seuemail@email.com"
        autocomplete="username"
        required
      />

      <label for="senha">Senha</label>
      <input
        id="senha"
        v-model="senha"
        type="password"
        placeholder="Digite sua senha"
        autocomplete="current-password"
        required
      />

      <template v-if="modoCadastro">
        <label for="confirmarSenha">Confirmar senha</label>
        <input
          id="confirmarSenha"
          v-model="confirmarSenha"
          type="password"
          placeholder="Digite a senha novamente"
          autocomplete="new-password"
          required
          minlength="6"
        />
      </template>

      <p v-if="erro" class="erro">{{ erro }}</p>
      <p v-if="sucesso" class="sucesso">{{ sucesso }}</p>

      <button type="submit" :disabled="carregando">
        {{
          carregando
            ? (modoCadastro ? 'Cadastrando...' : 'Entrando...')
            : (modoCadastro ? 'Cadastrar' : 'Entrar')
        }}
      </button>

      <button
        type="button"
        class="alternar-modo"
        @click="alternarModo"
        :disabled="carregando"
      >
        {{ modoCadastro ? 'Já tenho conta — Entrar' : 'Criar conta gratuita' }}
      </button>

      <RouterLink to="/">Voltar para a vitrine</RouterLink>
    </form>
  </main>
</template>

<style scoped>
.pagina-login {
  min-height: 80vh;
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 40px 20px;
  background: #f5f7fa;
}

.formulario {
  width: 100%;
  max-width: 440px;
  padding: 38px;
  background: white;
  border: 1px solid #e5e9ee;
  border-radius: 14px;
  box-shadow: 0 6px 24px #173b5e15;
  display: flex;
  flex-direction: column;
  gap: 13px;
}

.formulario h1 {
  color: #173b5e;
  font-size: 30px;
  font-weight: bold;
  text-align: center;
  margin-bottom: 0;
}

.formulario > p {
  color: #687887;
  text-align: center;
  margin-bottom: 15px;
}

.formulario label {
  color: #244b70;
  font-size: 14px;
  font-weight: bold;
  margin-top: 5px;
}

.formulario input {
  width: 100%;
  padding: 14px;
  border: 1px solid #d5dce4;
  border-radius: 7px;
  background: #ffffff;
  color: #333333;
  font-size: 15px;
  transition: border-color 0.2s, box-shadow 0.2s;
}

.formulario input:focus {
  outline: none;
  border-color: #356b9a;
  box-shadow: 0 0 0 3px #356b9a20;
}

.formulario button {
  width: 100%;
  padding: 14px;
  margin-top: 12px;
  background: #173b5e;
  color: white;
  border: none;
  border-radius: 7px;
  font-size: 16px;
  font-weight: bold;
  cursor: pointer;
  transition: background 0.2s;
}

.formulario button:hover {
  background: #285b87;
}

.formulario button:disabled {
  background: #8295a7;
  cursor: not-allowed;
}

.formulario .alternar-modo {
  background: transparent;
  color: #285b87;
  border: 1px solid #b9c7d4;
  margin-top: 0;
}

.formulario .alternar-modo:hover {
  background: #eef4f8;
  color: #173b5e;
}

.sucesso {
  color: #14733a !important;
  background: #edf8f1;
  border: 1px solid #b7dfc4;
  border-radius: 6px;
  padding: 10px;
  font-size: 14px;
  text-align: left !important;
}

.formulario a {
  margin-top: 8px;
  text-align: center;
  color: #285b87;
  font-weight: bold;
  font-size: 14px;
}

.formulario a:hover {
  color: #173b5e;
  text-decoration: underline;
}

.erro {
  color: #b42318 !important;
  background: #fff0ef;
  border: 1px solid #f5c2be;
  border-radius: 6px;
  padding: 10px;
  font-size: 14px;
  text-align: left !important;
}

@media (max-width: 500px) {
  .formulario {
    padding: 25px 20px;
  }

  .formulario h1 {
    font-size: 26px;
  }
}
</style>
