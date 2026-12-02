import { useState } from 'react'
import { Link } from 'react-router-dom'
import { criarVenda, listarClientes, listarProdutos } from '../api/recursos'
import type { Venda } from '../api/tipos'
import { AvisoErro } from '../components/AvisoErro'
import { EstadoLista } from '../components/EstadoLista'
import { Campo, CampoSelecao } from '../components/FormularioModal'
import { formatarMoeda } from '../formatadores'
import { useAcao, useDados } from '../hooks/useDados'

export function NovaVenda() {
  const clientes = useDados(listarClientes)
  const produtos = useDados(listarProdutos)
  const [clienteId, setClienteId] = useState('')
  const [busca, setBusca] = useState('')
  const [quantidades, setQuantidades] = useState(new Map<number, number>())
  const [vendaRegistrada, setVendaRegistrada] = useState<Venda | null>(null)
  const acao = useAcao()

  const linhas = [...quantidades].flatMap(([produtoId, pedida]) => {
    const produto = produtos.dados?.find((candidato) => candidato.id === produtoId)
    const quantidade = Math.min(pedida, produto?.estoque ?? 0)
    return produto && quantidade > 0 ? [{ produto, quantidade }] : []
  })
  const total = linhas.reduce((soma, { produto, quantidade }) => soma + produto.preco * quantidade, 0)
  const quantidadeNoCupom = (produtoId: number) =>
    linhas.find((linha) => linha.produto.id === produtoId)?.quantidade ?? 0

  function definirQuantidade(produtoId: number, quantidade: number) {
    setVendaRegistrada(null)
    setQuantidades((atuais) => {
      const novas = new Map(atuais)
      if (quantidade > 0) novas.set(produtoId, quantidade)
      else novas.delete(produtoId)
      return novas
    })
  }

  async function registrar() {
    await acao.executar(async () => {
      const venda = await criarVenda({
        clienteId: Number(clienteId),
        itens: linhas.map(({ produto, quantidade }) => ({
          produtoId: produto.id,
          quantidade,
          preco_unitario: produto.preco,
        })),
      })
      setQuantidades(new Map())
      setClienteId('')
      setVendaRegistrada(venda)
    })
    produtos.recarregar()
  }

  const termo = busca.trim().toLocaleLowerCase('pt-BR')

  return (
    <>
      <div className="cabecalho">
        <h1 className="titulo">Nova venda</h1>
      </div>

      <div className="balcao">
        <div>
          <section className="secao" aria-labelledby="titulo-cliente">
            <h2 id="titulo-cliente" className="subtitulo">
              Cliente
            </h2>
            <EstadoLista
              recurso={clientes}
              vazio={
                <p>
                  Nenhum cliente cadastrado. <Link to="/clientes">Cadastre o primeiro.</Link>
                </p>
              }
            >
              {(lista) => (
                <CampoSelecao
                  rotulo="Quem está comprando"
                  value={clienteId}
                  onChange={(evento) => setClienteId(evento.target.value)}
                >
                  <option value="">Selecione o cliente</option>
                  {lista.map((cliente) => (
                    <option key={cliente.id} value={cliente.id}>
                      {cliente.nome}
                    </option>
                  ))}
                </CampoSelecao>
              )}
            </EstadoLista>
          </section>

          <section className="secao" aria-labelledby="titulo-produtos">
            <h2 id="titulo-produtos" className="subtitulo">
              Produtos
            </h2>
            <EstadoLista
              recurso={produtos}
              vazio={
                <p>
                  Nenhum produto cadastrado. <Link to="/produtos">Cadastre o primeiro.</Link>
                </p>
              }
            >
              {(lista) => {
                const encontrados = lista.filter((produto) => produto.nome.toLocaleLowerCase('pt-BR').includes(termo))
                return (
                  <>
                    <Campo
                      rotulo="Buscar produto pelo nome"
                      type="search"
                      value={busca}
                      onChange={(evento) => setBusca(evento.target.value)}
                    />
                    {encontrados.length === 0 ? (
                      <p className="aviso">Nenhum produto com "{busca.trim()}". Tente outro nome.</p>
                    ) : (
                      <ul className="prateleira">
                        {encontrados.map((produto) => {
                          const noCupom = quantidadeNoCupom(produto.id)
                          return (
                            <li key={produto.id} className="prateleira-item">
                              <div className="prateleira-descricao">
                                <strong>{produto.nome}</strong>
                                <span className={produto.estoque === 0 ? 'texto-alerta' : 'texto-suave'}>
                                  {produto.estoque === 0 ? 'Sem estoque' : `${produto.estoque} em estoque`}
                                </span>
                                {produto.consignante && (
                                  <span className="texto-suave">Consignado de {produto.consignante.nome}</span>
                                )}
                              </div>
                              <span className="etiqueta">{formatarMoeda(produto.preco)}</span>
                              <button
                                type="button"
                                className="botao"
                                disabled={noCupom >= produto.estoque}
                                aria-label={`Adicionar ${produto.nome} ao cupom`}
                                onClick={() => definirQuantidade(produto.id, noCupom + 1)}
                              >
                                Adicionar
                              </button>
                            </li>
                          )
                        })}
                      </ul>
                    )}
                  </>
                )
              }}
            </EstadoLista>
          </section>
        </div>

        <aside className="cupom-area" aria-labelledby="titulo-cupom">
          <div className="cupom">
            <h2 id="titulo-cupom" className="subtitulo">
              Cupom
            </h2>

            {vendaRegistrada && (
              <p className="aviso aviso-sucesso" role="status">
                Venda registrada. Total: <strong>{formatarMoeda(vendaRegistrada.totalVenda)}</strong>
                {vendaRegistrada.itens.some((item) => item.produto.consignante) && (
                  <>
                    . Há repasse a pagar em <Link to="/repasses">Repasses</Link>.
                  </>
                )}
              </p>
            )}

            {linhas.length === 0 ? (
              <p className="texto-suave">Nenhum item no cupom. Adicione produtos da lista.</p>
            ) : (
              <ul className="cupom-itens">
                {linhas.map(({ produto, quantidade }) => (
                  <li key={produto.id} className="cupom-item">
                    <div className="cupom-linha">
                      <strong>{produto.nome}</strong>
                      <span className="cupom-valor">{formatarMoeda(produto.preco * quantidade)}</span>
                    </div>
                    <div className="cupom-linha">
                      <div className="quantidade">
                        <button
                          type="button"
                          className="botao botao-quadrado"
                          aria-label={`Diminuir quantidade de ${produto.nome}`}
                          disabled={quantidade <= 1}
                          onClick={() => definirQuantidade(produto.id, quantidade - 1)}
                        >
                          −
                        </button>
                        <span className="quantidade-valor" aria-label={`Quantidade de ${produto.nome}`}>
                          {quantidade}
                        </span>
                        <button
                          type="button"
                          className="botao botao-quadrado"
                          aria-label={`Aumentar quantidade de ${produto.nome}`}
                          disabled={quantidade >= produto.estoque}
                          onClick={() => definirQuantidade(produto.id, quantidade + 1)}
                        >
                          +
                        </button>
                      </div>
                      <button
                        type="button"
                        className="botao-texto"
                        aria-label={`Remover ${produto.nome} do cupom`}
                        onClick={() => definirQuantidade(produto.id, 0)}
                      >
                        Remover
                      </button>
                    </div>
                  </li>
                ))}
              </ul>
            )}

            <p className="cupom-total">
              <span>Total</span>
              <strong className="cupom-total-valor">{formatarMoeda(total)}</strong>
            </p>

            <AvisoErro mensagem={acao.erro} />

            <button
              type="button"
              className="botao botao-primario botao-largo"
              disabled={!clienteId || linhas.length === 0 || acao.pendente}
              onClick={registrar}
            >
              {acao.pendente ? 'Registrando…' : 'Registrar venda'}
            </button>
          </div>
        </aside>
      </div>
    </>
  )
}
