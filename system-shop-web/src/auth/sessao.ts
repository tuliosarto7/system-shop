import { useSyncExternalStore } from 'react'

const CHAVE_TOKEN = 'system-shop.token'
const ouvintes = new Set<() => void>()
let aviso: string | null = null

export function obterToken() {
  return localStorage.getItem(CHAVE_TOKEN)
}

export function obterAvisoDaSessao() {
  return aviso
}

export function definirToken(token: string | null, motivo: string | null = null) {
  if (token) localStorage.setItem(CHAVE_TOKEN, token)
  else localStorage.removeItem(CHAVE_TOKEN)
  aviso = motivo
  ouvintes.forEach((ouvinte) => ouvinte())
}

function assinar(ouvinte: () => void) {
  ouvintes.add(ouvinte)
  return () => {
    ouvintes.delete(ouvinte)
  }
}

export function useToken() {
  return useSyncExternalStore(assinar, obterToken)
}
