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
  tamanho: string | null
  marca: string | null
  genero: GeneroPeca | null
  estado: EstadoPeca | null
}

export type GeneroPeca = 'MENINA' | 'MENINO' | 'UNISSEX'

export type EstadoPeca = 'NOVO_COM_ETIQUETA' | 'SEMINOVO' | 'USADO'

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
  creditoUsado: number
  formaPagamento: FormaPagamento | null
  itens: ItemVenda[]
}

export type FormaPagamento = 'DINHEIRO' | 'PIX' | 'DEBITO' | 'CREDITO'

export type Credito = {
  id: number
  cliente: Cliente
  valor: number
  saldo: number
  observacao: string
  criadoEm: string
  venceEm: string
  vencido: boolean
  usado: boolean
}

export type ResumoCaixa = {
  data: string
  quantidadeVendas: number
  totalVendido: number
  recebidoPorForma: Record<FormaPagamento, number>
  creditoTrocaUsado: number
  quantidadeTrocas: number
  creditoConcedido: number
  quantidadeRepassesPagos: number
  repassesPagos: number
}

export type NovoCredito = { clienteId: number; valor: number; observacao: string }

export type NovaVenda = {
  clienteId: number
  creditoUsado: number
  formaPagamento: FormaPagamento | null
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
