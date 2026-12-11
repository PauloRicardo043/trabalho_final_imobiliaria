
<script setup>
import { ref, computed, onBeforeUnmount, onMounted } from 'vue'
import { useRoute, RouterLink } from 'vue-router'
import {
  buscarImovel,
  enviarOferta,
  enviarContatoImovel,
  listarFavoritos,
  listarFotosImovel,
  adicionarFavorito,
  removerFavorito,
  urlArquivoFoto
} from '../services/api'
import { obterPerfil, estaLogado } from '../services/auth'

const route = useRoute()

const imovel = ref(null)
const fotos = ref([])
const erroFotos = ref('')
const fotoAmpliada = ref(null)
const carregando = ref(true)
const erro = ref('')

const valorOferta = ref('')
const observacao = ref('')
const tipoOferta = ref('')
const nomeContato = ref('')
const telefoneContato = ref('')
const emailContato = ref('')
const mensagemContato = ref('')
const enviandoContato = ref(false)
const erroContato = ref('')
const sucessoContato = ref('')
const enviando = ref(false)
const erroOferta = ref('')
const sucessoOferta = ref('')

const favorito = ref(false)
const carregandoFavorito = ref(false)
const processandoFavorito = ref(false)
const erroFavorito = ref('')
const sucessoFavorito = ref('')

const clienteLogado = computed(() => {
  const perfil = obterPerfil()
  return estaLogado() &&
    (perfil === 'USER' || perfil === 'ROLE_USER')
})

function moeda(valor) {
  if (valor == null) return 'Não informado'

  return Number(valor).toLocaleString('pt-BR', {
    style: 'currency',
    currency: 'BRL'
  })
}

async function carregarFotos(imovelId) {
  try {
    const lista = await listarFotosImovel(imovelId)
    fotos.value = [...lista].sort((a, b) =>
      Number(Boolean(b.capa)) - Number(Boolean(a.capa)) ||
      (a.ordem ?? Number.MAX_SAFE_INTEGER) -
        (b.ordem ?? Number.MAX_SAFE_INTEGER) ||
      a.id - b.id
    )
  } catch (e) {
    erroFotos.value = e.message
  }
}

async function carregarDetalhes() {
  carregando.value = true
  erro.value = ''

  try {
    imovel.value = await buscarImovel(route.params.id)
    await carregarFotos(imovel.value.id)

    const preco = imovel.value.precoVenda ??
      imovel.value.precoAluguel

    if (preco != null) {
      valorOferta.value = String(preco)
    }

    tipoOferta.value =
      imovel.value.finalidade === 'ALUGUEL'
        ? 'ALUGUEL'
        : 'VENDA'

    if (clienteLogado.value) {
      await carregarFavorito()
    }
  } catch (e) {
    erro.value = e.status === 401
      ? 'É necessário estar autenticado para consultar este imóvel.'
      : 'Não foi possível carregar os detalhes do imóvel.'
  } finally {
    carregando.value = false
  }
}

function fecharFotoAmpliada() {
  fotoAmpliada.value = null
}

function fecharFotoComEscape(evento) {
  if (evento.key === 'Escape') {
    fecharFotoAmpliada()
  }
}

async function carregarFavorito() {
  carregandoFavorito.value = true
  erroFavorito.value = ''

  try {
    const favoritos = await listarFavoritos()

    favorito.value = favoritos.some(
      item => Number(item.imovelId) === Number(imovel.value.id)
    )
  } catch (e) {
    erroFavorito.value = e.message
  } finally {
    carregandoFavorito.value = false
  }
}

async function alternarFavorito() {
  if (!clienteLogado.value || !imovel.value) return

  processandoFavorito.value = true
  erroFavorito.value = ''
  sucessoFavorito.value = ''

  try {
    if (favorito.value) {
      await removerFavorito(imovel.value.id)
      favorito.value = false
      sucessoFavorito.value = 'Imóvel removido dos favoritos.'
    } else {
      await adicionarFavorito(imovel.value.id)
      favorito.value = true
      sucessoFavorito.value = 'Imóvel adicionado aos favoritos!'
    }
  } catch (e) {
    erroFavorito.value = e.message
    await carregarFavorito()
  } finally {
    processandoFavorito.value = false
  }
}

async function fazerOferta() {
  erroOferta.value = ''
  sucessoOferta.value = ''

  if (!clienteLogado.value) {
    erroOferta.value = 'Somente clientes podem enviar ofertas.'
    return
  }

  const valor = Number(valorOferta.value)

  if (!Number.isFinite(valor) || valor <= 0) {
    erroOferta.value = 'Informe um valor válido.'
    return
  }

  if (!confirm(`Confirma a oferta de ${moeda(valor)}?`)) {
    return
  }

  enviando.value = true

  try {
    await enviarOferta(
      imovel.value.id,
      valor,
      observacao.value,
      tipoOferta.value
    )

    sucessoOferta.value = 'Oferta enviada com sucesso!'
    observacao.value = ''
  } catch (e) {
    erroOferta.value = e.message
  } finally {
    enviando.value = false
  }
}

async function enviarContato() {
  erroContato.value = ''
  sucessoContato.value = ''

  const emailValido = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
  if (!nomeContato.value.trim()
      || !telefoneContato.value.trim()
      || !emailValido.test(emailContato.value)
      || !mensagemContato.value.trim()) {
    erroContato.value =
      'Preencha nome, telefone, e-mail válido e mensagem.'
    return
  }

  enviandoContato.value = true
  try {
    await enviarContatoImovel(imovel.value.id, {
      nome: nomeContato.value.trim(),
      telefone: telefoneContato.value.trim(),
      email: emailContato.value.trim(),
      mensagem: mensagemContato.value.trim()
    })
    sucessoContato.value = 'Contato enviado à imobiliária com sucesso!'
    nomeContato.value = ''
    telefoneContato.value = ''
    emailContato.value = ''
    mensagemContato.value = ''
  } catch (e) {
    erroContato.value = e.message
  } finally {
    enviandoContato.value = false
  }
}

onMounted(() => {
  window.addEventListener('keydown', fecharFotoComEscape)
  carregarDetalhes()
})

onBeforeUnmount(() => {
  window.removeEventListener('keydown', fecharFotoComEscape)
})
</script>

<template>
  <main class="detalhes">
    <RouterLink to="/" class="voltar">
      ← Voltar à vitrine
    </RouterLink>

    <p v-if="carregando">Carregando detalhes...</p>
    <p v-else-if="erro" class="erro">{{ erro }}</p>

    <article v-else-if="imovel">
      <p v-if="erroFotos" class="erro-fotos">
        Não foi possível carregar as fotos: {{ erroFotos }}
      </p>
      <div v-if="fotos.length === 0" class="imagem">
        {{ imovel.tipoImovel?.nome || 'Imóvel' }}
      </div>

      <section v-else class="galeria">
        <h2>Fotos do imóvel</h2>
        <div class="grade-fotos">
          <button
            v-for="(foto, indice) in fotos"
            :key="foto.id"
            type="button"
            class="foto-galeria"
            :class="{
              'foto-principal': indice === 0,
              'galeria-unica': fotos.length === 1
            }"
            :aria-label="`Ampliar foto ${indice + 1} de ${fotos.length}`"
            @click="fotoAmpliada = foto"
          >
            <img
              :src="urlArquivoFoto(foto.id)"
              :alt="`${imovel.titulo} — foto ${indice + 1}`"
            />
            <span v-if="foto.capa" class="etiqueta-capa">Capa</span>
          </button>
        </div>
      </section>

      <h1>{{ imovel.titulo || 'Imóvel sem título' }}</h1>
      <p>{{ imovel.descricao }}</p>

      <div v-if="clienteLogado" class="favoritos">
        <button
          class="btn-favorito"
          @click="alternarFavorito"
          :disabled="processandoFavorito || carregandoFavorito"
        >
          {{
            processandoFavorito || carregandoFavorito
              ? 'Aguarde...'
              : favorito
                ? '♥ Remover dos favoritos'
                : '♡ Adicionar aos favoritos'
          }}
        </button>

        <p v-if="erroFavorito" class="erro">
          {{ erroFavorito }}
        </p>
        <p v-if="sucessoFavorito" class="sucesso">
          {{ sucessoFavorito }}
        </p>
      </div>

      <h2>Informações do imóvel</h2>

      <p><strong>Venda:</strong> {{ moeda(imovel.precoVenda) }}</p>
      <p><strong>Aluguel:</strong> {{ moeda(imovel.precoAluguel) }}</p>
      <p><strong>Finalidade:</strong> {{ imovel.finalidade || 'Não informada' }}</p>
      <p><strong>Status:</strong> {{ imovel.status || 'Não informado' }}</p>
      <p><strong>Endereço:</strong> {{ imovel.endereco || 'Não informado' }}</p>
      <p><strong>Número:</strong> {{ imovel.numero || 'Não informado' }}</p>
      <p><strong>Bairro:</strong> {{ imovel.bairro?.nome || 'Não informado' }}</p>
      <p><strong>Cidade:</strong> {{ imovel.bairro?.cidade || 'Não informada' }}</p>
      <p><strong>Tipo:</strong> {{ imovel.tipoImovel?.nome || 'Não informado' }}</p>
      <p><strong>Dormitórios:</strong> {{ imovel.dormitorios ?? 'Não informado' }}</p>
      <p><strong>Banheiros:</strong> {{ imovel.banheiros ?? 'Não informado' }}</p>
      <p><strong>Garagem:</strong> {{ imovel.garagem ?? 'Não informado' }}</p>
      <p><strong>Área total:</strong> {{ imovel.areaTotal ?? 'Não informada' }} m²</p>
      <p><strong>Características:</strong> {{ imovel.caracteristicas || 'Não informadas' }}</p>

      <div class="oferta">
        <h2>Faça sua oferta</h2>

        <template v-if="clienteLogado">
          <form @submit.prevent="fazerOferta">
            <label for="tipoOferta">Tipo da oferta</label>
            <select
              v-if="imovel.finalidade === 'VENDA_ALUGUEL'"
              id="tipoOferta"
              v-model="tipoOferta"
              required
            >
              <option value="VENDA">Compra</option>
              <option value="ALUGUEL">Aluguel</option>
            </select>
            <input
              v-else
              :value="tipoOferta"
              type="text"
              readonly
            />

            <label for="valorOferta">Valor da oferta (R$)</label>
            <input
              id="valorOferta"
              v-model="valorOferta"
              type="number"
              min="0.01"
              step="0.01"
              required
            />

            <label for="observacao">Observação (opcional)</label>
            <textarea
              id="observacao"
              v-model="observacao"
              rows="4"
              placeholder="Descreva sua proposta..."
            ></textarea>

            <button
              type="submit"
              :disabled="enviando || imovel.status !== 'DISPONIVEL'"
            >
              {{ enviando ? 'Enviando...' : 'Enviar oferta' }}
            </button>
          </form>

          <p v-if="imovel.status !== 'DISPONIVEL'">
            Este imóvel não está disponível para novas ofertas.
          </p>

          <p v-if="erroOferta" class="erro">{{ erroOferta }}</p>
          <p v-if="sucessoOferta" class="sucesso">
            {{ sucessoOferta }}
            <RouterLink to="/cliente">
              Acompanhar oferta
            </RouterLink>
          </p>
        </template>

        <template v-else-if="!estaLogado()">
          <p>Entre na sua conta para enviar uma oferta.</p>
          <RouterLink to="/login">Fazer login</RouterLink>
        </template>

        <p v-else>Somente clientes podem enviar ofertas.</p>
      </div>

      <div class="contato">
        <h2>Interessou-se por este imóvel?</h2>
        <p>Entre em contato para obter mais informações.</p>
        <form @submit.prevent="enviarContato">
          <label for="nomeContato">Nome</label>
          <input id="nomeContato" v-model.trim="nomeContato" required />

          <label for="telefoneContato">Telefone</label>
          <input id="telefoneContato" v-model.trim="telefoneContato" required />

          <label for="emailContato">E-mail</label>
          <input id="emailContato" v-model.trim="emailContato" type="email" required />

          <label for="mensagemContato">Mensagem</label>
          <textarea
            id="mensagemContato"
            v-model.trim="mensagemContato"
            rows="4"
            required
          ></textarea>

          <button type="submit" :disabled="enviandoContato">
            {{ enviandoContato ? 'Enviando...' : 'Enviar e-mail à imobiliária' }}
          </button>
        </form>
        <p v-if="erroContato" class="erro">{{ erroContato }}</p>
        <p v-if="sucessoContato" class="sucesso">{{ sucessoContato }}</p>
      </div>
    </article>

    <div
      v-if="fotoAmpliada"
      class="visualizador-foto"
      role="dialog"
      aria-modal="true"
      aria-label="Foto ampliada do imóvel"
      @click.self="fecharFotoAmpliada"
    >
      <button
        type="button"
        class="fechar-visualizador"
        aria-label="Fechar foto ampliada"
        @click="fecharFotoAmpliada"
      >
        ×
      </button>
      <img
        :src="urlArquivoFoto(fotoAmpliada.id)"
        :alt="`${imovel?.titulo || 'Imóvel'} — foto ampliada`"
      />
      <p>{{ fotoAmpliada.nomeArquivo }}</p>
    </div>
  </main>
</template>

<style scoped>
.detalhes {
  width: 100%;
  max-width: 1000px;
  margin: 35px auto;
  padding: 25px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 18px #173b5e12;
}

.voltar {
  display: inline-block;
  margin-bottom: 25px;
  color: #285b87;
  font-weight: bold;
}

.imagem {
  height: 280px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #dce7f0, #c7d7e5);
  color: #244b70;
  font-size: 28px;
  font-weight: bold;
  border-radius: 10px;
  margin-bottom: 25px;
}

.galeria {
  margin-bottom: 25px;
}

.galeria h2 {
  margin-top: 0;
}

.grade-fotos {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  grid-auto-rows: 150px;
  gap: 10px;
}

.foto-galeria {
  position: relative;
  width: 100%;
  height: 100%;
  padding: 0;
  overflow: hidden;
  border: 0;
  border-radius: 9px;
  background: #e6edf2;
  cursor: zoom-in;
}

.foto-galeria img {
  display: block;
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.2s ease;
}

.foto-galeria:hover img {
  transform: scale(1.04);
}

.foto-principal {
  grid-column: span 2;
  grid-row: span 2;
}

.galeria-unica {
  grid-column: 1 / -1;
  grid-row: auto;
  height: 380px;
}

.etiqueta-capa {
  position: absolute;
  left: 10px;
  bottom: 10px;
  padding: 5px 9px;
  color: #fff;
  background: #102a3dcc;
  border-radius: 14px;
  font-size: 12px;
}

.erro-fotos {
  margin: 0 0 12px;
  color: #8a4b08;
}

.visualizador-foto {
  position: fixed;
  inset: 0;
  z-index: 1000;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 55px 24px 24px;
  background: #081522ed;
}

.visualizador-foto > img {
  max-width: min(1100px, 100%);
  max-height: calc(100vh - 115px);
  object-fit: contain;
  border-radius: 8px;
}

.visualizador-foto > p {
  margin-top: 10px;
  color: #fff;
}

.fechar-visualizador {
  position: absolute;
  top: 14px;
  right: 20px;
  padding: 4px 12px;
  background: transparent;
  font-size: 38px;
  line-height: 1;
}

h1, h2 {
  color: #173b5e;
}

h2 {
  margin: 25px 0 15px;
}

article > p {
  padding: 9px 0;
  border-bottom: 1px solid #edf0f3;
  color: #536477;
}

.favoritos {
  margin: 20px 0;
}

.btn-favorito {
  background: #be123c;
}

.oferta, .contato {
  margin-top: 35px;
  padding: 28px;
  border: 1px solid #e0e8ef;
  border-radius: 10px;
}

.oferta {
  background: #eff6ff;
}

.contato {
  background: #f1f6f9;
}

label {
  display: block;
  margin: 15px 0 8px;
  font-weight: bold;
}

input, textarea {
  display: block;
  width: 100%;
  max-width: 600px;
  padding: 12px;
  border: 1px solid #ccc;
  border-radius: 7px;
}

button {
  padding: 13px 23px;
  background: #2563eb;
  color: white;
  border: none;
  border-radius: 7px;
  font-weight: bold;
  cursor: pointer;
}

button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.btn-favorito {
  background: #be123c;
}

.contato button {
  background: #25d366;
}

.erro {
  color: #b42318;
  margin-top: 12px;
}

.sucesso {
  color: #15803d;
  margin-top: 12px;
}

@media (max-width: 600px) {
  .detalhes {
    margin: 15px auto;
    padding: 18px;
  }

  .imagem {
    height: 190px;
  }

  .grade-fotos {
    grid-template-columns: repeat(2, minmax(0, 1fr));
    grid-auto-rows: 115px;
  }

  .galeria-unica {
    grid-column: 1 / -1;
    height: 230px;
  }

  .oferta, .contato {
    padding: 20px;
  }
}
</style>
