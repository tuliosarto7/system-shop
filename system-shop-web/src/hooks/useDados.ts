import { useCallback, useEffect, useState } from 'react'
import { mensagemDeErro } from '../api/http'

export type Dados<T> = {
  dados: T | null
  erro: string | null
  recarregar: () => void
}

export function useDados<T>(buscar: () => Promise<T>): Dados<T> {
  const [estado, setEstado] = useState<Omit<Dados<T>, 'recarregar'>>({ dados: null, erro: null })
  const [versao, setVersao] = useState(0)

  useEffect(() => {
    let ativo = true
    buscar().then(
      (dados) => ativo && setEstado({ dados, erro: null }),
      (motivo: unknown) => ativo && setEstado((atual) => ({ ...atual, erro: mensagemDeErro(motivo) })),
    )
    return () => {
      ativo = false
    }
  }, [buscar, versao])

  const recarregar = useCallback(() => {
    setEstado((atual) => ({ ...atual, erro: null }))
    setVersao((atual) => atual + 1)
  }, [])

  return { ...estado, recarregar }
}

export function useAcao() {
  const [erro, setErro] = useState<string | null>(null)
  const [pendente, setPendente] = useState(false)

  async function executar(acao: () => Promise<unknown>) {
    if (pendente) return false
    setPendente(true)
    setErro(null)
    try {
      await acao()
      return true
    } catch (motivo) {
      setErro(mensagemDeErro(motivo))
      return false
    } finally {
      setPendente(false)
    }
  }

  return { erro, pendente, executar }
}
