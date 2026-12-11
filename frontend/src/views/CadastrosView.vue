<script setup>
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { RouterLink, useRoute } from 'vue-router'
import { obterPerfil } from '../services/auth'
import {
  aceitarOfertaAdmin,
  atualizarBairro,
  atualizarFoto,
  atualizarImovel,
  atualizarTipoImovel,
  atualizarUsuario,
  cadastrarBairro,
  cadastrarFoto,
  cadastrarImovel,
  cadastrarTipoImovel,
  cadastrarUsuario,
  carregarArquivoFoto,
  definirCapaFoto,
  excluirBairro,
  excluirFoto,
  excluirImovel,
  excluirTipoImovel,
  excluirUsuario,
  listarBairros,
  listarFotosImovel,
  listarImoveis,
  listarOfertasAdmin,
  listarTiposImoveis,
  listarUsuarios,
  recusarOfertaAdmin
} from '../services/api'

const route = useRoute()
const administrador = obterPerfil() === 'ROLE_ADMIN'
const secoesPermitidas = administrador
  ? ['imoveis', 'bairros', 'tipos', 'usuarios', 'ofertas']
  : ['imoveis', 'bairros', 'tipos']

function secaoInicial() {
  const solicitada = String(route.query.secao || '')
  return secoesPermitidas.includes(solicitada)
    ? solicitada
    : 'imoveis'
}

const secao = ref(secaoInicial())
const carregando = ref(false)
const erro = ref('')
const sucesso = ref('')
const imoveis = ref([])
const bairros = ref([])
const tipos = ref([])
const fotosExistentes = ref([])
const fotosExistentesUrls = ref({})
const arquivosFotos = ref([])
const fotoCapaSelecionada = ref('')
const usuarios = ref([])
const ofertas = ref([])
const buscaUsuario = ref('')
const filtroOferta = ref(String(route.query.status || 'TODAS'))
const corretorSelecionado = ref({})
let proximaChaveFoto = 0

const opcionaisImovel = [
  'Lareira',
  'Piscina',
  'Piscina aquecida',
  'Closet',
  'Cozinha',
  'Cozinha planejada',
  'Sala de estar',
  'Sala de jantar',
  'Despensa',
  'Área de serviço',
  'Adega',
  'Aquecimento solar',
  'Placas solares',
  'Ar-condicionado',
  'Espaço gourmet',
  'Churrasqueira',
  'Varanda',
  'Sacada',
  'Jardim',
  'Quintal',
  'Playground',
  'Academia',
  'Salão de festas',
  'Elevador',
  'Portaria 24 horas',
  'Segurança 24 horas',
  'Portão eletrônico',
  'Câmeras de segurança',
  'Cerca elétrica',
  'Interfone',
  'Escritório',
  'Home office',
  'Suíte',
  'Banheira de hidromassagem',
  'Móveis planejados',
  'Piso aquecido',
  'Isolamento acústico',
  'Vista panorâmica',
  'Acessibilidade',
  'Espaço pet',
  'Depósito',
  'Garagem coberta',
  'Carregador para carro elétrico',
  'Condomínio fechado',
  'Internet por fibra óptica'
]

const imovelVazio = () => ({
  id: null,
  titulo: '',
  descricao: '',
  precoVenda: '',
  precoAluguel: '',
  finalidade: 'VENDA',
  status: 'DISPONIVEL',
  dormitorios: 0,
  banheiros: 0,
  garagem: 0,
  areaTotal: '',
  areaConstruida: '',
  endereco: '',
  numero: '',
  complemento: '',
  cep: '',
  destaque: false,
  bairroId: '',
  tipoImovelId: ''
})

const bairroVazio = () => ({
  id: null,
  nome: '',
  cidade: '',
  estado: '',
  cepInicial: ''
})

const tipoVazio = () => ({
  id: null,
  nome: '',
  descricao: ''
})

const usuarioVazio = () => ({
  id: null,
  nome: '',
  email: '',
  senha: '',
  tipo: 'USER'
})

const formImovel = ref(imovelVazio())
const formBairro = ref(bairroVazio())
const formTipo = ref(tipoVazio())
const formUsuario = ref(usuarioVazio())
const opcionaisSelecionados = ref([])
const opcionaisLegados = ref([])

const opcionaisDisponiveis = computed(() => [
  ...opcionaisImovel,
  ...opcionaisLegados.value
])

const corretores = computed(() =>
  usuarios.value.filter(usuario => usuario.tipo === 'CORRETOR')
)

const ofertasFiltradas = computed(() =>
  filtroOferta.value === 'TODAS'
    ? ofertas.value
    : ofertas.value.filter(oferta => oferta.status === filtroOferta.value)
)

function limparMensagens() {
  erro.value = ''
  sucesso.value = ''
}

function formatarMoedaCampo(campo, evento) {
  const digitos = evento.target.value.replace(/\D/g, '').slice(0, 15)
  formImovel.value[campo] = digitos
    ? (Number(digitos) / 100).toLocaleString('pt-BR', {
        style: 'currency',
        currency: 'BRL'
      })
    : ''
}

function converterMoedaParaNumero(valor) {
  if (!valor) return null
  const digitos = String(valor).replace(/\D/g, '')
  return digitos ? Number(digitos) / 100 : null
}

function carregarOpcionais(caracteristicas = '') {
  const valores = String(caracteristicas)
    .split(/[,;|\n]+/)
    .map(valor => valor.trim())
    .filter(Boolean)
  const normalizar = valor => valor.toLocaleLowerCase('pt-BR')
  const conhecidos = new Map(
    opcionaisImovel.map(opcional => [normalizar(opcional), opcional])
  )

  opcionaisSelecionados.value = [...new Set(
    valores.map(valor => conhecidos.get(normalizar(valor)) || valor)
  )]
  opcionaisLegados.value = [...new Set(
    valores.filter(valor => !conhecidos.has(normalizar(valor)))
  )]
}

function limparOpcionais() {
  opcionaisSelecionados.value = []
  opcionaisLegados.value = []
}

function limparPreviewsFotos() {
  Object.values(fotosExistentesUrls.value)
    .forEach(url => URL.revokeObjectURL(url))
  arquivosFotos.value.forEach(foto => URL.revokeObjectURL(foto.url))
  fotosExistentes.value = []
  fotosExistentesUrls.value = {}
  arquivosFotos.value = []
  fotoCapaSelecionada.value = ''
}

async function carregarFotosFormulario(imovelId, manterCapa = false) {
  Object.values(fotosExistentesUrls.value)
    .forEach(url => URL.revokeObjectURL(url))

  const capaAnterior = fotoCapaSelecionada.value
  const lista = await listarFotosImovel(imovelId)
  const arquivos = await Promise.all(
    lista.map(foto => carregarArquivoFoto(foto.id))
  )

  fotosExistentes.value = lista
  fotosExistentesUrls.value = Object.fromEntries(
    lista.map((foto, indice) => [
      foto.id,
      URL.createObjectURL(arquivos[indice])
    ])
  )

  const capaExistenteAnterior = manterCapa &&
    capaAnterior.startsWith('existente-') &&
    lista.some(foto => String(foto.id) === capaAnterior.slice(10))
  const capaNovaAnterior = manterCapa &&
    capaAnterior.startsWith('nova-') &&
    arquivosFotos.value.some(
      foto => `nova-${foto.chave}` === capaAnterior
    )

  if (!capaExistenteAnterior && !capaNovaAnterior) {
    const capa = lista.find(foto => foto.capa) || lista[0]
    fotoCapaSelecionada.value = capa
      ? `existente-${capa.id}`
      : arquivosFotos.value.length
        ? `nova-${arquivosFotos.value[0].chave}`
        : ''
  }
}

async function carregarTudo() {
  carregando.value = true
  limparMensagens()

  try {
    const [listaImoveis, listaBairros, listaTipos] = await Promise.all([
      listarImoveis(),
      listarBairros(),
      listarTiposImoveis()
    ])

    imoveis.value = listaImoveis
    bairros.value = listaBairros
    tipos.value = listaTipos

    if (administrador) {
      const [listaUsuarios, listaOfertas] = await Promise.all([
        listarUsuarios(),
        listarOfertasAdmin()
      ])
      usuarios.value = listaUsuarios
      ofertas.value = listaOfertas
    }

  } catch (e) {
    erro.value = e.message
  } finally {
    carregando.value = false
  }
}

function selecionarSecao(nome) {
  if (!secoesPermitidas.includes(nome)) return
  secao.value = nome
  limparMensagens()
}

watch(
  () => route.query.secao,
  valor => {
    const solicitada = String(valor || '')
    if (secoesPermitidas.includes(solicitada)) {
      secao.value = solicitada
    }
  }
)

watch(
  () => route.query.status,
  valor => {
    filtroOferta.value = String(valor || 'TODAS')
  }
)

async function editarImovel(imovel) {
  limparPreviewsFotos()
  formImovel.value = {
    id: imovel.id,
    titulo: imovel.titulo || '',
    descricao: imovel.descricao || '',
    precoVenda: imovel.precoVenda == null
      ? '' : Number(imovel.precoVenda).toLocaleString('pt-BR', {
          style: 'currency',
          currency: 'BRL'
        }),
    precoAluguel: imovel.precoAluguel == null
      ? '' : Number(imovel.precoAluguel).toLocaleString('pt-BR', {
          style: 'currency',
          currency: 'BRL'
        }),
    finalidade: imovel.finalidade || 'VENDA',
    status: imovel.status || 'DISPONIVEL',
    dormitorios: imovel.dormitorios ?? 0,
    banheiros: imovel.banheiros ?? 0,
    garagem: imovel.garagem ?? 0,
    areaTotal: imovel.areaTotal ?? '',
    areaConstruida: imovel.areaConstruida ?? '',
    endereco: imovel.endereco || '',
    numero: imovel.numero || '',
    complemento: imovel.complemento || '',
    cep: imovel.cep || '',
    destaque: Boolean(imovel.destaque),
    bairroId: imovel.bairro?.id ? String(imovel.bairro.id) : '',
    tipoImovelId: imovel.tipoImovel?.id
      ? String(imovel.tipoImovel.id)
      : ''
  }
  carregarOpcionais(imovel.caracteristicas)
  try {
    await carregarFotosFormulario(imovel.id)
  } catch (e) {
    erro.value = e.message
  }
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

function payloadImovel() {
  const dados = { ...formImovel.value }
  delete dados.id
  const { bairroId, tipoImovelId, ...campos } = dados

  return {
    ...campos,
    precoVenda: converterMoedaParaNumero(campos.precoVenda),
    precoAluguel: converterMoedaParaNumero(campos.precoAluguel),
    areaTotal: campos.areaTotal === '' ? null : campos.areaTotal,
    areaConstruida:
      campos.areaConstruida === '' ? null : campos.areaConstruida,
    caracteristicas: opcionaisSelecionados.value.join(', '),
    bairro: bairroId ? { id: Number(bairroId) } : null,
    tipoImovel: tipoImovelId ? { id: Number(tipoImovelId) } : null
  }
}

async function salvarImovel() {
  limparMensagens()
  carregando.value = true
  let imovelSalvo = false
  const estavaEditando = Boolean(formImovel.value.id)

  try {
    let imovelId = formImovel.value.id
    if (formImovel.value.id) {
      await atualizarImovel(formImovel.value.id, payloadImovel())
      imovelSalvo = true
    } else {
      const resultado = await cadastrarImovel(payloadImovel())
      if (!resultado?.id) {
        throw new Error(
          'O imóvel foi cadastrado, mas o servidor não retornou o identificador necessário para enviar as fotos.'
        )
      }
      imovelId = resultado.id
      formImovel.value.id = imovelId
      imovelSalvo = true
    }

    while (arquivosFotos.value.length > 0) {
      const fotoNova = arquivosFotos.value[0]
      const fotoSalva = await cadastrarFoto(imovelId, fotoNova.arquivo)
      URL.revokeObjectURL(fotoNova.url)
      arquivosFotos.value.shift()

      if (fotoCapaSelecionada.value === `nova-${fotoNova.chave}`) {
        fotoCapaSelecionada.value = `existente-${fotoSalva.id}`
      }
    }

    if (fotoCapaSelecionada.value.startsWith('existente-')) {
      await definirCapaFoto(fotoCapaSelecionada.value.slice(10))
    }

    formImovel.value = imovelVazio()
    limparOpcionais()
    limparPreviewsFotos()
    await carregarTudo()
    if (!erro.value) {
      sucesso.value = estavaEditando
        ? 'Imóvel e fotos salvos com sucesso.'
        : 'Imóvel cadastrado com sucesso.'
    }
  } catch (e) {
    erro.value = imovelSalvo
      ? `O imóvel foi salvo, mas não foi possível concluir o envio ou a seleção das fotos: ${e.message}`
      : e.message

    if (imovelSalvo && formImovel.value.id) {
      try {
        await carregarFotosFormulario(formImovel.value.id, true)
      } catch (erroFotos) {
        erro.value += ` Não foi possível atualizar a pré-visualização: ${erroFotos.message}`
      }
    }
  } finally {
    carregando.value = false
  }
}

function selecionarArquivosFotos(evento) {
  const arquivos = Array.from(evento.target.files || [])
  evento.target.value = ''
  const novasFotos = arquivos.map(arquivo => ({
    chave: ++proximaChaveFoto,
    arquivo,
    url: URL.createObjectURL(arquivo)
  }))
  arquivosFotos.value.push(...novasFotos)

  if (!fotoCapaSelecionada.value && arquivosFotos.value.length > 0) {
    fotoCapaSelecionada.value = `nova-${arquivosFotos.value[0].chave}`
  }
}

function removerArquivoFoto(chave) {
  const indice = arquivosFotos.value.findIndex(foto => foto.chave === chave)
  if (indice < 0) return

  const [foto] = arquivosFotos.value.splice(indice, 1)
  URL.revokeObjectURL(foto.url)

  if (fotoCapaSelecionada.value === `nova-${chave}`) {
    const capaExistente = fotosExistentes.value.find(item => item.capa)
      || fotosExistentes.value[0]
    fotoCapaSelecionada.value = capaExistente
      ? `existente-${capaExistente.id}`
      : arquivosFotos.value.length
        ? `nova-${arquivosFotos.value[0].chave}`
        : ''
  }
}

function cancelarEdicaoImovel() {
  formImovel.value = imovelVazio()
  limparOpcionais()
  limparPreviewsFotos()
}

async function removerImovel(imovel) {
  if (!confirm(`Confirma a exclusão do imóvel "${imovel.titulo}"?`)) return
  limparMensagens()

  try {
    await excluirImovel(imovel.id)
    sucesso.value = 'Imóvel excluído com sucesso.'
    await carregarTudo()
  } catch (e) {
    erro.value = e.message
  }
}

function editarBairro(bairro) {
  formBairro.value = { ...bairro }
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

async function salvarBairro() {
  limparMensagens()

  try {
    if (formBairro.value.id) {
      await atualizarBairro(formBairro.value.id, formBairro.value)
      sucesso.value = 'Bairro atualizado com sucesso.'
    } else {
      await cadastrarBairro(formBairro.value)
      sucesso.value = 'Bairro cadastrado com sucesso.'
    }
    formBairro.value = bairroVazio()
    await carregarTudo()
  } catch (e) {
    erro.value = e.message
  }
}

async function removerBairro(bairro) {
  if (!confirm(`Confirma a exclusão do bairro "${bairro.nome}"?`)) return
  limparMensagens()

  try {
    await excluirBairro(bairro.id)
    sucesso.value = 'Bairro excluído com sucesso.'
    await carregarTudo()
  } catch (e) {
    erro.value = e.message
  }
}

function editarTipo(tipo) {
  formTipo.value = { ...tipo }
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

async function salvarTipo() {
  limparMensagens()

  try {
    if (formTipo.value.id) {
      await atualizarTipoImovel(formTipo.value.id, formTipo.value)
      sucesso.value = 'Tipo de imóvel atualizado com sucesso.'
    } else {
      await cadastrarTipoImovel(formTipo.value)
      sucesso.value = 'Tipo de imóvel cadastrado com sucesso.'
    }
    formTipo.value = tipoVazio()
    await carregarTudo()
  } catch (e) {
    erro.value = e.message
  }
}

async function removerTipo(tipo) {
  if (!confirm(`Confirma a exclusão do tipo "${tipo.nome}"?`)) return
  limparMensagens()

  try {
    await excluirTipoImovel(tipo.id)
    sucesso.value = 'Tipo de imóvel excluído com sucesso.'
    await carregarTudo()
  } catch (e) {
    erro.value = e.message
  }
}

async function substituirFoto(id, evento) {
  const arquivo = evento.target.files?.[0]
  if (!arquivo) return

  limparMensagens()
  try {
    await atualizarFoto(id, arquivo)
    sucesso.value = 'Foto atualizada com sucesso.'
    await carregarFotosFormulario(formImovel.value.id, true)
  } catch (e) {
    erro.value = e.message
  } finally {
    evento.target.value = ''
  }
}

async function removerFoto(foto) {
  if (!confirm(`Confirma a exclusão da foto "${foto.nomeArquivo}"?`)) return
  limparMensagens()

  try {
    await excluirFoto(foto.id)
    sucesso.value = 'Foto excluída com sucesso.'
    if (fotoCapaSelecionada.value === `existente-${foto.id}`) {
      fotoCapaSelecionada.value = ''
    }
    await carregarFotosFormulario(formImovel.value.id, true)
    if (!fotoCapaSelecionada.value && fotosExistentes.value.length > 0) {
      fotoCapaSelecionada.value = `existente-${fotosExistentes.value[0].id}`
    }
  } catch (e) {
    erro.value = e.message
  }
}

async function buscarUsuarios() {
  limparMensagens()
  carregando.value = true

  try {
    usuarios.value = await listarUsuarios(buscaUsuario.value.trim())
  } catch (e) {
    erro.value = e.message
  } finally {
    carregando.value = false
  }
}

function editarUsuario(usuario) {
  formUsuario.value = {
    id: usuario.id,
    nome: usuario.nome || '',
    email: usuario.email || '',
    senha: '',
    tipo: usuario.tipo || 'USER'
  }
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

async function salvarUsuario() {
  limparMensagens()

  const dados = { ...formUsuario.value }
  if (!dados.senha) delete dados.senha

  try {
    if (dados.id) {
      await atualizarUsuario(dados.id, dados)
      sucesso.value = 'Usuário atualizado com sucesso.'
    } else {
      await cadastrarUsuario(dados)
      sucesso.value = 'Usuário cadastrado com sucesso.'
    }
    formUsuario.value = usuarioVazio()
    await buscarUsuarios()
  } catch (e) {
    erro.value = e.message
  }
}

async function removerUsuario(usuario) {
  if (!confirm(`Confirma a exclusão do usuário "${usuario.nome}"?`)) return
  limparMensagens()

  try {
    await excluirUsuario(usuario.id)
    sucesso.value = 'Usuário excluído com sucesso.'
    await buscarUsuarios()
  } catch (e) {
    erro.value = e.message
  }
}

async function atualizarOfertas() {
  limparMensagens()
  carregando.value = true

  try {
    ofertas.value = await listarOfertasAdmin()
  } catch (e) {
    erro.value = e.message
  } finally {
    carregando.value = false
  }
}

async function aceitarOferta(oferta) {
  const corretorId = corretorSelecionado.value[oferta.id]
  if (!corretorId) {
    erro.value = 'Selecione o corretor responsável antes de aceitar.'
    return
  }
  if (!confirm('Confirma aceitar esta oferta e atribuí-la ao corretor?')) {
    return
  }

  limparMensagens()
  try {
    await aceitarOfertaAdmin(oferta.id, Number(corretorId))
    sucesso.value = 'Oferta aceita e atribuída ao corretor.'
    await atualizarOfertas()
  } catch (e) {
    erro.value = e.message
  }
}

async function recusarOferta(oferta) {
  if (!confirm('Confirma a recusa desta oferta?')) return
  limparMensagens()

  try {
    await recusarOfertaAdmin(oferta.id)
    sucesso.value = 'Oferta recusada.'
    await atualizarOfertas()
  } catch (e) {
    erro.value = e.message
  }
}

function formatarMoeda(valor) {
  if (valor == null) return 'Não informado'
  return Number(valor).toLocaleString('pt-BR', {
    style: 'currency',
    currency: 'BRL'
  })
}

onMounted(carregarTudo)
onBeforeUnmount(limparPreviewsFotos)
</script>

<template>
  <main class="cadastros">
    <header class="cabecalho-pagina">
      <div>
        <p class="sobretitulo">ÁREA PRIVADA</p>
        <h1>Cadastros</h1>
        <p>
          {{
            administrador
              ? 'Gerencie imóveis, usuários, ofertas e demais cadastros.'
              : 'Gerencie imóveis e seus dados de localização e classificação.'
          }}
        </p>
      </div>
      <RouterLink v-if="administrador" to="/admin" class="link-painel">
        Painel administrativo
      </RouterLink>
    </header>

    <p v-if="erro" class="mensagem erro" role="alert">{{ erro }}</p>
    <p v-if="sucesso" class="mensagem sucesso" role="status">{{ sucesso }}</p>

    <nav class="abas" aria-label="Seções de cadastros">
      <button
        v-for="item in secoesPermitidas"
        :key="item"
        type="button"
        :class="{ ativa: secao === item }"
        :aria-pressed="secao === item"
        @click="selecionarSecao(item)"
      >
        {{
          {
            imoveis: 'Imóveis',
            bairros: 'Bairros',
            tipos: 'Tipos de imóveis',
            usuarios: 'Usuários',
            ofertas: 'Ofertas'
          }[item]
        }}
      </button>
    </nav>

    <p v-if="carregando" class="carregando">Carregando dados...</p>

    <section v-if="secao === 'imoveis'" class="secao">
      <h2>{{ formImovel.id ? 'Editar imóvel' : 'Cadastrar imóvel' }}</h2>

      <form class="formulario" @submit.prevent="salvarImovel">
        <label>
          Título
          <input v-model.trim="formImovel.titulo" required maxlength="255" />
        </label>
        <label class="campo-largo">
          Descrição
          <textarea v-model="formImovel.descricao" rows="3"></textarea>
        </label>
        <label>
          Finalidade
          <select v-model="formImovel.finalidade" required>
            <option value="VENDA">Venda</option>
            <option value="ALUGUEL">Aluguel</option>
            <option value="VENDA_ALUGUEL">Venda e aluguel</option>
          </select>
        </label>
        <label>
          Status
          <select v-model="formImovel.status" required>
            <option value="DISPONIVEL">Disponível</option>
            <option value="INDISPONIVEL">Indisponível</option>
            <option value="ALUGADO">Alugado</option>
            <option value="VENDIDO">Vendido</option>
          </select>
        </label>
        <label>
          Preço de venda
          <input
            :value="formImovel.precoVenda"
            type="text"
            inputmode="decimal"
            placeholder="R$ 0,00"
            @input="formatarMoedaCampo('precoVenda', $event)"
          />
        </label>
        <label>
          Preço de aluguel
          <input
            :value="formImovel.precoAluguel"
            type="text"
            inputmode="decimal"
            placeholder="R$ 0,00"
            @input="formatarMoedaCampo('precoAluguel', $event)"
          />
        </label>
        <label>
          Bairro
          <select v-model="formImovel.bairroId">
            <option value="">Selecione</option>
            <option v-for="bairro in bairros" :key="bairro.id" :value="String(bairro.id)">
              {{ bairro.nome }} — {{ bairro.cidade }}
            </option>
          </select>
        </label>
        <label>
          Tipo de imóvel
          <select v-model="formImovel.tipoImovelId">
            <option value="">Selecione</option>
            <option v-for="tipo in tipos" :key="tipo.id" :value="String(tipo.id)">
              {{ tipo.nome }}
            </option>
          </select>
        </label>
        <label>
          Endereço
          <input v-model.trim="formImovel.endereco" maxlength="255" />
        </label>
        <label>
          Número
          <input v-model.trim="formImovel.numero" maxlength="30" />
        </label>
        <label>
          Complemento
          <input v-model.trim="formImovel.complemento" maxlength="255" />
        </label>
        <label>
          CEP
          <input v-model.trim="formImovel.cep" maxlength="20" />
        </label>
        <label>
          Dormitórios
          <input v-model.number="formImovel.dormitorios" type="number" min="0" />
        </label>
        <label>
          Banheiros
          <input v-model.number="formImovel.banheiros" type="number" min="0" />
        </label>
        <label>
          Vagas de garagem
          <input v-model.number="formImovel.garagem" type="number" min="0" />
        </label>
        <label>
          Área total (m²)
          <input v-model="formImovel.areaTotal" type="number" min="0" step="0.01" />
        </label>
        <label>
          Área construída (m²)
          <input v-model="formImovel.areaConstruida" type="number" min="0" step="0.01" />
        </label>
        <fieldset class="opcionais campo-largo">
          <legend>Opcionais e comodidades</legend>
          <p>Marque tudo o que o imóvel oferece.</p>
          <div class="opcionais-grid">
            <label
              v-for="opcional in opcionaisDisponiveis"
              :key="opcional"
              class="opcional"
            >
              <input
                v-model="opcionaisSelecionados"
                type="checkbox"
                :value="opcional"
              />
              {{ opcional }}
            </label>
          </div>
        </fieldset>
        <label class="checkbox campo-largo">
          <input v-model="formImovel.destaque" type="checkbox" />
          Exibir como destaque
        </label>
        <div class="fotos-imovel campo-largo">
          <div>
            <h3>Fotos do imóvel</h3>
            <p>
              Selecione uma ou mais imagens e marque qual será exibida como
              foto de capa.
            </p>
          </div>

          <label>
            Adicionar imagens
            <input
              type="file"
              accept="image/*"
              multiple
              @change="selecionarArquivosFotos"
            />
          </label>

          <div
            v-if="fotosExistentes.length || arquivosFotos.length"
            class="lista-fotos-imovel"
          >
            <article
              v-for="foto in fotosExistentes"
              :key="`existente-${foto.id}`"
              class="foto-imovel"
            >
              <img
                v-if="fotosExistentesUrls[foto.id]"
                :src="fotosExistentesUrls[foto.id]"
                :alt="foto.nomeArquivo"
              />
              <div class="detalhes-foto">
                <strong>{{ foto.nomeArquivo }}</strong>
                <label class="seletor-capa">
                  <input
                    v-model="fotoCapaSelecionada"
                    type="radio"
                    name="fotoCapaImovel"
                    :value="`existente-${foto.id}`"
                  />
                  Foto de capa
                </label>
                <label>
                  Substituir imagem
                  <input
                    type="file"
                    accept="image/*"
                    @change="substituirFoto(foto.id, $event)"
                  />
                </label>
                <button
                  type="button"
                  class="perigo"
                  @click="removerFoto(foto)"
                  :disabled="carregando"
                >
                  Remover imagem
                </button>
              </div>
            </article>

            <article
              v-for="foto in arquivosFotos"
              :key="`nova-${foto.chave}`"
              class="foto-imovel"
            >
              <img :src="foto.url" :alt="foto.arquivo.name" />
              <div class="detalhes-foto">
                <strong>{{ foto.arquivo.name }}</strong>
                <label class="seletor-capa">
                  <input
                    v-model="fotoCapaSelecionada"
                    type="radio"
                    name="fotoCapaImovel"
                    :value="`nova-${foto.chave}`"
                  />
                  Foto de capa
                </label>
                <button
                  type="button"
                  class="perigo"
                  @click="removerArquivoFoto(foto.chave)"
                >
                  Remover da seleção
                </button>
              </div>
            </article>
          </div>
          <p v-else class="sem-fotos">
            Nenhuma imagem selecionada. Você pode adicionar fotos agora ou
            enquanto edita o imóvel.
          </p>
        </div>
        <div class="acoes campo-largo">
          <button type="submit" :disabled="carregando">
            {{ formImovel.id ? 'Salvar alterações' : 'Cadastrar imóvel' }}
          </button>
          <button
            v-if="formImovel.id || arquivosFotos.length"
            type="button"
            class="secundario"
            @click="cancelarEdicaoImovel"
          >
            Cancelar
          </button>
        </div>
      </form>

      <h2>Imóveis cadastrados</h2>
      <div class="lista">
        <article v-for="imovel in imoveis" :key="imovel.id" class="card">
          <h3>{{ imovel.titulo }}</h3>
          <p>{{ imovel.bairro?.nome || 'Sem bairro' }} · {{ imovel.finalidade || 'Finalidade não informada' }}</p>
          <p><strong>Status:</strong> {{ imovel.status }}</p>
          <p><strong>Venda:</strong> {{ formatarMoeda(imovel.precoVenda) }}</p>
          <div class="acoes">
            <button type="button" class="secundario" @click="editarImovel(imovel)">Editar</button>
            <button type="button" class="perigo" @click="removerImovel(imovel)">Excluir</button>
          </div>
        </article>
        <p v-if="!carregando && imoveis.length === 0" class="vazio">
          Nenhum imóvel cadastrado.
        </p>
      </div>
    </section>

    <section v-if="secao === 'bairros'" class="secao">
      <h2>{{ formBairro.id ? 'Editar bairro' : 'Cadastrar bairro' }}</h2>
      <form class="formulario formulario-curto" @submit.prevent="salvarBairro">
        <label>Nome<input v-model.trim="formBairro.nome" required maxlength="255" /></label>
        <label>Cidade<input v-model.trim="formBairro.cidade" required maxlength="255" /></label>
        <label>Estado<input v-model.trim="formBairro.estado" required maxlength="2" /></label>
        <label>CEP inicial<input v-model.trim="formBairro.cepInicial" maxlength="20" /></label>
        <div class="acoes campo-largo">
          <button type="submit">{{ formBairro.id ? 'Salvar alterações' : 'Cadastrar bairro' }}</button>
          <button v-if="formBairro.id" type="button" class="secundario" @click="formBairro = bairroVazio()">Cancelar edição</button>
        </div>
      </form>
      <div class="lista">
        <article v-for="bairro in bairros" :key="bairro.id" class="card">
          <h3>{{ bairro.nome }}</h3>
          <p>{{ bairro.cidade }}/{{ bairro.estado }} · CEP {{ bairro.cepInicial || 'não informado' }}</p>
          <div class="acoes">
            <button type="button" class="secundario" @click="editarBairro(bairro)">Editar</button>
            <button type="button" class="perigo" @click="removerBairro(bairro)">Excluir</button>
          </div>
        </article>
      </div>
    </section>

    <section v-if="secao === 'tipos'" class="secao">
      <h2>{{ formTipo.id ? 'Editar tipo de imóvel' : 'Cadastrar tipo de imóvel' }}</h2>
      <form class="formulario formulario-curto" @submit.prevent="salvarTipo">
        <label>Nome<input v-model.trim="formTipo.nome" required maxlength="255" /></label>
        <label class="campo-largo">Descrição<textarea v-model="formTipo.descricao" rows="3"></textarea></label>
        <div class="acoes campo-largo">
          <button type="submit">{{ formTipo.id ? 'Salvar alterações' : 'Cadastrar tipo' }}</button>
          <button v-if="formTipo.id" type="button" class="secundario" @click="formTipo = tipoVazio()">Cancelar edição</button>
        </div>
      </form>
      <div class="lista">
        <article v-for="tipo in tipos" :key="tipo.id" class="card">
          <h3>{{ tipo.nome }}</h3>
          <p>{{ tipo.descricao || 'Sem descrição.' }}</p>
          <div class="acoes">
            <button type="button" class="secundario" @click="editarTipo(tipo)">Editar</button>
            <button type="button" class="perigo" @click="removerTipo(tipo)">Excluir</button>
          </div>
        </article>
      </div>
    </section>

    <section v-if="administrador && secao === 'usuarios'" class="secao">
      <h2>{{ formUsuario.id ? 'Editar usuário' : 'Cadastrar usuário' }}</h2>
      <form class="formulario formulario-curto" @submit.prevent="salvarUsuario">
        <label>Nome<input v-model.trim="formUsuario.nome" required maxlength="255" /></label>
        <label>E-mail<input v-model.trim="formUsuario.email" type="email" required maxlength="255" /></label>
        <label>
          {{ formUsuario.id ? 'Nova senha (opcional)' : 'Senha' }}
          <input
            v-model="formUsuario.senha"
            type="password"
            :required="!formUsuario.id"
            autocomplete="new-password"
          />
        </label>
        <label>
          Perfil
          <select v-model="formUsuario.tipo" required>
            <option value="USER">Cliente</option>
            <option value="CORRETOR">Corretor</option>
            <option value="ADMIN">Administrador</option>
          </select>
        </label>
        <div class="acoes campo-largo">
          <button type="submit">{{ formUsuario.id ? 'Salvar alterações' : 'Cadastrar usuário' }}</button>
          <button v-if="formUsuario.id" type="button" class="secundario" @click="formUsuario = usuarioVazio()">Cancelar edição</button>
        </div>
      </form>

      <form class="busca-usuarios" @submit.prevent="buscarUsuarios">
        <label for="buscaUsuario">Buscar por nome ou e-mail</label>
        <input id="buscaUsuario" v-model="buscaUsuario" type="search" placeholder="Digite nome ou e-mail" />
        <button type="submit">Buscar</button>
      </form>

      <div class="lista">
        <article v-for="usuario in usuarios" :key="usuario.id" class="card">
          <h3>{{ usuario.nome }}</h3>
          <p>{{ usuario.email }}</p>
          <p><strong>Perfil:</strong> {{ usuario.tipo }}</p>
          <div class="acoes">
            <button type="button" class="secundario" @click="editarUsuario(usuario)">Editar</button>
            <button type="button" class="perigo" @click="removerUsuario(usuario)">Excluir</button>
          </div>
        </article>
        <p v-if="!carregando && usuarios.length === 0" class="vazio">
          Nenhum usuário encontrado.
        </p>
      </div>
    </section>

    <section v-if="administrador && secao === 'ofertas'" class="secao">
      <div class="titulo-ofertas">
        <h2>Gestão de ofertas</h2>
        <label>
          Situação
          <select v-model="filtroOferta">
            <option value="TODAS">Todas</option>
            <option value="PENDENTE">Pendentes</option>
            <option value="ACEITA">Aceitas</option>
            <option value="RECUSADA">Recusadas</option>
          </select>
        </label>
      </div>

      <div class="lista">
        <article v-for="oferta in ofertasFiltradas" :key="oferta.id" class="card">
          <h3>{{ oferta.tituloImovel }}</h3>
          <p><strong>Oferta:</strong> #{{ oferta.id }} · <strong>Cliente:</strong> {{ oferta.nomeCliente }}</p>
          <p><strong>Valor:</strong> {{ formatarMoeda(oferta.valorOferta) }}</p>
          <p><strong>Situação:</strong> {{ oferta.status }}</p>
          <p v-if="oferta.nomeCorretor"><strong>Corretor:</strong> {{ oferta.nomeCorretor }}</p>
          <p v-if="oferta.observacao"><strong>Observação:</strong> {{ oferta.observacao }}</p>

          <div v-if="oferta.status === 'PENDENTE'" class="acoes acao-oferta">
            <label>
              Atribuir corretor
              <select v-model="corretorSelecionado[oferta.id]" required>
                <option value="">Selecione</option>
                <option v-for="corretor in corretores" :key="corretor.id" :value="String(corretor.id)">
                  {{ corretor.nome }}
                </option>
              </select>
            </label>
            <button type="button" @click="aceitarOferta(oferta)">Aceitar oferta</button>
            <button type="button" class="perigo" @click="recusarOferta(oferta)">Recusar oferta</button>
          </div>
        </article>
        <p v-if="!carregando && ofertasFiltradas.length === 0" class="vazio">
          Nenhuma oferta nesta situação.
        </p>
      </div>
    </section>
  </main>
</template>

<style scoped>
.cadastros {
  width: min(1180px, calc(100% - 32px));
  margin: 34px auto;
  padding: clamp(20px, 4vw, 38px);
  background: #fff;
  border: 1px solid #e6ebef;
  border-radius: 18px;
  box-shadow: 0 12px 36px #12334d0d;
}

.cabecalho-pagina,
.titulo-ofertas {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
}

.sobretitulo {
  color: #c58b1b;
  font-size: 0.75rem;
  font-weight: 800;
  letter-spacing: 0.12em;
}

h1,
h2,
h3 {
  color: #12334d;
}

h1 {
  font-size: clamp(1.9rem, 3vw, 2.5rem);
  letter-spacing: -0.035em;
}

.cabecalho-pagina > div > p:last-child {
  color: #657587;
}

.link-painel {
  padding: 10px 15px;
  border: 1px solid #d5dee6;
  border-radius: 8px;
  color: #12334d;
  font-weight: 700;
}

.abas {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin: 26px 0;
  padding-bottom: 14px;
  border-bottom: 1px solid #e4e9ee;
}

.abas button {
  margin: 0;
  padding: 9px 14px;
  color: #46596c;
  background: #f3f6f8;
  border-radius: 8px;
}

.abas button.ativa {
  color: #fff;
  background: #12334d;
}

.secao {
  margin-top: 24px;
}

.secao > h2,
.titulo-ofertas h2 {
  margin-bottom: 16px;
}

.formulario {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 15px;
  margin: 16px 0 32px;
  padding: 20px;
  background: #f7f9fa;
  border: 1px solid #e4e9ee;
  border-radius: 12px;
}

.formulario label,
.fotos-imovel > label,
.detalhes-foto > label,
.busca-usuarios label,
.titulo-ofertas label,
.acao-oferta label,
.detalhes-foto label {
  display: grid;
  gap: 6px;
  color: #405469;
  font-size: 0.9rem;
  font-weight: 650;
}

input,
select,
textarea {
  width: 100%;
  min-height: 42px;
  padding: 10px 12px;
  color: #233447;
  background: #fff;
  border: 1px solid #d6dfe7;
  border-radius: 7px;
  font: inherit;
}

textarea {
  resize: vertical;
}

.campo-largo {
  grid-column: 1 / -1;
}

.checkbox {
  display: flex !important;
  align-items: center;
  gap: 9px !important;
}

.checkbox input {
  width: 18px;
  min-height: 18px;
}

.opcionais {
  min-width: 0;
  margin: 0;
  padding: 18px;
  border: 1px solid #d6dfe7;
  border-radius: 9px;
  background: #fff;
}

.opcionais legend {
  padding: 0 7px;
  color: #12334d;
  font-weight: 700;
}

.opcionais > p {
  margin: 0 0 12px;
  color: #657587;
}

.opcionais-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(185px, 1fr));
  gap: 8px;
}

.opcional {
  display: flex !important;
  align-items: center;
  gap: 8px !important;
  padding: 9px 10px;
  border: 1px solid #e2e8ee;
  border-radius: 7px;
  background: #f8fafb;
  font-weight: 500 !important;
}

.opcional input {
  flex: 0 0 16px;
  width: 16px;
  min-height: 16px;
  margin: 0;
}

.acoes {
  display: flex;
  flex-wrap: wrap;
  align-items: end;
  gap: 9px;
}

button {
  margin: 0;
  padding: 10px 15px;
  color: #fff;
  background: #12334d;
  border: 0;
  border-radius: 8px;
  font: inherit;
  font-weight: 700;
  cursor: pointer;
}

button:disabled {
  opacity: 0.55;
  cursor: not-allowed;
}

button.secundario {
  color: #12334d;
  background: #eaf0f4;
}

button.perigo {
  background: #b83b35;
}

.lista {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(260px, 1fr));
  gap: 14px;
  margin-top: 16px;
}

.card {
  min-width: 0;
  padding: 18px;
  background: #fff;
  border: 1px solid #e2e8ee;
  border-radius: 12px;
  box-shadow: 0 5px 18px #12334d08;
}

.card h3 {
  margin-bottom: 8px;
}

.card p {
  margin: 6px 0;
  color: #596b7d;
  overflow-wrap: anywhere;
}

.card .acoes {
  margin-top: 14px;
}

.formulario-curto {
  max-width: 820px;
}

.busca-usuarios {
  display: grid;
  grid-template-columns: minmax(220px, 1fr) auto;
  gap: 10px;
  align-items: end;
  max-width: 700px;
}

.busca-usuarios label {
  grid-column: 1 / -1;
}

.fotos-imovel {
  display: grid;
  gap: 14px;
  padding: 18px;
  background: #fff;
  border: 1px solid #e2e8ee;
  border-radius: 10px;
}

.fotos-imovel h3 {
  margin-bottom: 5px;
  color: #12334d;
}

.fotos-imovel p,
.sem-fotos {
  margin: 0;
  color: #657587;
}

.lista-fotos-imovel {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 12px;
}

.foto-imovel {
  display: grid;
  grid-template-columns: minmax(90px, 130px) minmax(0, 1fr);
  gap: 12px;
  align-items: start;
  padding: 12px;
  border: 1px solid #e2e8ee;
  border-radius: 9px;
}

.foto-imovel img {
  width: 100%;
  height: 100px;
  object-fit: cover;
  border-radius: 6px;
  background: #edf1f4;
}

.detalhes-foto {
  display: grid;
  align-content: start;
  gap: 8px;
  min-width: 0;
}

.detalhes-foto strong {
  overflow-wrap: anywhere;
}

.detalhes-foto > button {
  justify-self: start;
}

.seletor-capa {
  display: flex !important;
  align-items: center;
  gap: 7px !important;
}

.seletor-capa input {
  width: 16px;
  min-height: 16px;
  margin: 0;
}

.acao-oferta {
  align-items: end;
}

.acao-oferta label {
  min-width: 180px;
  flex: 1;
}

.titulo-ofertas label {
  min-width: 180px;
}

.mensagem {
  margin: 14px 0;
  padding: 12px 14px;
  border-radius: 8px;
}

.erro {
  color: #9f2525;
  background: #fff0ef;
}

.sucesso {
  color: #17653a;
  background: #ecf8f0;
}

.vazio,
.carregando {
  padding: 14px 0;
  color: #657587;
}

@media (max-width: 680px) {
  .cadastros {
    width: calc(100% - 20px);
    margin: 14px auto;
    padding: 18px 14px;
    border-radius: 12px;
  }

  .cabecalho-pagina,
  .titulo-ofertas {
    align-items: flex-start;
    flex-direction: column;
  }

  .formulario {
    grid-template-columns: 1fr;
  }

  .busca-usuarios {
    grid-template-columns: 1fr;
  }

  .foto-imovel {
    grid-template-columns: 1fr;
  }
}
</style>
