import { useState } from 'react'
import { Link } from 'react-router-dom'
import { excluirCredito, lancarCredito, listarClientes, listarCreditos } from '../api/recursos'
import type { Credito } from '../api/tipos'
import { AvisoErro } from '../components/AvisoErro'
import { EstadoLista } from '../components/EstadoLista'
import { Campo, CampoSelecao, FormularioModal } from '../components/FormularioModal'
import { formatarData, formatarDataHora, formatarMoeda } from '../formatadores'
import { useAcao, useDados } from '../hooks/useDados'

export function Trocas() {
  const creditos = useDados(listarCreditos)
  const clientes = useDados(listarClientes)
  const acao = useAcao()
  const [modalAberto, setModalAberto] = useState(false)

  function excluir(credito: Credito) {
    const descricao = `crédito de ${formatarMoeda(credito.valor)} de ${credito.cliente.nome}`
    if (window.confirm(`Excluir o ${descricao}? Essa ação não pode ser desfeita.`))
      acao.executar(() => excluirCredito(credito.id).then(creditos.recarregar))
  }

  function salvar(dados: FormData) {
    return lancarCredito({
      clienteId: Number(dados.get('clienteId')),
      valor: Number(dados.get('valor')),
      observacao: String(dados.get('observacao')).trim(),
    }).then(creditos.recarregar)
  }

  return (
    <>
      <div className="cabecalho">
        <h1 className="titulo">Trocas</h1>
        <button type="button" className="botao botao-primario" onClick={() => setModalAberto(true)}>
          Registrar troca
        </button>
      </div>

      <AvisoErro mensagem={acao.erro} />

      <EstadoLista
        recurso={creditos}
        vazio={<p>Nenhuma troca registrada. Quando uma cliente entregar peças, registre o crédito dela aqui.</p>}
      >
        {(itens) => (
          <div className="tabela-rolagem">
            <table className="tabela">
              <thead>
                <tr>
                  <th scope="col">Cliente</th>
                  <th scope="col">Peças entregues</th>
                  <th scope="col">Registrada em</th>
                  <th scope="col" className="numero">
                    Crédito
                  </th>
                  <th scope="col" className="numero">
                    Saldo
                  </th>
                  <th scope="col">Validade</th>
                  <th scope="col">Ações</th>
                </tr>
              </thead>
              <tbody>
                {itens.map((credito) => (
                  <tr key={credito.id}>
                    <th scope="row">{credito.cliente.nome}</th>
                    <td>{credito.observacao}</td>
                    <td>{formatarDataHora(credito.criadoEm)}</td>
                    <td className="numero">{formatarMoeda(credito.valor)}</td>
                    <td className="numero">
                      <span className="etiqueta">{formatarMoeda(credito.saldo)}</span>
                    </td>
                    <td>
                      {credito.vencido ? (
                        <span className="selo selo-alerta">Venceu em {formatarData(credito.venceEm)}</span>
                      ) : (
                        `Vale até ${formatarData(credito.venceEm)}`
                      )}
                    </td>
                    <td>
                      <div className="acoes">
                        <button
                          type="button"
                          className="botao botao-perigo"
                          disabled={credito.usado}
                          title={credito.usado ? 'Crédito já usado em uma venda' : undefined}
                          onClick={() => excluir(credito)}
                        >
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

      {modalAberto && (
        <FormularioModal
          titulo="Registrar troca"
          rotuloSalvar="Lançar crédito"
          aoFechar={() => setModalAberto(false)}
          aoSalvar={salvar}
        >
          <EstadoLista
            recurso={clientes}
            vazio={
              <p>
                Nenhum cliente cadastrado. <Link to="/clientes">Cadastre o primeiro.</Link>
              </p>
            }
          >
            {(lista) => (
              <>
                <CampoSelecao rotulo="Quem entregou as peças" name="clienteId" defaultValue="" required autoFocus>
                  <option value="" disabled>
                    Selecione o cliente
                  </option>
                  {lista.map((cliente) => (
                    <option key={cliente.id} value={cliente.id}>
                      {cliente.nome}
                    </option>
                  ))}
                </CampoSelecao>
                <Campo rotulo="Valor do crédito (R$)" name="valor" type="number" min="0.01" step="0.01" required />
                <Campo rotulo="Peças entregues" name="observacao" placeholder="Ex.: 3 bodies e 1 macacão" required />
                <p className="texto-suave">O crédito vale por 90 dias e só pode ser usado em compras na loja.</p>
              </>
            )}
          </EstadoLista>
        </FormularioModal>
      )}
    </>
  )
}
