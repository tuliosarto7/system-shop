import type { EstadoPeca, FormaPagamento, GeneroPeca, Produto } from './api/tipos'

export const formasPagamento: Record<FormaPagamento, string> = {
  DINHEIRO: 'Dinheiro',
  PIX: 'Pix',
  DEBITO: 'Cartão de débito',
  CREDITO: 'Cartão de crédito',
}

export const generosPeca: Record<GeneroPeca, string> = {
  MENINA: 'Menina',
  MENINO: 'Menino',
  UNISSEX: 'Unissex',
}

export const estadosPeca: Record<EstadoPeca, string> = {
  NOVO_COM_ETIQUETA: 'Novo com etiqueta',
  SEMINOVO: 'Seminovo',
  USADO: 'Usado',
}

export const descreverPeca = (produto: Produto) =>
  [
    produto.tamanho && `Tam. ${produto.tamanho}`,
    produto.marca,
    produto.genero && generosPeca[produto.genero],
    produto.estado && estadosPeca[produto.estado],
  ]
    .filter(Boolean)
    .join(', ')

const moeda = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' })
const dataHora = new Intl.DateTimeFormat('pt-BR', { dateStyle: 'short', timeStyle: 'short' })
const data = new Intl.DateTimeFormat('pt-BR', { timeZone: 'UTC' })

export const formatarMoeda = (valor: number) => moeda.format(valor)

export const formatarDataHora = (iso: string) => dataHora.format(new Date(iso))

export function formatarData(valor: string | null) {
  if (!valor) return 'Não informada'
  return /^\d{4}-\d{2}-\d{2}/.test(valor) ? data.format(new Date(valor.slice(0, 10))) : valor
}

export const hojeIso = () => new Date().toLocaleDateString('sv-SE')
