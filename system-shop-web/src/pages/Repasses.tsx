import { desfazerPagamentoRepasse, listarRepasses, pagarRepasse } from '../api/recursos'
import type { Repasse } from '../api/tipos'
import { AvisoErro } from '../components/AvisoErro'
import { EstadoLista } from '../components/EstadoLista'
import { formatarDataHora, formatarMoeda } from '../formatadores'
import { useAcao, useDados } from '../hooks/useDados'

export function Repasses() {
  const repasses = useDados(listarRepasses)
  const acao = useAcao()

  const totalPendente = (repasses.dados ?? [])
    .filter((repasse) => repasse.status === 'PENDENTE')
    .reduce((soma, repasse) => soma + repasse.valor, 0)

  function alternarPagamento(repasse: Repasse) {
    const pendente = repasse.status === 'PENDENTE'
    const descricao = `repasse de ${formatarMoeda(repasse.valor)} para ${repasse.consignante.nome}`
    const pergunta = pendente
      ? `Marcar como pago o ${descricao}?`
      : `Desfazer o pagamento do ${descricao}? Ele volta a ficar pendente.`
    if (window.confirm(pergunta))
      acao.executar(() => (pendente ? pagarRepasse : desfazerPagamentoRepasse)(repasse.id).then(repasses.recarregar))
  }

  return (
    <>
      <div className="cabecalho">
        <h1 className="titulo">Repasses</h1>
        {repasses.dados && repasses.dados.length > 0 && (
          <p className="total-pendente">
            Total pendente <strong className="etiqueta etiqueta-destaque">{formatarMoeda(totalPendente)}</strong>
          </p>
        )}
      </div>

      <AvisoErro mensagem={acao.erro} />

      <EstadoLista
        recurso={repasses}
        vazio={<p>Nenhum repasse ainda. Eles aparecem aqui quando uma peça consignada é vendida.</p>}
      >
        {(itens) => (
          <div className="tabela-rolagem">
            <table className="tabela">
              <thead>
                <tr>
                  <th scope="col">Dona da peça</th>
                  <th scope="col">Peça</th>
                  <th scope="col">Venda</th>
                  <th scope="col" className="numero">
                    Repasse
                  </th>
                  <th scope="col">Situação</th>
                  <th scope="col">Ações</th>
                </tr>
              </thead>
              <tbody>
                {itens.map((repasse) => (
                  <tr key={repasse.id}>
                    <th scope="row">
                      <div className="empilhado">
                        {repasse.consignante.nome}
                        <span className="texto-suave">{repasse.consignante.telefone}</span>
                      </div>
                    </th>
                    <td>{repasse.produtoNome}</td>
                    <td>
                      <div className="empilhado">
                        Nº {repasse.vendaId}
                        <span className="texto-suave">{formatarDataHora(repasse.vendidoEm)}</span>
                      </div>
                    </td>
                    <td className="numero">{formatarMoeda(repasse.valor)}</td>
                    <td>
                      {repasse.pagoEm ? (
                        `Pago em ${formatarDataHora(repasse.pagoEm)}`
                      ) : (
                        <span className="selo">Pendente</span>
                      )}
                    </td>
                    <td>
                      <div className="acoes">
                        <button type="button" className="botao" onClick={() => alternarPagamento(repasse)}>
                          {repasse.status === 'PENDENTE' ? 'Marcar como pago' : 'Desfazer pagamento'}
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
