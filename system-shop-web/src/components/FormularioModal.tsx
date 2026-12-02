import { useEffect, useId, useRef } from 'react'
import type { InputHTMLAttributes, ReactNode, SelectHTMLAttributes, SyntheticEvent } from 'react'
import { useAcao } from '../hooks/useDados'
import { AvisoErro } from './AvisoErro'

type Props = {
  titulo: string
  rotuloSalvar: string
  aoFechar: () => void
  aoSalvar: (dados: FormData) => Promise<unknown>
  children: ReactNode
}

export function FormularioModal({ titulo, rotuloSalvar, aoFechar, aoSalvar, children }: Props) {
  const dialogo = useRef<HTMLDialogElement>(null)
  const idTitulo = useId()
  const acao = useAcao()

  useEffect(() => {
    if (!dialogo.current?.open) dialogo.current?.showModal()
  }, [])

  async function salvar(evento: SyntheticEvent<HTMLFormElement>) {
    evento.preventDefault()
    const dados = new FormData(evento.currentTarget)
    if (await acao.executar(() => aoSalvar(dados))) aoFechar()
  }

  return (
    <dialog ref={dialogo} className="modal" aria-labelledby={idTitulo} onClose={aoFechar}>
      <form onSubmit={salvar}>
        <h2 id={idTitulo} className="modal-titulo">
          {titulo}
        </h2>
        {children}
        <AvisoErro mensagem={acao.erro} />
        <div className="modal-acoes">
          <button type="button" className="botao" onClick={aoFechar}>
            Cancelar
          </button>
          <button type="submit" className="botao botao-primario" disabled={acao.pendente}>
            {acao.pendente ? 'Salvando…' : rotuloSalvar}
          </button>
        </div>
      </form>
    </dialog>
  )
}

export function Campo({ rotulo, ...atributos }: { rotulo: string } & InputHTMLAttributes<HTMLInputElement>) {
  const id = useId()
  return (
    <div className="campo">
      <label htmlFor={id}>{rotulo}</label>
      <input id={id} {...atributos} />
    </div>
  )
}

export function CampoSelecao({ rotulo, ...atributos }: { rotulo: string } & SelectHTMLAttributes<HTMLSelectElement>) {
  const id = useId()
  return (
    <div className="campo">
      <label htmlFor={id}>{rotulo}</label>
      <select id={id} {...atributos} />
    </div>
  )
}
