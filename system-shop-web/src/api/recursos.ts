import { ErroApi, requisitar } from './http'
import type {
  Cliente,
  Credito,
  DadosCliente,
  DadosProduto,
  NovaVenda,
  NovoCredito,
  Produto,
  Repasse,
  ResumoCaixa,
  Venda,
} from './tipos'

export const entrar = (email: string, senha: string) =>
  requisitar<{ token: string }>('POST', '/auth/login', { email, senha }).catch((motivo: unknown) => {
    const credenciaisErradas = motivo instanceof ErroApi && (motivo.status === 401 || motivo.status === 403)
    throw credenciaisErradas ? new ErroApi(motivo.status, 'E-mail ou senha incorretos.') : motivo
  })

export const listarClientes = () => requisitar<Cliente[]>('GET', '/cliente')
export const criarCliente = (dados: DadosCliente) => requisitar<Cliente>('POST', '/cliente', dados)
export const atualizarCliente = (id: number, dados: DadosCliente) =>
  requisitar<Cliente>('PUT', `/cliente/${id}`, dados)
export const excluirCliente = (id: number) => requisitar<void>('DELETE', `/cliente/${id}`)

export const listarProdutos = () => requisitar<Produto[]>('GET', '/produto')
export const criarProduto = (dados: DadosProduto) => requisitar<Produto>('POST', '/produto', dados)
export const atualizarProduto = (id: number, dados: Omit<DadosProduto, 'estoque'>) =>
  requisitar<Produto>('PUT', `/produto/${id}`, dados)
export const excluirProduto = (id: number) => requisitar<void>('DELETE', `/produto/${id}`)
export const darEntradaEstoque = (id: number, quantidade: number) =>
  requisitar<Produto>('PUT', `/produto/${id}/entrada-estoque`, { quantidade })

export const listarVendas = () => requisitar<Venda[]>('GET', '/venda')
export const criarVenda = (venda: NovaVenda) => requisitar<Venda>('POST', '/venda', venda)
export const cancelarVenda = (id: number) => requisitar<void>('DELETE', `/venda/${id}`)

export const listarCreditos = () => requisitar<Credito[]>('GET', '/credito')
export const lancarCredito = (credito: NovoCredito) => requisitar<Credito>('POST', '/credito', credito)
export const excluirCredito = (id: number) => requisitar<void>('DELETE', `/credito/${id}`)

export const buscarResumoCaixa = (data: string) => requisitar<ResumoCaixa>('GET', `/caixa?data=${data}`)

export const listarRepasses = () => requisitar<Repasse[]>('GET', '/repasse')
export const pagarRepasse = (id: number) => requisitar<Repasse>('PUT', `/repasse/${id}/pagar`)
export const desfazerPagamentoRepasse = (id: number) =>
  requisitar<Repasse>('PUT', `/repasse/${id}/desfazer-pagamento`)
