import { useState } from 'react'
import { Link } from 'react-router-dom'
import { criarVenda, listarClientes, listarCreditos, listarProdutos } from '../api/recursos'
import type { FormaPagamento, Venda } from '../api/tipos'
import { AvisoErro } from '../components/AvisoErro'
import { EstadoLista } from '../components/EstadoLista'
import { Campo, CampoSelecao } from '../components/FormularioModal'
import { descreverPeca, formasPagamento, formatarMoeda } from '../formatadores'
import { useAcao, useDados } from '../hooks/useDados'

const arredondarCentavos = (valor: number) => Math.round(valor * 100) / 100

export function NovaVenda() {
  const clientes = useDados(listarClientes)
  const produtos = useDados(listarProdutos)
  const creditos = useDados(listarCreditos)
  const [clienteId, setClienteId] = useState('')
  const [usarCredito, setUsarCredito] = useState(true)
  const [formaPagamento, setFormaPagamento] = useState<FormaPagamento | ''>('')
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
  const saldoCredito = arredondarCentavos(
    (creditos.dados ?? [])
      .filter((credito) => String(credito.cliente.id) === clienteId && !credito.vencido)
      .reduce((soma, credito) => soma + credito.saldo, 0),
  )
  const creditoUsado = usarCredito ? Math.min(saldoCredito, total) : 0
  const aPagar = arredondarCentavos(total - creditoUsado)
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
        creditoUsado,
        formaPagamento: formaPagamento || null,
        itens: linhas.map(({ produto, quantidade }) => ({
          produtoId: produto.id,
          quantidade,
          preco_unitario: produto.preco,
        })),
      })
      setQuantidades(new Map())
      setClienteId('')
      setFormaPagamento('')
      setUsarCredito(true)
      setVendaRegistrada(venda)
    })
    produtos.recarregar()
    creditos.recarregar()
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
                const encontrados = lista
                  .filter((produto) =>
                    [produto.nome, produto.id, produto.marca, produto.tamanho]
                      .join(' ')
                      .toLocaleLowerCase('pt-BR')
                      .includes(termo),
                  )
                  .toSorted((a, b) => Number(String(b.id) === termo) - Number(String(a.id) === termo))
                return (
                  <>
                    <Campo
                      rotulo="Buscar por nome, código, marca ou tamanho"
                      type="search"
                      value={busca}
                      onChange={(evento) => setBusca(evento.target.value)}
                    />
                    {encontrados.length === 0 ? (
                      <p className="aviso">Nenhum produto com "{busca.trim()}". Tente outra busca.</p>
                    ) : (
                      <ul className="prateleira">
                        {encontrados.map((produto) => {
                          const noCupom = quantidadeNoCupom(produto.id)
                          return (
                            <li key={produto.id} className="prateleira-item">
                              <div className="prateleira-descricao">
                                <strong>{produto.nome}</strong>
                                <span className="texto-suave">
                                  {[`Cód. ${produto.id}`, descreverPeca(produto)].filter(Boolean).join(', ')}
                                </span>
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
                {vendaRegistrada.creditoUsado > 0 &&
                  `, com ${formatarMoeda(vendaRegistrada.creditoUsado)} em crédito de troca`}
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

            {saldoCredito > 0 && (
              <div className="cupom-credito">
                <label className="cupom-opcao">
                  <input
                    type="checkbox"
                    checked={usarCredito}
                    onChange={(evento) => setUsarCredito(evento.target.checked)}
                  />
                  Usar crédito de troca (saldo de {formatarMoeda(saldoCredito)})
                </label>
                {creditoUsado > 0 && (
                  <>
                    <p className="cupom-linha">
                      <span>Subtotal</span>
                      <span className="cupom-valor">{formatarMoeda(total)}</span>
                    </p>
                    <p className="cupom-linha">
                      <span>Crédito de troca</span>
                      <span className="cupom-valor">−{formatarMoeda(creditoUsado)}</span>
                    </p>
                  </>
                )}
              </div>
            )}

            <p className="cupom-total">
              <span>{creditoUsado > 0 ? 'A pagar' : 'Total'}</span>
              <strong className="cupom-total-valor">{formatarMoeda(aPagar)}</strong>
            </p>

            {aPagar > 0 && (
              <CampoSelecao
                rotulo="Forma de pagamento"
                value={formaPagamento}
                onChange={(evento) => setFormaPagamento(evento.target.value as FormaPagamento | '')}
              >
                <option value="">Selecione</option>
                {Object.entries(formasPagamento).map(([valor, rotulo]) => (
                  <option key={valor} value={valor}>
                    {rotulo}
                  </option>
                ))}
              </CampoSelecao>
            )}

            <AvisoErro mensagem={acao.erro} />
            <AvisoErro mensagem={creditos.erro && `Não foi possível consultar o crédito de troca: ${creditos.erro}`} />

            <button
              type="button"
              className="botao botao-primario botao-largo"
              disabled={!clienteId || linhas.length === 0 || (aPagar > 0 && !formaPagamento) || acao.pendente}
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
