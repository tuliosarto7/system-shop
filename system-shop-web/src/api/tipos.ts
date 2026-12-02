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
}

export type DadosProduto = Omit<Produto, 'id'>

export type Venda = {
  id: number
  data: string
  cliente: Cliente
  totalVenda: number
}

export type NovaVenda = {
  clienteId: number
  itens: { produtoId: number; quantidade: number; preco_unitario: number }[]
}
