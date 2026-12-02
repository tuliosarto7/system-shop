import type { ReactNode } from 'react'
import type { Dados } from '../hooks/useDados'

type Props<T> = {
  recurso: Dados<T[]>
  vazio: ReactNode
  children: (itens: T[]) => ReactNode
}

export function EstadoLista<T>({ recurso, vazio, children }: Props<T>) {
  const { dados, erro, recarregar } = recurso

  if (erro)
    return (
      <div className="aviso aviso-erro" role="alert">
        <p>{erro}</p>
        <button type="button" className="botao" onClick={recarregar}>
          Tentar novamente
        </button>
      </div>
    )
  if (!dados)
    return (
      <p className="aviso" role="status">
        Carregando…
      </p>
    )
  if (dados.length === 0) return <div className="aviso">{vazio}</div>
  return children(dados)
}
