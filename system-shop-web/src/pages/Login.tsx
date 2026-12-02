import type { SyntheticEvent } from 'react'
import { Navigate } from 'react-router-dom'
import { entrar } from '../api/recursos'
import { definirToken, obterAvisoDaSessao, useToken } from '../auth/sessao'
import { AvisoErro } from '../components/AvisoErro'
import { Campo } from '../components/FormularioModal'
import { Marca } from '../components/Marca'
import { useAcao } from '../hooks/useDados'

export function Login() {
  const token = useToken()
  const acao = useAcao()

  if (token) return <Navigate to="/vendas/nova" replace />

  function enviar(evento: SyntheticEvent<HTMLFormElement>) {
    evento.preventDefault()
    const dados = new FormData(evento.currentTarget)
    acao.executar(async () => {
      const resposta = await entrar(String(dados.get('email')), String(dados.get('senha')))
      definirToken(resposta.token)
    })
  }

  return (
    <div className="casca">
      <header className="lateral">
        <Marca />
      </header>
      <main className="conteudo">
        <form className="login" onSubmit={enviar}>
          <h1 className="titulo">Entrar</h1>
          <Campo rotulo="E-mail" name="email" type="email" autoComplete="username" required autoFocus />
          <Campo rotulo="Senha" name="senha" type="password" autoComplete="current-password" required />
          <AvisoErro mensagem={acao.erro ?? obterAvisoDaSessao()} />
          <button type="submit" className="botao botao-primario" disabled={acao.pendente}>
            {acao.pendente ? 'Entrando…' : 'Entrar'}
          </button>
        </form>
      </main>
    </div>
  )
}
