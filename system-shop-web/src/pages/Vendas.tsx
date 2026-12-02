import { Link } from 'react-router-dom'
import { cancelarVenda, listarVendas } from '../api/recursos'
import type { Venda } from '../api/tipos'
import { AvisoErro } from '../components/AvisoErro'
import { EstadoLista } from '../components/EstadoLista'
import { formasPagamento, formatarDataHora, formatarMoeda } from '../formatadores'
import { useAcao, useDados } from '../hooks/useDados'

export function Vendas() {
  const vendas = useDados(listarVendas)
  const acao = useAcao()

  function cancelar(venda: Venda) {
    const devolucao = venda.creditoUsado > 0 ? ' e o crédito de troca volta para a cliente' : ''
    if (window.confirm(`Cancelar a venda nº ${venda.id}? Os itens voltam para o estoque${devolucao}.`))
      acao.executar(() => cancelarVenda(venda.id).then(vendas.recarregar))
  }

  return (
    <>
      <div className="cabecalho">
        <h1 className="titulo">Vendas</h1>
        <Link to="/vendas/nova" className="botao botao-primario">
          Nova venda
        </Link>
      </div>

      <AvisoErro mensagem={acao.erro} />

      <EstadoLista
        recurso={vendas}
        vazio={
          <p>
            Nenhuma venda registrada. <Link to="/vendas/nova">Registre a primeira.</Link>
          </p>
        }
      >
        {(itens) => (
          <div className="tabela-rolagem">
            <table className="tabela">
              <thead>
                <tr>
                  <th scope="col" className="numero">
                    Nº
                  </th>
                  <th scope="col">Data e hora</th>
                  <th scope="col">Cliente</th>
                  <th scope="col">Itens</th>
                  <th scope="col" className="numero">
                    Total
                  </th>
                  <th scope="col">Pagamento</th>
                  <th scope="col">Ações</th>
                </tr>
              </thead>
              <tbody>
                {itens
                  .toSorted((a, b) => b.data.localeCompare(a.data) || b.id - a.id)
                  .map((venda) => (
                    <tr key={venda.id}>
                      <th scope="row" className="numero">
                        {venda.id}
                      </th>
                      <td>{formatarDataHora(venda.data)}</td>
                      <td>{venda.cliente.nome}</td>
                      <td>{venda.itens.map((item) => `${item.quantidade}× ${item.produto.nome}`).join(', ')}</td>
                      <td className="numero">
                        <span className="etiqueta">{formatarMoeda(venda.totalVenda)}</span>
                      </td>
                      <td>
                        <div className="empilhado">
                          {venda.formaPagamento && formasPagamento[venda.formaPagamento]}
                          {venda.creditoUsado > 0 && (
                            <span className="texto-suave">{formatarMoeda(venda.creditoUsado)} em crédito de troca</span>
                          )}
                        </div>
                      </td>
                      <td>
                        <div className="acoes">
                          <button type="button" className="botao botao-perigo" onClick={() => cancelar(venda)}>
                            Cancelar venda
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))}
              </tbody>
            </table>
          </div>
        )}
      </EstadoLista>
    </>
  )
}
