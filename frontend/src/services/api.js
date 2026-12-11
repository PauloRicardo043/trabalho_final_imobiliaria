
import { obterToken, realizarLogout } from './auth'

const API_URL = ''

export async function requisicao(url, opcoes = {}) {
  const token = obterToken()
  const ehMultipart =
    typeof FormData !== 'undefined' && opcoes.body instanceof FormData

  const headers = {
    ...(!ehMultipart && { 'Content-Type': 'application/json' }),
    ...opcoes.headers
  }

  if (token) {
    headers.Authorization = `Bearer ${token}`
  }

  let resposta

  try {
    resposta = await fetch(`${API_URL}${url}`, {
      ...opcoes,
      headers
    })
  } catch {
    throw new Error(
      'Não foi possível conectar ao servidor. Verifique se o Spring Boot está executando.'
    )
  }

  const contentType = resposta.headers.get('content-type') || ''
  const dados = await resposta.json().catch(() => null)

  if (resposta.status === 401 && token) {
    realizarLogout()

    if (window.location.pathname !== '/login') {
      window.location.href = '/login'
    }

    throw new Error('Sua sessão expirou. Faça login novamente.')
  }

  if (!resposta.ok) {
    const mensagensPadrao = {
      400: 'Os dados enviados são inválidos.',
      403: 'Acesso negado.',
      404: 'O item solicitado não foi encontrado.',
      409: 'A operação não pôde ser concluída por conflito com os dados.',
      500: 'O servidor encontrou um erro interno.'
    }
    const erro = new Error(
      dados?.message ||
      dados?.error ||
      mensagensPadrao[resposta.status] ||
      `Erro ao comunicar com o servidor (${resposta.status}).`
    )

    erro.status = resposta.status
    throw erro
  }

  if (contentType.includes('text/html')) {
    throw new Error(
      'O servidor retornou uma página HTML no lugar dos dados. Verifique a configuração do proxy da API.'
    )
  }

  return dados
}

/* ===== IMÓVEIS ===== */

export function listarImoveis() {
  return requisicao('/imoveis')
}

export function buscarImovel(id) {
  return requisicao(`/imoveis/${id}`)
}

export function enviarContatoImovel(id, interesse) {
  return requisicao(`/imoveis/sabermais/${id}`, {
    method: 'POST',
    body: JSON.stringify(interesse)
  })
}

export function cadastrarImovel(imovel) {
  return requisicao('/imoveis', {
    method: 'POST',
    body: JSON.stringify(imovel)
  })
}

export function atualizarImovel(id, imovel) {
  return requisicao(`/imoveis/${id}`, {
    method: 'PUT',
    body: JSON.stringify(imovel)
  })
}

export function excluirImovel(id) {
  return requisicao(`/imoveis/${id}`, { method: 'DELETE' })
}

export function listarBairros() {
  return requisicao('/bairros')
}

export function cadastrarBairro(bairro) {
  return requisicao('/bairros', {
    method: 'POST',
    body: JSON.stringify(bairro)
  })
}

export function atualizarBairro(id, bairro) {
  return requisicao(`/bairros/${id}`, {
    method: 'PUT',
    body: JSON.stringify(bairro)
  })
}

export function excluirBairro(id) {
  return requisicao(`/bairros/${id}`, { method: 'DELETE' })
}

export function listarTiposImoveis() {
  return requisicao('/tipos_imoveis')
}

export function cadastrarTipoImovel(tipo) {
  return requisicao('/tipos_imoveis', {
    method: 'POST',
    body: JSON.stringify(tipo)
  })
}

export function atualizarTipoImovel(id, tipo) {
  return requisicao(`/tipos_imoveis/${id}`, {
    method: 'PUT',
    body: JSON.stringify(tipo)
  })
}

export function excluirTipoImovel(id) {
  return requisicao(`/tipos_imoveis/${id}`, { method: 'DELETE' })
}

export function listarFotosImovel(imovelId) {
  return requisicao(`/fotos/imovel/${imovelId}`)
}

export function cadastrarFoto(imovelId, arquivo) {
  const body = new FormData()
  body.append('imovelId', imovelId)
  body.append('arquivo', arquivo)

  return requisicao('/fotos', { method: 'POST', body })
}

export function atualizarFoto(id, arquivo) {
  const body = new FormData()
  body.append('arquivo', arquivo)

  return requisicao(`/fotos/${id}`, { method: 'PUT', body })
}

export function definirCapaFoto(id) {
  return requisicao(`/fotos/${id}/destaque`, { method: 'PUT' })
}

export function excluirFoto(id) {
  return requisicao(`/fotos/${id}`, { method: 'DELETE' })
}

export function urlArquivoFoto(id) {
  return `/fotos/${id}/arquivo`
}

export function carregarArquivoFoto(id) {
  return requisicaoBlob(
    urlArquivoFoto(id),
    'Erro ao carregar a foto'
  )
}

/* ===== AUTENTICAÇÃO ===== */

export function realizarLogin(email, senha) {
  return requisicao('/public/login', {
    method: 'POST',
    body: JSON.stringify({ email, senha })
  })
}

export function cadastrarCliente(nome, email, senha) {
  return requisicao('/public/register', {
    method: 'POST',
    body: JSON.stringify({ nome, email, senha, tipo: 'USER' })
  })
}

/* ===== OFERTAS ===== */

export function enviarOferta(imovelId, valorOferta, observacao, tipoOferta) {
  return requisicao('/ofertas', {
    method: 'POST',
    body: JSON.stringify({ imovelId, valorOferta, observacao, tipoOferta })
  })
}

export function listarMinhasOfertas() {
  return requisicao('/ofertas/minhas')
}

export function listarOfertasPendentes() {
  return requisicao('/ofertas/pendentes')
}

export function listarOfertasAceitas() {
  return requisicao('/ofertas/aceitas')
}

export function listarOfertasAdmin(status = '') {
  const query = status ? `?status=${encodeURIComponent(status)}` : ''
  return requisicao(`/ofertas/admin${query}`)
}

export function aceitarOfertaAdmin(id, corretorId) {
  return requisicao(`/ofertas/admin/${id}/aceitar`, {
    method: 'PATCH',
    body: JSON.stringify({ corretorId })
  })
}

export function recusarOfertaAdmin(id) {
  return requisicao(`/ofertas/admin/${id}/recusar`, {
    method: 'PATCH'
  })
}

export function aceitarOferta(id) {
  return requisicao(`/ofertas/${id}/aceitar`, {
    method: 'PATCH'
  })
}

export function recusarOferta(id) {
  return requisicao(`/ofertas/${id}/recusar`, {
    method: 'PATCH'
  })
}

/* ===== CONTRATOS ===== */

export function prepararContrato(ofertaId) {
  return requisicao('/contratos', {
    method: 'POST',
    body: JSON.stringify({ ofertaId })
  })
}

export function listarContratosCorretor() {
  return requisicao('/contratos/corretor')
}

export function listarContratosAdmin() {
  return requisicao('/contratos/admin')
}

export function aprovarContrato(id) {
  return requisicao(`/contratos/${id}/aprovar`, {
    method: 'PATCH'
  })
}

export function rejeitarContrato(id) {
  return requisicao(`/contratos/${id}/rejeitar`, {
    method: 'PATCH'
  })
}

export function cancelarContrato(id) {
  return requisicao(`/contratos/${id}/cancelar`, {
    method: 'PATCH'
  })
}

async function requisicaoBlob(url, mensagemErro) {
  const token = obterToken()
  let resposta

  try {
    resposta = await fetch(`${API_URL}${url}`, {
      headers: token ? { Authorization: `Bearer ${token}` } : {}
    })
  } catch {
    throw new Error(
      'Não foi possível conectar ao servidor. Verifique se o Spring Boot está executando.'
    )
  }

  if (resposta.status === 401 && token) {
    realizarLogout()
    if (window.location.pathname !== '/login') {
      window.location.href = '/login'
    }
    throw new Error('Sua sessão expirou. Faça login novamente.')
  }

  if (!resposta.ok) {
    const dados = await resposta.json().catch(() => null)
    throw new Error(
      dados?.message ||
      dados?.error ||
      `${mensagemErro} (${resposta.status}).`
    )
  }

  return resposta.blob()
}

export function baixarContratoPdf(id) {
  return requisicaoBlob(
    `/contratos/${id}/pdf`,
    'Erro ao baixar o contrato'
  )
}

export function listarMeusContratos() {
  return requisicao('/contratos/meus')
}

export function assinarContrato(id, assinatura) {
  return requisicao(`/contratos/${id}/assinar`, {
    method: 'PATCH',
    body: JSON.stringify({ assinatura })
  })
}

/* ===== FAVORITOS ===== */

export function listarFavoritos() {
  return requisicao('/favoritos')
}

export function adicionarFavorito(imovelId) {
  return requisicao(`/favoritos/${imovelId}`, {
    method: 'POST'
  })
}

export function removerFavorito(imovelId) {
  return requisicao(`/favoritos/${imovelId}`, {
    method: 'DELETE'
  })
}

/* ===== USUÁRIOS ===== */

export function listarUsuarios(busca = '') {
  const query = busca ? `?busca=${encodeURIComponent(busca)}` : ''
  return requisicao(`/users${query}`)
}

export function cadastrarUsuario(usuario) {
  return requisicao('/users', {
    method: 'POST',
    body: JSON.stringify(usuario)
  })
}

export function atualizarUsuario(id, usuario) {
  return requisicao(`/users/${id}`, {
    method: 'PUT',
    body: JSON.stringify(usuario)
  })
}

export function excluirUsuario(id) {
  return requisicao(`/users/${id}`, { method: 'DELETE' })
}
