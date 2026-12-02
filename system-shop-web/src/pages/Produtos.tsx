import { useState } from 'react'
import { Link } from 'react-router-dom'
import {
  atualizarProduto,
  criarProduto,
  darEntradaEstoque,
  excluirProduto,
  listarClientes,
  listarProdutos,
} from '../api/recursos'
import type { DadosProduto, EstadoPeca, GeneroPeca, Produto } from '../api/tipos'
import { AvisoErro } from '../components/AvisoErro'
import { EstadoLista } from '../components/EstadoLista'
import { Campo, CampoSelecao, FormularioModal } from '../components/FormularioModal'
import { descreverPeca, estadosPeca, formatarMoeda, generosPeca } from '../formatadores'
import { useAcao, useDados } from '../hooks/useDados'

type ModalAberto = { tipo: 'cadastro'; produto?: Produto } | { tipo: 'entrada'; produto: Produto }

const ESTOQUE_BAIXO = 5

function lerProduto(dados: FormData): Omit<DadosProduto, 'estoque'> {
  const consignado = dados.get('origem') === 'CONSIGNADA'
  return {
    nome: String(dados.get('nome')).trim(),
    descricao: String(dados.get('descricao')).trim(),
    preco: Number(dados.get('preco')),
    tamanho: String(dados.get('tamanho')).trim() || null,
    marca: String(dados.get('marca')).trim() || null,
    genero: (dados.get('genero') as GeneroPeca) || null,
    estado: (dados.get('estado') as EstadoPeca) || null,
    origem: consignado ? 'CONSIGNADA' : 'PROPRIA',
    consignanteId: consignado ? Number(dados.get('consignanteId')) || null : null,
    valorRepasse: consignado ? Number(dados.get('valorRepasse')) : null,
  }
}

function CamposConsignacao({ produto, preco }: { produto?: Produto; preco: string }) {
  const clientes = useDados(listarClientes)

  return (
    <>
      <EstadoLista
        recurso={clientes}
        vazio={
          <p>
            Nenhum cliente cadastrado. Cadastre a dona da peça em <Link to="/clientes">Clientes</Link> antes de salvar
            um produto consignado.
          </p>
        }
      >
        {(lista) => (
          <CampoSelecao
            rotulo="Dona da peça"
            name="consignanteId"
            defaultValue={produto?.consignante?.id ?? ''}
            required
          >
            <option value="">Selecione a dona da peça</option>
            {lista.map((cliente) => (
              <option key={cliente.id} value={cliente.id}>
                {cliente.nome}
              </option>
            ))}
          </CampoSelecao>
        )}
      </EstadoLista>
      <Campo
        rotulo="Repasse (R$)"
        name="valorRepasse"
        type="number"
        min="0.01"
        max={preco || undefined}
        step="0.01"
        defaultValue={produto?.valorRepasse ?? undefined}
        required
      />
    </>
  )
}

function CamposProduto({ produto }: { produto?: Produto }) {
  const [consignado, setConsignado] = useState(Boolean(produto?.consignante))
  const [preco, setPreco] = useState(String(produto?.preco ?? ''))

  return (
    <>
      <Campo rotulo="Nome" name="nome" defaultValue={produto?.nome} required autoFocus />
      <Campo rotulo="Descrição" name="descricao" defaultValue={produto?.descricao} required />
      <Campo rotulo="Tamanho" name="tamanho" defaultValue={produto?.tamanho ?? ''} placeholder="Ex.: RN, 6-9m, 4, 27" />
      <Campo rotulo="Marca" name="marca" defaultValue={produto?.marca ?? ''} />
      <CampoSelecao rotulo="Gênero" name="genero" defaultValue={produto?.genero ?? ''}>
        <option value="">Não informado</option>
        {Object.entries(generosPeca).map(([valor, rotulo]) => (
          <option key={valor} value={valor}>
            {rotulo}
          </option>
        ))}
      </CampoSelecao>
      <CampoSelecao rotulo="Estado" name="estado" defaultValue={produto?.estado ?? ''}>
        <option value="">Não informado</option>
        {Object.entries(estadosPeca).map(([valor, rotulo]) => (
          <option key={valor} value={valor}>
            {rotulo}
          </option>
        ))}
      </CampoSelecao>
      <Campo
        rotulo="Preço (R$)"
        name="preco"
        type="number"
        min="0"
        step="0.01"
        value={preco}
        onChange={(evento) => setPreco(evento.target.value)}
        required
      />
      <CampoSelecao
        rotulo="Origem"
        name="origem"
        defaultValue={consignado ? 'CONSIGNADA' : 'PROPRIA'}
        onChange={(evento) => setConsignado(evento.target.value === 'CONSIGNADA')}
      >
        <option value="PROPRIA">Da loja</option>
        <option value="CONSIGNADA">Consignado</option>
      </CampoSelecao>
      {consignado && <CamposConsignacao produto={produto} preco={preco} />}
      {!produto && !consignado && (
        <Campo rotulo="Estoque inicial" name="estoque" type="number" min="0" step="1" required />
      )}
    </>
  )
}

function Estoque({ produto }: { produto: Produto }) {
  const quantidade = produto.estoque
  if (quantidade === 0) return <span className="selo selo-alerta">Zerado</span>
  if (quantidade <= ESTOQUE_BAIXO && !produto.consignante)
    return (
      <>
        <span className="selo">Baixo</span> {quantidade}
      </>
    )
  return quantidade
}

export function Produtos() {
  const produtos = useDados(listarProdutos)
  const acao = useAcao()
  const [modal, setModal] = useState<ModalAberto | null>(null)
  const fecharModal = () => setModal(null)

  function excluir(produto: Produto) {
    if (window.confirm(`Excluir o produto "${produto.nome}"? Essa ação não pode ser desfeita.`))
      acao.executar(() => excluirProduto(produto.id).then(produtos.recarregar))
  }

  return (
    <>
      <div className="cabecalho">
        <h1 className="titulo">Produtos</h1>
        <button type="button" className="botao botao-primario" onClick={() => setModal({ tipo: 'cadastro' })}>
          Novo produto
        </button>
      </div>

      <AvisoErro mensagem={acao.erro} />

      <EstadoLista recurso={produtos} vazio={<p>Nenhum produto cadastrado. Cadastre o primeiro.</p>}>
        {(itens) => (
          <div className="tabela-rolagem">
            <table className="tabela">
              <thead>
                <tr>
                  <th scope="col" className="numero">
                    Cód.
                  </th>
                  <th scope="col">Nome</th>
                  <th scope="col">Detalhes</th>
                  <th scope="col">Origem</th>
                  <th scope="col" className="numero">
                    Preço
                  </th>
                  <th scope="col" className="numero">
                    Estoque
                  </th>
                  <th scope="col">Ações</th>
                </tr>
              </thead>
              <tbody>
                {itens.map((produto) => (
                  <tr key={produto.id}>
                    <td className="numero">{produto.id}</td>
                    <th scope="row">{produto.nome}</th>
                    <td>
                      <div className="empilhado">
                        {produto.descricao}
                        <span className="texto-suave">{descreverPeca(produto)}</span>
                      </div>
                    </td>
                    <td>
                      {produto.consignante
                        ? `Consignado de ${produto.consignante.nome}, repasse ${formatarMoeda(produto.valorRepasse ?? 0)}`
                        : 'Da loja'}
                    </td>
                    <td className="numero">
                      <span className="etiqueta">{formatarMoeda(produto.preco)}</span>
                    </td>
                    <td className="numero">
                      <Estoque produto={produto} />
                    </td>
                    <td>
                      <div className="acoes">
                        {!produto.consignante && (
                          <button
                            type="button"
                            className="botao"
                            onClick={() => setModal({ tipo: 'entrada', produto })}
                          >
                            Entrada de estoque
                          </button>
                        )}
                        <button type="button" className="botao" onClick={() => setModal({ tipo: 'cadastro', produto })}>
                          Editar
                        </button>
                        <button type="button" className="botao botao-perigo" onClick={() => excluir(produto)}>
                          Excluir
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

      {modal?.tipo === 'cadastro' && (
        <FormularioModal
          titulo={modal.produto ? 'Editar produto' : 'Novo produto'}
          rotuloSalvar="Salvar produto"
          aoFechar={fecharModal}
          aoSalvar={(dados) => {
            const produto = lerProduto(dados)
            const estoque = produto.origem === 'CONSIGNADA' ? 1 : Number(dados.get('estoque'))
            return (
              modal.produto ? atualizarProduto(modal.produto.id, produto) : criarProduto({ ...produto, estoque })
            ).then(produtos.recarregar)
          }}
        >
          <CamposProduto produto={modal.produto} />
        </FormularioModal>
      )}

      {modal?.tipo === 'entrada' && (
        <FormularioModal
          titulo={`Entrada de estoque: ${modal.produto.nome}`}
          rotuloSalvar="Registrar entrada"
          aoFechar={fecharModal}
          aoSalvar={(dados) =>
            darEntradaEstoque(modal.produto.id, Number(dados.get('quantidade'))).then(produtos.recarregar)
          }
        >
          <p className="texto-suave">Estoque atual: {modal.produto.estoque}</p>
          <Campo rotulo="Quantidade a adicionar" name="quantidade" type="number" min="1" step="1" required autoFocus />
        </FormularioModal>
      )}
    </>
  )
}
