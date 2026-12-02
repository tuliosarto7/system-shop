import { useCallback, useState } from 'react'
import { buscarResumoCaixa } from '../api/recursos'
import type { FormaPagamento } from '../api/tipos'
import { AvisoErro } from '../components/AvisoErro'
import { Campo } from '../components/FormularioModal'
import { formasPagamento, formatarMoeda, hojeIso } from '../formatadores'
import { useDados } from '../hooks/useDados'

export function Caixa() {
  const [data, setData] = useState(hojeIso)

  return (
    <>
      <div className="cabecalho">
        <h1 className="titulo">Caixa</h1>
        <Campo
          rotulo="Dia"
          type="date"
          value={data}
          max={hojeIso()}
          onChange={(evento) => evento.target.value && setData(evento.target.value)}
        />
      </div>

      <ResumoDoDia key={data} data={data} />
    </>
  )
}

function ResumoDoDia({ data }: { data: string }) {
  const { dados, erro } = useDados(useCallback(() => buscarResumoCaixa(data), [data]))

  return (
    <>
      <AvisoErro mensagem={erro} />

      {!dados && !erro && (
        <p className="aviso" role="status">
          Carregando…
        </p>
      )}

      {dados && (
        <>
          <section className="secao" aria-labelledby="titulo-recebido">
            <h2 id="titulo-recebido" className="subtitulo">
              {dados.quantidadeVendas === 1 ? '1 venda no dia' : `${dados.quantidadeVendas} vendas no dia`}
            </h2>
            <div className="tabela-rolagem">
              <table className="tabela">
                <thead>
                  <tr>
                    <th scope="col">Como foi pago</th>
                    <th scope="col" className="numero">
                      Valor
                    </th>
                  </tr>
                </thead>
                <tbody>
                  {(Object.keys(formasPagamento) as FormaPagamento[]).map((forma) => (
                    <tr key={forma}>
                      <th scope="row">{formasPagamento[forma]}</th>
                      <td className="numero">{formatarMoeda(dados.recebidoPorForma[forma])}</td>
                    </tr>
                  ))}
                  <tr>
                    <th scope="row">Crédito de troca</th>
                    <td className="numero">{formatarMoeda(dados.creditoTrocaUsado)}</td>
                  </tr>
                  <tr>
                    <th scope="row">Total vendido</th>
                    <td className="numero">
                      <span className="etiqueta etiqueta-destaque">{formatarMoeda(dados.totalVendido)}</span>
                    </td>
                  </tr>
                </tbody>
              </table>
            </div>
          </section>

          <section className="secao" aria-labelledby="titulo-movimentos">
            <h2 id="titulo-movimentos" className="subtitulo">
              Outros movimentos do dia
            </h2>
            <div className="tabela-rolagem">
              <table className="tabela">
                <thead>
                  <tr>
                    <th scope="col">Movimento</th>
                    <th scope="col" className="numero">
                      Quantidade
                    </th>
                    <th scope="col" className="numero">
                      Valor
                    </th>
                  </tr>
                </thead>
                <tbody>
                  <tr>
                    <th scope="row">Trocas lançadas (crédito concedido)</th>
                    <td className="numero">{dados.quantidadeTrocas}</td>
                    <td className="numero">{formatarMoeda(dados.creditoConcedido)}</td>
                  </tr>
                  <tr>
                    <th scope="row">Repasses pagos a consignantes</th>
                    <td className="numero">{dados.quantidadeRepassesPagos}</td>
                    <td className="numero">{formatarMoeda(dados.repassesPagos)}</td>
                  </tr>
                </tbody>
              </table>
            </div>
            <p className="texto-suave">
              Os repasses não são descontados dos valores recebidos acima. Vendas canceladas não entram no resumo.
            </p>
          </section>
        </>
      )}
    </>
  )
}
