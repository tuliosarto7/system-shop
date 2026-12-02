import { useState } from 'react'
import {
  atualizarProduto,
  criarProduto,
  darEntradaEstoque,
  excluirProduto,
  listarProdutos,
} from '../api/recursos'
import type { DadosProduto, Produto } from '../api/tipos'
import { AvisoErro } from '../components/AvisoErro'
import { EstadoLista } from '../components/EstadoLista'
import { Campo, FormularioModal } from '../components/FormularioModal'
import { formatarMoeda } from '../formatadores'
import { useAcao, useDados } from '../hooks/useDados'

type ModalAberto = { tipo: 'cadastro'; produto?: Produto } | { tipo: 'entrada'; produto: Produto }

const ESTOQUE_BAIXO = 5

function lerProduto(dados: FormData): DadosProduto {
  return {
    nome: String(dados.get('nome')).trim(),
    descricao: String(dados.get('descricao')).trim(),
    preco: Number(dados.get('preco')),
    estoque: Number(dados.get('estoque')),
  }
}

function Estoque({ quantidade }: { quantidade: number }) {
  if (quantidade === 0) return <span className="selo selo-alerta">Zerado</span>
  if (quantidade <= ESTOQUE_BAIXO)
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
                  <th scope="col">Nome</th>
                  <th scope="col">Descrição</th>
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
                    <th scope="row">{produto.nome}</th>
                    <td>{produto.descricao}</td>
                    <td className="numero">
                      <span className="etiqueta">{formatarMoeda(produto.preco)}</span>
                    </td>
                    <td className="numero">
                      <Estoque quantidade={produto.estoque} />
                    </td>
                    <td>
                      <div className="acoes">
                        <button type="button" className="botao" onClick={() => setModal({ tipo: 'entrada', produto })}>
                          Entrada de estoque
                        </button>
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
          aoSalvar={(dados) =>
            (modal.produto
              ? atualizarProduto(modal.produto.id, lerProduto(dados))
              : criarProduto(lerProduto(dados))
            ).then(produtos.recarregar)
          }
        >
          <Campo rotulo="Nome" name="nome" defaultValue={modal.produto?.nome} required autoFocus />
          <Campo rotulo="Descrição" name="descricao" defaultValue={modal.produto?.descricao} required />
          <Campo
            rotulo="Preço (R$)"
            name="preco"
            type="number"
            min="0"
            step="0.01"
            defaultValue={modal.produto?.preco}
            required
          />
          <Campo
            rotulo={modal.produto ? 'Estoque' : 'Estoque inicial'}
            name="estoque"
            type="number"
            min="0"
            step="1"
            defaultValue={modal.produto?.estoque}
            required
          />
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
