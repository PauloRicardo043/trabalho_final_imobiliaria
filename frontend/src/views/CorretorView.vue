
<script setup>
import { ref, computed, onMounted } from 'vue'
import {
  listarOfertasPendentes,
  listarOfertasAceitas,
  aceitarOferta,
  recusarOferta,
  prepararContrato,
  listarContratosCorretor
} from '../services/api'

const ofertas = ref([])
const ofertasAceitas = ref([])
const contratos = ref([])

const carregando = ref(false)
const processando = ref(null)
const erro = ref('')
const sucesso = ref('')
const secaoAtiva = ref('pendentes')

const ofertaSelecionada = ref(null)

// ===== INDICADORES E GRÁFICOS =====

const contratosAguardando = computed(() =>
  contratos.value.filter(
    c => c.status === 'AGUARDANDO_APROVACAO'
  ).length
)

const contratosAprovados = computed(() =>
  contratos.value.filter(
    c => c.status === 'APROVADO'
  ).length
)

const contratosAssinados = computed(() =>
  contratos.value.filter(
    c => c.status === 'ASSINADO'
  ).length
)

const contratosRejeitados = computed(() =>
  contratos.value.filter(
    c => c.status === 'REJEITADO'
  ).length
)

const dadosOfertas = computed(() => [
  {
    nome: 'Pendentes',
    quantidade: ofertas.value.length,
    cor: '#f59e0b'
  },
  {
    nome: 'Aceitas',
    quantidade: ofertasAceitas.value.length,
    cor: '#16a34a'
  }
])

const dadosContratos = computed(() => [
  {
    nome: 'Aguardando aprovação',
    quantidade: contratosAguardando.value,
    cor: '#f59e0b'
  },
  {
    nome: 'Aprovados',
    quantidade: contratosAprovados.value,
    cor: '#2563eb'
  },
  {
    nome: 'Assinados',
    quantidade: contratosAssinados.value,
    cor: '#16a34a'
  },
  {
    nome: 'Rejeitados',
    quantidade: contratosRejeitados.value,
    cor: '#dc2626'
  }
])

const maiorQuantidadeOfertas = computed(() =>
  Math.max(1, ...dadosOfertas.value.map(d => d.quantidade))
)

const maiorQuantidadeContratos = computed(() =>
  Math.max(1, ...dadosContratos.value.map(d => d.quantidade))
)

const totalContratos = computed(() => contratos.value.length)

const contratosVisiveis = computed(() =>
  secaoAtiva.value === 'assinados'
    ? contratos.value.filter(c => c.status === 'ASSINADO')
    : contratos.value
)

function formatarMoeda(valor) {
  if (valor == null) return 'Não informado'

  return Number(valor).toLocaleString('pt-BR', {
    style: 'currency',
    currency: 'BRL'
  })
}

// ===== CARREGAMENTO =====

async function carregarDados() {
  carregando.value = true
  erro.value = ''

  try {
    const [pendentes, aceitas, listaContratos] =
      await Promise.all([
        listarOfertasPendentes(),
        listarOfertasAceitas(),
        listarContratosCorretor()
      ])

    ofertas.value = pendentes
    ofertasAceitas.value = aceitas
    contratos.value = listaContratos
  } catch (e) {
    erro.value = e.message
  } finally {
    carregando.value = false
  }
}

// ===== OFERTAS =====

async function aceitar(id) {
  if (!confirm('Deseja aceitar esta oferta?')) return

  processando.value = id
  erro.value = ''
  sucesso.value = ''

  try {
    await aceitarOferta(id)
    sucesso.value = 'Oferta aceita com sucesso!'
    await carregarDados()
  } catch (e) {
    erro.value = e.message
  } finally {
    processando.value = null
  }
}

async function recusar(id) {
  if (!confirm('Deseja recusar esta oferta?')) return

  processando.value = id
  erro.value = ''
  sucesso.value = ''

  try {
    await recusarOferta(id)
    sucesso.value = 'Oferta recusada com sucesso!'
    await carregarDados()
  } catch (e) {
    erro.value = e.message
  } finally {
    processando.value = null
  }
}

// ===== CONTRATOS =====

function abrirContrato(oferta) {
  erro.value = ''
  sucesso.value = ''

  ofertaSelecionada.value = oferta
}

function cancelarContrato() {
  ofertaSelecionada.value = null
}

async function salvarContrato() {
  if (!ofertaSelecionada.value) return

  processando.value = 'contrato'
  erro.value = ''
  sucesso.value = ''

  try {
    await prepararContrato(ofertaSelecionada.value.id)

    sucesso.value =
      'Minuta preenchida com os dados do cliente e imóvel e enviada para aprovação!'

    cancelarContrato()
    await carregarDados()
  } catch (e) {
    erro.value = e.message
  } finally {
    processando.value = null
  }
}

function possuiContrato(ofertaId) {
  return contratos.value.some(
    contrato => contrato.ofertaId === ofertaId
  )
}

onMounted(carregarDados)
</script>

<template>
  <main class="painel">
    <h1>Painel do Corretor</h1>
    <p>Gerencie propostas e prepare contratos imobiliários.</p>

    <button
      class="btn-atualizar"
      @click="carregarDados"
      :disabled="carregando"
    >
      {{ carregando ? 'Atualizando...' : 'Atualizar dados' }}
    </button>

    <p v-if="carregando">Carregando informações...</p>
    <p v-if="erro" class="erro">{{ erro }}</p>
    <p v-if="sucesso" class="sucesso">{{ sucesso }}</p>

    <!-- INDICADORES -->
    <div class="indicadores">
      <button
        type="button"
        class="indicador"
        :class="{ ativo: secaoAtiva === 'pendentes' }"
        :aria-pressed="secaoAtiva === 'pendentes'"
        @click="secaoAtiva = 'pendentes'"
      >
        <span>Ofertas pendentes</span>
        <strong>{{ ofertas.length }}</strong>
      </button>

      <button
        type="button"
        class="indicador"
        :class="{ ativo: secaoAtiva === 'aceitas' }"
        :aria-pressed="secaoAtiva === 'aceitas'"
        @click="secaoAtiva = 'aceitas'"
      >
        <span>Ofertas aceitas</span>
        <strong>{{ ofertasAceitas.length }}</strong>
      </button>

      <button
        type="button"
        class="indicador"
        :class="{ ativo: secaoAtiva === 'contratos' }"
        :aria-pressed="secaoAtiva === 'contratos'"
        @click="secaoAtiva = 'contratos'"
      >
        <span>Contratos preparados</span>
        <strong>{{ totalContratos }}</strong>
      </button>

      <button
        type="button"
        class="indicador"
        :class="{ ativo: secaoAtiva === 'assinados' }"
        :aria-pressed="secaoAtiva === 'assinados'"
        @click="secaoAtiva = 'assinados'"
      >
        <span>Contratos assinados</span>
        <strong>{{ contratosAssinados }}</strong>
      </button>
    </div>

    <!-- OPÇÕES FILTRADAS IMEDIATAMENTE ABAIXO DOS CARDS -->
    <section v-if="secaoAtiva === 'pendentes'" class="conteudo-indicador">
      <h2>Ofertas pendentes</h2>

      <p v-if="!carregando && ofertas.length === 0">
        Nenhuma oferta pendente.
      </p>

      <div v-for="oferta in ofertas" :key="oferta.id" class="card">
        <h3>{{ oferta.tituloImovel }}</h3>
        <p><strong>Oferta:</strong> #{{ oferta.id }}</p>
        <p><strong>Cliente:</strong> {{ oferta.nomeCliente }}</p>
        <p><strong>Valor:</strong> {{ formatarMoeda(oferta.valorOferta) }}</p>
        <p><strong>Observação:</strong> {{ oferta.observacao || 'Nenhuma' }}</p>
        <p><strong>Status:</strong> {{ oferta.status }}</p>

        <div class="acoes">
          <button
            @click="aceitar(oferta.id)"
            :disabled="processando !== null"
          >
            Aceitar oferta
          </button>
          <button
            class="btn-recusa"
            @click="recusar(oferta.id)"
            :disabled="processando !== null"
          >
            Recusar oferta
          </button>
        </div>
      </div>
    </section>

    <section v-if="secaoAtiva === 'aceitas'" class="conteudo-indicador">
      <h2>Ofertas aceitas — Preparar contrato</h2>

      <p v-if="!carregando && ofertasAceitas.length === 0">
        Nenhuma oferta aceita.
      </p>

      <div
        v-for="oferta in ofertasAceitas"
        :key="oferta.id"
        class="card"
      >
        <h3>{{ oferta.tituloImovel }}</h3>
        <p><strong>Oferta:</strong> #{{ oferta.id }}</p>
        <p><strong>Cliente:</strong> {{ oferta.nomeCliente }}</p>
        <p><strong>Valor:</strong> {{ formatarMoeda(oferta.valorOferta) }}</p>
        <p><strong>Status:</strong> {{ oferta.status }}</p>

        <p v-if="possuiContrato(oferta.id)" class="sucesso">
          Contrato já preparado para esta oferta.
        </p>
        <button
          v-else
          @click="abrirContrato(oferta)"
          :disabled="processando !== null"
        >
          Preparar contrato
        </button>
      </div>

      <form
        v-if="ofertaSelecionada"
        class="card formulario"
        @submit.prevent="salvarContrato"
      >
        <h3>Preparar contrato — {{ ofertaSelecionada.tituloImovel }}</h3>
        <p><strong>Cliente:</strong> {{ ofertaSelecionada.nomeCliente }}</p>
        <p><strong>Valor negociado:</strong> {{ formatarMoeda(ofertaSelecionada.valorOferta) }}</p>
        <p>O sistema preencherá a minuta padrão com os dados cadastrados.</p>

        <div class="acoes">
          <button type="submit" :disabled="processando !== null">
            {{ processando === 'contrato' ? 'Enviando...' : 'Enviar para aprovação' }}
          </button>
          <button
            type="button"
            class="btn-recusa"
            @click="cancelarContrato"
            :disabled="processando !== null"
          >
            Cancelar
          </button>
        </div>
      </form>
    </section>

    <section
      v-if="secaoAtiva === 'contratos' || secaoAtiva === 'assinados'"
      class="conteudo-indicador"
    >
      <h2>
        {{ secaoAtiva === 'assinados' ? 'Contratos assinados' : 'Meus contratos' }}
      </h2>

      <div class="resumo-financeiro">
        <span>
          {{
            secaoAtiva === 'assinados'
              ? 'Valor total dos contratos assinados'
              : 'Valor total dos contratos preparados'
          }}
        </span>
        <strong>
          {{
            formatarMoeda(
              contratosVisiveis.reduce(
                (total, contrato) => total + Number(contrato.valorOferta || 0),
                0
              )
            )
          }}
        </strong>
      </div>

      <p v-if="!carregando && contratosVisiveis.length === 0">
        {{
          secaoAtiva === 'assinados'
            ? 'Nenhum contrato assinado.'
            : 'Nenhum contrato preparado.'
        }}
      </p>

      <div
        v-for="contrato in contratosVisiveis"
        :key="contrato.id"
        class="card"
      >
        <h3>{{ contrato.tituloImovel }}</h3>
        <p><strong>Contrato:</strong> #{{ contrato.id }}</p>
        <p><strong>Oferta:</strong> #{{ contrato.ofertaId }}</p>
        <p><strong>Cliente:</strong> {{ contrato.nomeCliente }}</p>
        <p><strong>Valor:</strong> {{ formatarMoeda(contrato.valorOferta) }}</p>
        <p><strong>Status:</strong> <span class="status">{{ contrato.status }}</span></p>

        <details>
          <summary>Visualizar contrato</summary>
          <pre>{{ contrato.conteudo }}</pre>
        </details>
      </div>
    </section>

    <!-- GRÁFICOS -->
    <section class="painel-graficos">
      <h2>Gráficos de desempenho</h2>

      <div class="graficos">
        <div class="grafico-card">
          <h3>Ofertas por status</h3>

          <div
            v-for="item in dadosOfertas"
            :key="item.nome"
            class="linha-grafico"
          >
            <div class="linha-titulo">
              <span>{{ item.nome }}</span>
              <strong>{{ item.quantidade }}</strong>
            </div>

            <div class="barra-fundo">
              <div
                class="barra-valor"
                :style="{
                  width: `${item.quantidade / maiorQuantidadeOfertas * 100}%`,
                  backgroundColor: item.cor
                }"
              ></div>
            </div>
          </div>

          <p class="observacao-grafico">
            Ofertas pendentes disponíveis para análise e ofertas
            aceitas por este corretor.
          </p>
        </div>

        <div class="grafico-card">
          <h3>Contratos por status</h3>

          <div
            v-for="item in dadosContratos"
            :key="item.nome"
            class="linha-grafico"
          >
            <div class="linha-titulo">
              <span>{{ item.nome }}</span>
              <strong>{{ item.quantidade }}</strong>
            </div>

            <div class="barra-fundo">
              <div
                class="barra-valor"
                :style="{
                  width: `${item.quantidade / maiorQuantidadeContratos * 100}%`,
                  backgroundColor: item.cor
                }"
              ></div>
            </div>
          </div>

          <p v-if="totalContratos === 0" class="observacao-grafico">
            Nenhum contrato preparado até o momento.
          </p>
        </div>
      </div>
    </section>

    <!-- OFERTAS PENDENTES -->
    <section v-if="false && secaoAtiva === 'pendentes'">
      <h2>Ofertas pendentes</h2>

      <p v-if="!carregando && ofertas.length === 0">
        Nenhuma oferta pendente.
      </p>

      <div
        v-for="oferta in ofertas"
        :key="oferta.id"
        class="card"
      >
        <h3>{{ oferta.tituloImovel }}</h3>

        <p><strong>Oferta:</strong> #{{ oferta.id }}</p>
        <p><strong>Cliente:</strong> {{ oferta.nomeCliente }}</p>
        <p>
          <strong>Valor:</strong>
          {{ formatarMoeda(oferta.valorOferta) }}
        </p>
        <p>
          <strong>Observação:</strong>
          {{ oferta.observacao || 'Nenhuma' }}
        </p>
        <p><strong>Status:</strong> {{ oferta.status }}</p>

        <div class="acoes">
          <button
            @click="aceitar(oferta.id)"
            :disabled="processando !== null"
          >
            Aceitar oferta
          </button>

          <button
            class="btn-recusa"
            @click="recusar(oferta.id)"
            :disabled="processando !== null"
          >
            Recusar oferta
          </button>
        </div>
      </div>
    </section>

    <!-- OFERTAS ACEITAS -->
    <section v-if="false && secaoAtiva === 'aceitas'">
      <h2>Ofertas aceitas — Preparar contrato</h2>

      <p v-if="!carregando && ofertasAceitas.length === 0">
        Nenhuma oferta aceita.
      </p>

      <div
        v-for="oferta in ofertasAceitas"
        :key="oferta.id"
        class="card"
      >
        <h3>{{ oferta.tituloImovel }}</h3>

        <p><strong>Oferta:</strong> #{{ oferta.id }}</p>
        <p><strong>Cliente:</strong> {{ oferta.nomeCliente }}</p>
        <p>
          <strong>Valor:</strong>
          {{ formatarMoeda(oferta.valorOferta) }}
        </p>
        <p><strong>Status:</strong> {{ oferta.status }}</p>

        <p v-if="possuiContrato(oferta.id)" class="sucesso">
          Contrato já preparado para esta oferta.
        </p>

        <button
          v-else
          @click="abrirContrato(oferta)"
          :disabled="processando !== null"
        >
          Preparar contrato
        </button>
      </div>

      <!-- FORMULÁRIO -->
      <form
        v-if="ofertaSelecionada"
        class="card formulario"
        @submit.prevent="salvarContrato"
      >
        <h3>
          Preparar contrato — {{ ofertaSelecionada.tituloImovel }}
        </h3>

        <p>
          <strong>Cliente:</strong>
          {{ ofertaSelecionada.nomeCliente }}
        </p>

        <p>
          <strong>Valor negociado:</strong>
          {{ formatarMoeda(ofertaSelecionada.valorOferta) }}
        </p>

        <p>
          O sistema preencherá a minuta padrão com os dados cadastrados
          do cliente, do imóvel e da oferta aceita.
        </p>

        <div class="acoes">
          <button
            type="submit"
            :disabled="processando !== null"
          >
            {{
              processando === 'contrato'
                ? 'Enviando...'
                : 'Enviar para aprovação'
            }}
          </button>

          <button
            type="button"
            class="btn-recusa"
            @click="cancelarContrato"
            :disabled="processando !== null"
          >
            Cancelar
          </button>
        </div>
      </form>
    </section>

    <!-- CONTRATOS -->
    <section v-if="false && (secaoAtiva === 'contratos' || secaoAtiva === 'assinados')">
      <h2>
        {{ secaoAtiva === 'assinados' ? 'Contratos assinados' : 'Meus contratos' }}
      </h2>

      <div class="resumo-financeiro">
        <span>
          {{
            secaoAtiva === 'assinados'
              ? 'Valor total dos contratos assinados'
              : 'Valor total dos contratos preparados'
          }}
        </span>
        <strong>
          {{
            formatarMoeda(
              contratosVisiveis.reduce(
                (total, contrato) => total + Number(contrato.valorOferta || 0),
                0
              )
            )
          }}
        </strong>
      </div>

      <p v-if="!carregando && contratosVisiveis.length === 0">
        {{
          secaoAtiva === 'assinados'
            ? 'Nenhum contrato assinado.'
            : 'Nenhum contrato preparado.'
        }}
      </p>

      <div
        v-for="contrato in contratosVisiveis"
        :key="contrato.id"
        class="card"
      >
        <h3>{{ contrato.tituloImovel }}</h3>

        <p><strong>Contrato:</strong> #{{ contrato.id }}</p>
        <p><strong>Oferta:</strong> #{{ contrato.ofertaId }}</p>
        <p><strong>Cliente:</strong> {{ contrato.nomeCliente }}</p>
        <p>
          <strong>Valor:</strong>
          {{ formatarMoeda(contrato.valorOferta) }}
        </p>
        <p>
          <strong>Status:</strong>
          <span class="status">{{ contrato.status }}</span>
        </p>

        <details>
          <summary>Visualizar contrato</summary>
          <pre>{{ contrato.conteudo }}</pre>
        </details>
      </div>
    </section>
  </main>
</template>

<style scoped>
.painel {
  max-width: 1100px;
  margin: 30px auto;
  padding: 20px;
}

h1, h2 {
  color: #173b5e;
}

section {
  margin-top: 35px;
}

.conteudo-indicador,
.painel-graficos {
  background: #fff;
  border: 1px solid #dfe6ed;
  border-radius: 12px;
  padding: 22px;
  box-shadow: 0 6px 18px #12334d0a;
  margin-bottom: 24px;
}

.indicadores {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 15px;
  margin-top: 25px;
}

.indicador, .grafico-card, .card, .resumo-financeiro {
  background: white;
  color: #222;
  border: 1px solid #ddd;
  border-radius: 10px;
  padding: 20px;
}

.indicador {
  width: 100%;
  text-align: left;
  cursor: pointer;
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
  color: #536477;
}

.indicador strong {
  display: block;
  font-size: 28px;
  color: #2563eb;
  margin-top: 10px;
}

.graficos {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 20px;
  margin-top: 20px;
}

.grafico-card h3 {
  color: #173b5e;
  margin-bottom: 25px;
}

.linha-grafico {
  margin-bottom: 22px;
}

.linha-titulo {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
}

.barra-fundo {
  height: 20px;
  width: 100%;
  background: #e5e7eb;
  border-radius: 10px;
  overflow: hidden;
}

.barra-valor {
  height: 100%;
  border-radius: 10px;
  transition: width 0.3s ease;
}

.observacao-grafico {
  margin-top: 20px;
  color: #64748b;
  font-size: 13px;
}

.card {
  margin: 15px 0;
}

.card h3 {
  color: #173b5e;
  margin-bottom: 15px;
}

.card p {
  margin: 9px 0;
}

.acoes {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 15px;
}

button {
  background: #2563eb;
  color: white;
  border: none;
  border-radius: 6px;
  padding: 11px 18px;
  cursor: pointer;
}

button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.btn-recusa {
  background: #dc2626;
}

.btn-atualizar {
  margin-top: 15px;
}

.formulario {
  background: #eff6ff;
}

.status {
  font-weight: bold;
  color: #2563eb;
}

.resumo-financeiro {
  margin: 15px 0;
}

.resumo-financeiro span {
  display: block;
  color: #536477;
}

.resumo-financeiro strong {
  display: block;
  font-size: 24px;
  color: #15803d;
  margin-top: 10px;
}

details {
  margin-top: 15px;
}

summary {
  cursor: pointer;
  color: #2563eb;
}

pre {
  background: #f3f4f6;
  padding: 15px;
  border-radius: 7px;
  white-space: pre-wrap;
  overflow-wrap: anywhere;
}

.erro {
  color: #dc2626;
  margin-top: 15px;
}

.sucesso {
  color: #15803d;
  margin-top: 15px;
}

@media (max-width: 600px) {
  .painel {
    width: calc(100% - 24px);
    margin: 18px auto;
    padding: 18px;
  }

  .indicadores {
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 10px;
  }

  .indicador {
    padding: 15px;
  }
}
</style>
