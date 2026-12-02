import { useState } from 'react'
import { atualizarCliente, criarCliente, excluirCliente, listarClientes } from '../api/recursos'
import type { Cliente } from '../api/tipos'
import { AvisoErro } from '../components/AvisoErro'
import { EstadoLista } from '../components/EstadoLista'
import { Campo, FormularioModal } from '../components/FormularioModal'
import { formatarData, hojeIso } from '../formatadores'
import { useAcao, useDados } from '../hooks/useDados'

export function Clientes() {
  const clientes = useDados(listarClientes)
  const acao = useAcao()
  const [modal, setModal] = useState<{ cliente?: Cliente } | null>(null)

  function excluir(cliente: Cliente) {
    if (window.confirm(`Excluir o cliente "${cliente.nome}"? Essa ação não pode ser desfeita.`))
      acao.executar(() => excluirCliente(cliente.id).then(clientes.recarregar))
  }

  function salvar(dados: FormData) {
    const atual = modal?.cliente
    const cliente = {
      nome: String(dados.get('nome')).trim(),
      telefone: String(dados.get('telefone')).trim(),
      email: String(dados.get('email')).trim(),
      data_cadastro: atual ? atual.data_cadastro : hojeIso(),
    }
    return (atual ? atualizarCliente(atual.id, cliente) : criarCliente(cliente)).then(clientes.recarregar)
  }

  return (
    <>
      <div className="cabecalho">
        <h1 className="titulo">Clientes</h1>
        <button type="button" className="botao botao-primario" onClick={() => setModal({})}>
          Novo cliente
        </button>
      </div>

      <AvisoErro mensagem={acao.erro} />

      <EstadoLista recurso={clientes} vazio={<p>Nenhum cliente cadastrado. Cadastre o primeiro.</p>}>
        {(itens) => (
          <div className="tabela-rolagem">
            <table className="tabela">
              <thead>
                <tr>
                  <th scope="col">Nome</th>
                  <th scope="col">Telefone</th>
                  <th scope="col">E-mail</th>
                  <th scope="col">Data de cadastro</th>
                  <th scope="col">Ações</th>
                </tr>
              </thead>
              <tbody>
                {itens.map((cliente) => (
                  <tr key={cliente.id}>
                    <th scope="row">{cliente.nome}</th>
                    <td>{cliente.telefone}</td>
                    <td>{cliente.email}</td>
                    <td>{formatarData(cliente.data_cadastro)}</td>
                    <td>
                      <div className="acoes">
                        <button type="button" className="botao" onClick={() => setModal({ cliente })}>
                          Editar
                        </button>
                        <button type="button" className="botao botao-perigo" onClick={() => excluir(cliente)}>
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

      {modal && (
        <FormularioModal
          titulo={modal.cliente ? 'Editar cliente' : 'Novo cliente'}
          rotuloSalvar="Salvar cliente"
          aoFechar={() => setModal(null)}
          aoSalvar={salvar}
        >
          <Campo rotulo="Nome" name="nome" defaultValue={modal.cliente?.nome} required autoFocus />
          <Campo rotulo="Telefone" name="telefone" type="tel" defaultValue={modal.cliente?.telefone} required />
          <Campo rotulo="E-mail" name="email" type="email" defaultValue={modal.cliente?.email} required />
        </FormularioModal>
      )}
    </>
  )
}
