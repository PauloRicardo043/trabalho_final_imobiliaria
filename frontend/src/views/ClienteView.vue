
<script setup>
import { ref, computed, onMounted } from 'vue'
import { RouterLink } from 'vue-router'
import {
  listarMinhasOfertas,
  listarMeusContratos,
  assinarContrato,
  baixarContratoPdf,
  listarFavoritos,
  removerFavorito
} from '../services/api'

const ofertas = ref([])
const contratos = ref([])
const favoritos = ref([])

const carregando = ref(false)
const processando = ref(null)
const erro = ref('')
const sucesso = ref('')
const assinaturas = ref({})
const secaoAtiva = ref('favoritos')

const contratosAprovados = computed(() =>
  contratos.value.filter(c => c.status === 'APROVADO')
)

const contratosVisiveis = computed(() =>
  secaoAtiva.value === 'assinaturas'
    ? contratosAprovados.value
    : contratos.value
)

function moeda(valor) {
  if (valor == null) return 'Não informado'
  return Number(valor).toLocaleString('pt-BR', {
    style: 'currency',
    currency: 'BRL'
  })
}

async function carregarDados() {
  carregando.value = true
  erro.value = ''

  try {
    const [listaOfertas, listaContratos, listaFavoritos] =
      await Promise.all([
        listarMinhasOfertas(),
        listarMeusContratos(),
        listarFavoritos()
      ])

    ofertas.value = listaOfertas
    contratos.value = listaContratos
    favoritos.value = listaFavoritos
  } catch (e) {
    erro.value = e.message
  } finally {
    carregando.value = false
  }
}

async function excluirFavorito(imovelId) {
  if (!confirm('Remover este imóvel dos favoritos?')) return

  processando.value = `favorito-${imovelId}`
  erro.value = ''
  sucesso.value = ''

  try {
    await removerFavorito(imovelId)
    favoritos.value = favoritos.value.filter(
      f => f.imovelId !== imovelId
    )
    sucesso.value = 'Favorito removido com sucesso!'
  } catch (e) {
    erro.value = e.message
  } finally {
    processando.value = null
  }
}

async function assinar(contrato) {
  const nome = assinaturas.value[contrato.id]?.trim()

  if (!nome) {
    erro.value = 'Informe seu nome completo.'
    return
  }

  if (!confirm('Confirma a assinatura eletrônica deste contrato?')) {
    return
  }

  processando.value = `contrato-${contrato.id}`
  erro.value = ''
  sucesso.value = ''

  try {
    await assinarContrato(contrato.id, nome)
    sucesso.value = 'Contrato assinado com sucesso!'
    await carregarDados()
  } catch (e) {
    erro.value = e.message
  } finally {
    processando.value = null
  }
}

async function baixarPdf(contratoId) {
  processando.value = `pdf-${contratoId}`
  erro.value = ''

  try {
    const arquivo = await baixarContratoPdf(contratoId)
    const url = URL.createObjectURL(arquivo)
    const link = document.createElement('a')
    link.href = url
    link.download = `contrato-${contratoId}-assinado.pdf`
    link.click()
    window.setTimeout(() => URL.revokeObjectURL(url), 1000)
  } catch (e) {
    erro.value = e.message
  } finally {
    processando.value = null
  }
}

onMounted(carregarDados)
</script>

<template>
  <main class="cliente">
    <h1>Área do Cliente</h1>
    <p>Acompanhe seus imóveis favoritos, ofertas e contratos.</p>

    <div class="acoes">
      <RouterLink to="/" class="botao">
        Buscar imóveis
      </RouterLink>
      <button @click="carregarDados" :disabled="carregando">
        Atualizar dados
      </button>
    </div>

    <p v-if="carregando">Carregando informações...</p>
    <p v-if="erro" class="erro">{{ erro }}</p>
    <p v-if="sucesso" class="sucesso">{{ sucesso }}</p>

    <div class="indicadores">
      <button
        type="button"
        class="indicador"
        :class="{ ativo: secaoAtiva === 'favoritos' }"
        :aria-pressed="secaoAtiva === 'favoritos'"
        @click="secaoAtiva = 'favoritos'"
      >
        <span>Favoritos</span>
        <strong>{{ favoritos.length }}</strong>
      </button>
      <button
        type="button"
        class="indicador"
        :class="{ ativo: secaoAtiva === 'ofertas' }"
        :aria-pressed="secaoAtiva === 'ofertas'"
        @click="secaoAtiva = 'ofertas'"
      >
        <span>Minhas ofertas</span>
        <strong>{{ ofertas.length }}</strong>
      </button>
      <button
        type="button"
        class="indicador"
        :class="{ ativo: secaoAtiva === 'contratos' }"
        :aria-pressed="secaoAtiva === 'contratos'"
        @click="secaoAtiva = 'contratos'"
      >
        <span>Contratos</span>
        <strong>{{ contratos.length }}</strong>
      </button>
      <button
        type="button"
        class="indicador"
        :class="{ ativo: secaoAtiva === 'assinaturas' }"
        :aria-pressed="secaoAtiva === 'assinaturas'"
        @click="secaoAtiva = 'assinaturas'"
      >
        <span>Aguardando assinatura</span>
        <strong>{{ contratosAprovados.length }}</strong>
      </button>
    </div>

    <section v-if="secaoAtiva === 'favoritos'">
      <h2>Meus imóveis favoritos</h2>

      <p v-if="!carregando && favoritos.length === 0">
        Você ainda não possui imóveis favoritos.
      </p>

      <div
        v-for="favorito in favoritos"
        :key="favorito.id"
        class="card"
      >
        <h3>{{ favorito.titulo }}</h3>
        <p><strong>Status:</strong> {{ favorito.status }}</p>

        <div class="acoes">
          <RouterLink
            :to="`/imovel/${favorito.imovelId}`"
            class="botao"
          >
            Ver imóvel
          </RouterLink>

          <button
            class="btn-remover"
            @click="excluirFavorito(favorito.imovelId)"
            :disabled="processando !== null"
          >
            Remover favorito
          </button>
        </div>
      </div>
    </section>

    <section v-if="secaoAtiva === 'ofertas'">
      <h2>Minhas ofertas</h2>

      <p v-if="!carregando && ofertas.length === 0">
        Você ainda não enviou ofertas.
      </p>

      <div
        v-for="oferta in ofertas"
        :key="oferta.id"
        class="card"
      >
        <h3>{{ oferta.tituloImovel }}</h3>
        <p><strong>Oferta:</strong> #{{ oferta.id }}</p>
        <p><strong>Valor:</strong> {{ moeda(oferta.valorOferta) }}</p>
        <p><strong>Status:</strong> {{ oferta.status }}</p>
        <p v-if="oferta.observacao">
          <strong>Observação:</strong> {{ oferta.observacao }}
        </p>

        <RouterLink :to="`/imovel/${oferta.imovelId}`">
          Ver imóvel
        </RouterLink>
      </div>
    </section>

    <section v-if="secaoAtiva === 'contratos' || secaoAtiva === 'assinaturas'">
      <h2>
        {{ secaoAtiva === 'assinaturas' ? 'Contratos aguardando assinatura' : 'Meus contratos' }}
      </h2>

      <p v-if="!carregando && contratosVisiveis.length === 0">
        {{
          secaoAtiva === 'assinaturas'
            ? 'Você não possui contratos aguardando assinatura.'
            : 'Você ainda não possui contratos.'
        }}
      </p>

      <div
        v-for="contrato in contratosVisiveis"
        :key="contrato.id"
        class="card"
      >
        <h3>{{ contrato.tituloImovel }}</h3>
        <p><strong>Contrato:</strong> #{{ contrato.id }}</p>
        <p><strong>Valor:</strong> {{ moeda(contrato.valorOferta) }}</p>
        <p><strong>Corretor:</strong> {{ contrato.nomeCorretor }}</p>
        <p><strong>Status:</strong> {{ contrato.status }}</p>

        <details>
          <summary>Visualizar contrato completo</summary>
          <pre>{{ contrato.conteudo }}</pre>
        </details>

        <div
          v-if="contrato.status === 'APROVADO'"
          class="assinatura"
        >
          <h4>Assinatura eletrônica</h4>
          <p>Leia o contrato antes de confirmar sua assinatura.</p>

          <input
            v-model="assinaturas[contrato.id]"
            type="text"
            maxlength="255"
            placeholder="Digite seu nome completo"
          />

          <button
            @click="assinar(contrato)"
            :disabled="processando !== null"
          >
            {{
              processando === `contrato-${contrato.id}`
                ? 'Assinando...'
                : 'Assinar contrato'
            }}
          </button>
        </div>

        <div
          v-if="contrato.status === 'ASSINADO'"
          class="assinado"
        >
          <strong>Contrato assinado!</strong>
          <p>Assinatura: {{ contrato.assinaturaCliente }}</p>
          <p v-if="contrato.dataAssinatura">
            Data:
            {{ new Date(contrato.dataAssinatura).toLocaleString('pt-BR') }}
          </p>
          <button
            type="button"
            @click="baixarPdf(contrato.id)"
            :disabled="processando !== null"
          >
            {{
              processando === `pdf-${contrato.id}`
                ? 'Gerando PDF...'
                : 'Baixar PDF para impressão'
            }}
          </button>
        </div>
      </div>
    </section>
  </main>
</template>

<style scoped>
.cliente {
  width: min(1100px, 100%);
  margin: 36px auto;
  padding: 32px;
  background: #ffffff;
  border: 1px solid #e8edf1;
  border-radius: 18px;
  box-shadow: 0 12px 36px #12334d0d;
}

h1, h2 {
  color: #12334d;
}

h1 {
  font-size: clamp(1.8rem, 3vw, 2.3rem);
  letter-spacing: -0.035em;
}

.cliente > p:first-of-type {
  margin-top: 5px;
  color: #657587;
}

section {
  margin-top: 30px;
  padding-top: 26px;
  border-top: 1px solid #e8edf1;
}

section h2 {
  margin-bottom: 20px;
  font-size: 1.4rem;
}

.acoes {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin: 20px 0;
}

.botao, button {
  display: inline-block;
  background: #12334d;
  color: white;
  padding: 11px 18px;
  border: none;
  border-radius: 8px;
  text-decoration: none;
  cursor: pointer;
  font-weight: 650;
}

button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.btn-remover {
  background: #b83b35;
}

.indicadores {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(190px, 1fr));
  gap: 14px;
  margin-top: 28px;
}

.indicador, .card {
  background: white;
  border: 1px solid #e2e8ee;
  border-radius: 13px;
  padding: 21px;
}

.indicador {
  min-height: 116px;
  text-align: left;
  cursor: pointer;
  color: inherit;
  transition: border-color 0.18s ease, box-shadow 0.18s ease, transform 0.18s ease;
}

.indicador:hover,
.indicador.ativo {
  border-color: #c58b1b;
  box-shadow: 0 8px 22px #12334d12;
  transform: translateY(-2px);
}

.indicador span {
  display: block;
  color: #657587;
  font-size: 0.92rem;
}

.indicador strong {
  display: block;
  font-size: 30px;
  color: #12334d;
  margin-top: 7px;
}

.card {
  margin: 15px 0;
  box-shadow: 0 5px 18px #12334d08;
}

.card h3 {
  margin-bottom: 15px;
  color: #12334d;
}

.card p {
  margin: 9px 0;
  color: #536477;
}

details {
  margin: 15px 0;
}

summary {
  cursor: pointer;
  color: #234f70;
}

pre {
  white-space: pre-wrap;
  overflow-wrap: anywhere;
  padding: 15px;
  background: #f3f6f8;
  border-radius: 7px;
}

.assinatura {
  margin-top: 20px;
  padding: 20px;
  background: #f5f8fa;
  border: 1px solid #e2e8ee;
  border-radius: 10px;
}

.assinatura input {
  display: block;
  width: 100%;
  max-width: 450px;
  padding: 12px;
  margin: 15px 0;
  border: 1px solid #ccc;
  border-radius: 6px;
}

.assinado {
  margin-top: 20px;
  padding: 15px;
  background: #dcfce7;
  border-radius: 8px;
  color: #166534;
}

.erro {
  color: #dc2626;
}

.sucesso {
  color: #15803d;
}

@media (max-width: 600px) {
.cliente {
  width: calc(100% - 24px);
  margin: 18px auto;
  padding: 22px 16px;
  border-radius: 13px;
}

.indicadores {
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;
}

.indicador {
  min-height: 100px;
  padding: 15px;
}
}
</style>
