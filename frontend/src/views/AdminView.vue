
<script setup>
import { ref, computed, onMounted } from 'vue'
import { RouterLink } from 'vue-router'
import {
  listarContratosAdmin,
  aprovarContrato,
  rejeitarContrato,
  listarImoveis,
  listarOfertasAdmin,
  baixarContratoPdf,
  cancelarContrato
} from '../services/api'

const contratos = ref([])
const imoveis = ref([])
const ofertas = ref([])
const carregando = ref(false)
const processando = ref(null)
const erro = ref('')
const sucesso = ref('')
const secaoAtiva = ref('todos')

const aguardando = computed(() =>
  contratos.value.filter(
    c => c.status === 'AGUARDANDO_APROVACAO'
  )
)

const aprovados = computed(() =>
  contratos.value.filter(c => c.status === 'APROVADO')
)

const assinados = computed(() =>
  contratos.value.filter(c => c.status === 'ASSINADO')
)

const rejeitados = computed(() =>
  contratos.value.filter(c => c.status === 'REJEITADO')
)

const contratosVisiveis = computed(() => {
  const statusPorSecao = {
    aguardando: 'AGUARDANDO_APROVACAO',
    aprovados: 'APROVADO',
    assinados: 'ASSINADO',
    rejeitados: 'REJEITADO'
  }
  const status = statusPorSecao[secaoAtiva.value]

  return status
    ? contratos.value.filter(contrato => contrato.status === status)
    : contratos.value
})

const imoveisDisponiveis = computed(() =>
  imoveis.value.filter(
    imovel => imovel.status?.toUpperCase() === 'DISPONIVEL'
  ).length
)

const ofertasPendentes = computed(() =>
  ofertas.value.filter(oferta => oferta.status === 'PENDENTE').length
)

const contratosAguardandoAssinatura = computed(() =>
  aprovados.value.length
)

function agrupar(registros, obterRotulo) {
  const quantidades = new Map()

  registros.forEach(registro => {
    const rotulo = obterRotulo(registro)
    quantidades.set(rotulo, (quantidades.get(rotulo) || 0) + 1)
  })

  return [...quantidades.entries()]
    .map(([nome, quantidade]) => ({ nome, quantidade }))
    .sort((a, b) => b.quantidade - a.quantidade)
}

const imoveisPorBairro = computed(() =>
  agrupar(imoveis.value, imovel => imovel.bairro?.nome || 'Sem bairro')
)

const ofertasPorSituacao = computed(() =>
  agrupar(ofertas.value, oferta => oferta.status || 'Sem situação')
)

const imoveisPorFinalidade = computed(() =>
  agrupar(imoveis.value, imovel => imovel.finalidade || 'Não informada')
)

const maiorQuantidadeBairro = computed(() =>
  Math.max(1, ...imoveisPorBairro.value.map(item => item.quantidade))
)

const maiorQuantidadeSituacao = computed(() =>
  Math.max(1, ...ofertasPorSituacao.value.map(item => item.quantidade))
)

const maiorQuantidadeFinalidade = computed(() =>
  Math.max(1, ...imoveisPorFinalidade.value.map(item => item.quantidade))
)

const dadosGrafico = computed(() => [
  {
    nome: 'Aguardando',
    quantidade: aguardando.value.length,
    cor: '#f59e0b'
  },
  {
    nome: 'Aprovados',
    quantidade: aprovados.value.length,
    cor: '#2563eb'
  },
  {
    nome: 'Assinados',
    quantidade: assinados.value.length,
    cor: '#16a34a'
  },
  {
    nome: 'Rejeitados',
    quantidade: rejeitados.value.length,
    cor: '#dc2626'
  }
])

const maiorQuantidade = computed(() =>
  Math.max(1, ...dadosGrafico.value.map(d => d.quantidade))
)

const totalContratos = computed(() => contratos.value.length)

function percentual(quantidade) {
  if (!totalContratos.value) return 0
  return (quantidade / totalContratos.value) * 100
}

const graficoCircular = computed(() => {
  if (!totalContratos.value) {
    return 'conic-gradient(#e5e7eb 0% 100%)'
  }

  let inicio = 0

  const partes = dadosGrafico.value
    .filter(item => item.quantidade > 0)
    .map(item => {
      const fim = inicio + percentual(item.quantidade)
      const trecho = `${item.cor} ${inicio}% ${fim}%`
      inicio = fim
      return trecho
    })

  return `conic-gradient(${partes.join(', ')})`
})

async function carregarContratos() {
  carregando.value = true
  erro.value = ''

  try {
    const [listaContratos, listaImoveis, listaOfertas] = await Promise.all([
      listarContratosAdmin(),
      listarImoveis(),
      listarOfertasAdmin()
    ])
    contratos.value = listaContratos
    imoveis.value = listaImoveis
    ofertas.value = listaOfertas
  } catch (e) {
    erro.value = e.message
  } finally {
    carregando.value = false
  }
}

async function aprovar(id) {
  if (!confirm('Deseja aprovar este contrato?')) return

  processando.value = id
  erro.value = ''
  sucesso.value = ''

  try {
    await aprovarContrato(id)
    sucesso.value = 'Contrato aprovado com sucesso!'
    await carregarContratos()
  } catch (e) {
    erro.value = e.message
  } finally {
    processando.value = null
  }
}

async function rejeitar(id) {
  if (!confirm('Deseja rejeitar este contrato?')) return

  processando.value = id
  erro.value = ''
  sucesso.value = ''

  try {
    await rejeitarContrato(id)
    sucesso.value = 'Contrato rejeitado.'
    await carregarContratos()
  } catch (e) {
    erro.value = e.message
  } finally {
    processando.value = null
  }
}

async function cancelar(id) {
  if (!confirm('Deseja cancelar este contrato e liberar o imóvel?')) return

  processando.value = id
  erro.value = ''
  sucesso.value = ''

  try {
    await cancelarContrato(id)
    sucesso.value = 'Contrato cancelado e imóvel liberado com sucesso!'
    await carregarContratos()
  } catch (e) {
    erro.value = e.message
  } finally {
    processando.value = null
  }
}

async function baixarPdf(id) {
  processando.value = `pdf-${id}`
  erro.value = ''

  try {
    const arquivo = await baixarContratoPdf(id)
    const url = URL.createObjectURL(arquivo)
    const link = document.createElement('a')
    link.href = url
    link.download = `contrato-${id}.pdf`
    link.click()
    window.setTimeout(() => URL.revokeObjectURL(url), 1000)
  } catch (e) {
    erro.value = e.message
  } finally {
    processando.value = null
  }
}

function formatarMoeda(valor) {
  if (valor == null) return 'Não informado'

  return Number(valor).toLocaleString('pt-BR', {
    style: 'currency',
    currency: 'BRL'
  })
}

onMounted(carregarContratos)
</script>

<template>
  <main class="painel">
    <h1>Painel do Administrador</h1>
    <p>Gerencie a aprovação dos contratos imobiliários.</p>

    <button
      @click="carregarContratos"
      :disabled="carregando"
    >
      {{ carregando ? 'Atualizando...' : 'Atualizar dados' }}
    </button>

    <p v-if="carregando">Carregando contratos...</p>
    <p v-if="erro" class="erro">{{ erro }}</p>
    <p v-if="sucesso" class="sucesso">{{ sucesso }}</p>

    <!-- INDICADORES -->
    <div class="indicadores">
      <button
        type="button"
        class="indicador"
        :class="{ ativo: secaoAtiva === 'todos' }"
        :aria-pressed="secaoAtiva === 'todos'"
        @click="secaoAtiva = 'todos'"
      >
        <h3>Total de contratos</h3>
        <strong>{{ totalContratos }}</strong>
      </button>

      <button
        type="button"
        class="indicador"
        :class="{ ativo: secaoAtiva === 'aguardando' }"
        :aria-pressed="secaoAtiva === 'aguardando'"
        @click="secaoAtiva = 'aguardando'"
      >
        <h3>Aguardando aprovação</h3>
        <strong>{{ aguardando.length }}</strong>
      </button>

      <button
        type="button"
        class="indicador"
        :class="{ ativo: secaoAtiva === 'aprovados' }"
        :aria-pressed="secaoAtiva === 'aprovados'"
        @click="secaoAtiva = 'aprovados'"
      >
        <h3>Aprovados</h3>
        <strong>{{ aprovados.length }}</strong>
      </button>

      <button
        type="button"
        class="indicador"
        :class="{ ativo: secaoAtiva === 'assinados' }"
        :aria-pressed="secaoAtiva === 'assinados'"
        @click="secaoAtiva = 'assinados'"
      >
        <h3>Assinados</h3>
        <strong>{{ assinados.length }}</strong>
      </button>

      <button
        type="button"
        class="indicador"
        :class="{ ativo: secaoAtiva === 'rejeitados' }"
        :aria-pressed="secaoAtiva === 'rejeitados'"
        @click="secaoAtiva = 'rejeitados'"
      >
        <h3>Rejeitados</h3>
        <strong>{{ rejeitados.length }}</strong>
      </button>
    </div>

    <!-- OPÇÕES FILTRADAS IMEDIATAMENTE ABAIXO DOS CARDS -->
    <section id="contratos" class="conteudo-indicador">
      <h2>
        {{
          secaoAtiva === 'aguardando'
            ? 'Contratos aguardando aprovação'
            : secaoAtiva === 'aprovados'
              ? 'Contratos aprovados'
              : secaoAtiva === 'assinados'
                ? 'Contratos assinados'
                : secaoAtiva === 'rejeitados'
                  ? 'Contratos rejeitados'
                  : 'Todos os contratos'
        }}
      </h2>

      <p v-if="!carregando && contratosVisiveis.length === 0">
        {{
          secaoAtiva === 'aguardando'
            ? 'Nenhum contrato aguardando aprovação.'
            : secaoAtiva === 'todos'
              ? 'Nenhum contrato cadastrado.'
              : 'Nenhum contrato nesta categoria.'
        }}
      </p>

      <div
        v-for="contrato in contratosVisiveis"
        :key="contrato.id"
        class="card"
      >
        <h3>{{ contrato.tituloImovel }}</h3>
        <p><strong>Contrato:</strong> #{{ contrato.id }}</p>
        <p><strong>Cliente:</strong> {{ contrato.nomeCliente }}</p>
        <p><strong>Corretor:</strong> {{ contrato.nomeCorretor }}</p>
        <p><strong>Valor:</strong> {{ formatarMoeda(contrato.valorOferta) }}</p>
        <p><strong>Status:</strong> {{ contrato.status }}</p>

        <p v-if="contrato.dataAssinatura">
          <strong>Assinado em:</strong>
          {{ new Date(contrato.dataAssinatura).toLocaleString('pt-BR') }}
        </p>

        <details>
          <summary>Visualizar contrato</summary>
          <pre>{{ contrato.conteudo }}</pre>
        </details>

        <button
          type="button"
          @click="baixarPdf(contrato.id)"
          :disabled="processando !== null"
        >
          {{
            processando === `pdf-${contrato.id}`
              ? 'Preparando PDF...'
              : 'Baixar PDF'
          }}
        </button>

        <template v-if="contrato.status === 'AGUARDANDO_APROVACAO'">
          <button
            @click="aprovar(contrato.id)"
            :disabled="processando !== null"
          >
            Aprovar contrato
          </button>

          <button
            class="btn-rejeitar"
            @click="rejeitar(contrato.id)"
            :disabled="processando !== null"
          >
            Rejeitar contrato
          </button>
        </template>

        <button
          v-if="contrato.status === 'AGUARDANDO_APROVACAO'
            || contrato.status === 'APROVADO'"
          class="btn-rejeitar"
          type="button"
          @click="cancelar(contrato.id)"
          :disabled="processando !== null"
        >
          Cancelar contrato
        </button>
      </div>
    </section>

    <div class="resumo-dashboard">
      <RouterLink
        class="resumo-card"
        :to="{ path: '/cadastros', query: { secao: 'imoveis' } }"
      >
        <span>Imóveis disponíveis</span>
        <strong>{{ imoveisDisponiveis }}</strong>
      </RouterLink>

      <RouterLink
        class="resumo-card"
        :to="{ path: '/cadastros', query: { secao: 'ofertas', status: 'PENDENTE' } }"
      >
        <span>Ofertas pendentes</span>
        <strong>{{ ofertasPendentes }}</strong>
      </RouterLink>

      <a
        class="resumo-card"
        href="#contratos"
        @click="secaoAtiva = 'aprovados'"
      >
        <span>Contratos aguardando assinatura</span>
        <strong>{{ contratosAguardandoAssinatura }}</strong>
      </a>
    </div>

    <!-- GRÁFICOS -->
    <section class="painel-graficos">
      <h2>Gráficos de contratos</h2>

      <div class="graficos">
        <!-- GRÁFICO DE BARRAS -->
        <div class="grafico-card">
          <h3>Contratos por status</h3>

          <div
            v-for="item in dadosGrafico"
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
                  width: `${item.quantidade / maiorQuantidade * 100}%`,
                  backgroundColor: item.cor
                }"
              ></div>
            </div>
          </div>

          <p v-if="totalContratos === 0" class="sem-dados">
            Nenhum contrato para exibir.
          </p>
        </div>

        <!-- GRÁFICO CIRCULAR -->
        <div class="grafico-card">
          <h3>Distribuição dos contratos</h3>

          <div class="grafico-circular-area">
            <div
              class="grafico-circular"
              :style="{ background: graficoCircular }"
            >
              <div class="centro-grafico">
                <strong>{{ totalContratos }}</strong>
                <span>Contratos</span>
              </div>
            </div>
          </div>

          <div class="legenda">
            <div
              v-for="item in dadosGrafico"
              :key="item.nome"
              class="legenda-item"
            >
              <span
                class="legenda-cor"
                :style="{ backgroundColor: item.cor }"
              ></span>

              <span>{{ item.nome }}</span>

              <strong>
                {{ percentual(item.quantidade).toFixed(1) }}%
              </strong>
            </div>
          </div>
        </div>
      </div>
    </section>

    <section class="painel-graficos">
      <h2>Panorama do sistema</h2>

      <div class="graficos graficos-dashboard">
        <div class="grafico-card">
          <h3>Imóveis por bairro</h3>
          <div
            v-for="item in imoveisPorBairro"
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
                  width: `${item.quantidade / maiorQuantidadeBairro * 100}%`,
                  backgroundColor: '#c58b1b'
                }"
              ></div>
            </div>
          </div>
          <p v-if="imoveisPorBairro.length === 0" class="sem-dados">
            Nenhum imóvel cadastrado.
          </p>
        </div>

        <div class="grafico-card">
          <h3>Ofertas por situação</h3>
          <div
            v-for="item in ofertasPorSituacao"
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
                  width: `${item.quantidade / maiorQuantidadeSituacao * 100}%`,
                  backgroundColor: '#234f70'
                }"
              ></div>
            </div>
          </div>
          <p v-if="ofertasPorSituacao.length === 0" class="sem-dados">
            Nenhuma oferta cadastrada.
          </p>
        </div>

        <div class="grafico-card">
          <h3>Imóveis por finalidade</h3>
          <div
            v-for="item in imoveisPorFinalidade"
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
                  width: `${item.quantidade / maiorQuantidadeFinalidade * 100}%`,
                  backgroundColor: '#16834a'
                }"
              ></div>
            </div>
          </div>
          <p v-if="imoveisPorFinalidade.length === 0" class="sem-dados">
            Nenhum imóvel cadastrado.
          </p>
        </div>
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

.indicadores {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 15px;
  margin: 25px 0;
}

.resumo-dashboard {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(210px, 1fr));
  gap: 15px;
  margin: 18px 0 28px;
}

.resumo-card {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 18px 20px;
  color: #233447;
  background: #fff;
  border: 1px solid #e2e8ee;
  border-radius: 12px;
  text-decoration: none;
  transition: border-color 0.18s ease, box-shadow 0.18s ease, transform 0.18s ease;
}

.resumo-card:hover {
  border-color: #c58b1b;
  box-shadow: 0 8px 22px #12334d12;
  transform: translateY(-2px);
}

.resumo-card span {
  color: #657587;
}

.resumo-card strong {
  color: #12334d;
  font-size: 1.8rem;
}

.indicador {
  width: 100%;
  text-align: left;
  background: #fff;
  color: #222;
  border: 1px solid #ddd;
  border-radius: 10px;
  padding: 20px;
  cursor: pointer;
  transition: border-color 0.18s ease, box-shadow 0.18s ease, transform 0.18s ease;
}

.indicador:hover,
.indicador.ativo {
  border-color: #c58b1b;
  box-shadow: 0 8px 22px #12334d12;
  transform: translateY(-2px);
}

.indicador h3 {
  font-size: 14px;
  margin-bottom: 10px;
}

.indicador strong {
  font-size: 28px;
  color: #2563eb;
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
}

.conteudo-indicador {
  margin-bottom: 24px;
}

.graficos {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 20px;
  margin-top: 20px;
}

.grafico-card {
  background: white;
  border: 1px solid #ddd;
  border-radius: 12px;
  padding: 25px;
  color: #222;
}

.grafico-card h3 {
  margin-bottom: 25px;
  color: #173b5e;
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
  width: 100%;
  height: 20px;
  background: #e5e7eb;
  border-radius: 10px;
  overflow: hidden;
}

.barra-valor {
  height: 100%;
  border-radius: 10px;
  transition: width 0.3s ease;
}

.grafico-circular-area {
  display: flex;
  justify-content: center;
  margin: 20px 0 30px;
}

.grafico-circular {
  width: 220px;
  height: 220px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.centro-grafico {
  width: 135px;
  height: 135px;
  background: white;
  border-radius: 50%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.centro-grafico strong {
  font-size: 35px;
  color: #173b5e;
}

.centro-grafico span {
  font-size: 13px;
  color: #536477;
}

.legenda {
  display: grid;
  gap: 12px;
}

.legenda-item {
  display: flex;
  align-items: center;
  gap: 10px;
}

.legenda-cor {
  width: 14px;
  height: 14px;
  border-radius: 4px;
  flex-shrink: 0;
}

.legenda-item strong {
  margin-left: auto;
}

.sem-dados {
  color: #64748b;
}

.card {
  background: #fff;
  color: #222;
  border: 1px solid #ddd;
  border-radius: 10px;
  padding: 20px;
  margin: 15px 0;
}

.card button {
  margin-top: 10px;
}

button {
  background: #2563eb;
  color: white;
  border: none;
  border-radius: 6px;
  padding: 10px 16px;
  margin: 8px 8px 8px 0;
  cursor: pointer;
}

button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.btn-rejeitar {
  background: #dc2626;
}

.erro {
  color: #dc2626;
}

.sucesso {
  color: #15803d;
}

details {
  margin: 15px 0;
}

summary {
  cursor: pointer;
  color: #2563eb;
}

pre {
  background: #f3f4f6;
  padding: 15px;
  white-space: pre-wrap;
  overflow-wrap: anywhere;
  border-radius: 6px;
}

@media (max-width: 600px) {
  .painel {
    width: calc(100% - 24px);
    margin: 18px auto;
    padding: 18px;
  }

  .graficos {
    grid-template-columns: 1fr;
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
