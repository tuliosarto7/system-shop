import { definirToken, obterToken } from '../auth/sessao'

export class ErroApi extends Error {
  status: number

  constructor(status: number, mensagem: string) {
    super(mensagem)
    this.status = status
  }
}

export function mensagemDeErro(motivo: unknown) {
  return motivo instanceof Error ? motivo.message : 'Algo falhou de forma inesperada. Tente novamente.'
}

function extrairMensagem(corpo: string) {
  try {
    const { message } = JSON.parse(corpo)
    return typeof message === 'string' && message ? message : null
  } catch {
    return null
  }
}

export async function requisitar<T>(metodo: string, caminho: string, corpo?: unknown): Promise<T> {
  const token = obterToken()
  let resposta: Response
  try {
    resposta = await fetch(`/api${caminho}`, {
      method: metodo,
      headers: {
        ...(corpo !== undefined && { 'Content-Type': 'application/json' }),
        ...(token && { Authorization: `Bearer ${token}` }),
      },
      body: corpo === undefined ? undefined : JSON.stringify(corpo),
    })
  } catch {
    throw new ErroApi(0, 'Não foi possível conectar ao servidor. Verifique sua conexão e tente novamente.')
  }

  const texto = await resposta.text()
  if (resposta.ok) return (texto ? JSON.parse(texto) : undefined) as T

  if (token && (resposta.status === 401 || resposta.status === 403)) {
    const mensagem = 'Sua sessão expirou. Entre novamente.'
    definirToken(null, mensagem)
    throw new ErroApi(resposta.status, mensagem)
  }
  throw new ErroApi(
    resposta.status,
    extrairMensagem(texto) ?? `O servidor respondeu com erro ${resposta.status}. Tente novamente em instantes.`,
  )
}
