export type Cliente = {
  id: number
  nome: string
  telefone: string
  email: string
  data_cadastro: string | null
}

export type DadosCliente = Omit<Cliente, 'id'>

export type Produto = {
  id: number
  nome: string
  descricao: string
  preco: number
  estoque: number
  origem: 'PROPRIA' | 'CONSIGNADA'
  consignante: Cliente | null
  valorRepasse: number | null
}

export type DadosProduto = Omit<Produto, 'id' | 'consignante'> & { consignanteId: number | null }

export type ItemVenda = {
  id: number
  quantidade: number
  preco_unitario: number
  produto: Produto
}

export type Venda = {
  id: number
  data: string
  cliente: Cliente
  totalVenda: number
  itens: ItemVenda[]
}

export type NovaVenda = {
  clienteId: number
  itens: { produtoId: number; quantidade: number; preco_unitario: number }[]
}

export type Repasse = {
  id: number
  consignante: Cliente
  produtoNome: string
  vendaId: number
  vendidoEm: string
  valor: number
  status: 'PENDENTE' | 'PAGO'
  pagoEm: string | null
}
