import { NavLink, Outlet } from 'react-router-dom'
import { definirToken } from '../auth/sessao'
import { Marca } from './Marca'

const destinos = [
  { para: '/vendas/nova', rotulo: 'Nova venda' },
  { para: '/vendas', rotulo: 'Vendas' },
  { para: '/caixa', rotulo: 'Caixa' },
  { para: '/trocas', rotulo: 'Trocas' },
  { para: '/repasses', rotulo: 'Repasses' },
  { para: '/produtos', rotulo: 'Produtos' },
  { para: '/clientes', rotulo: 'Clientes' },
]

export function Layout() {
  return (
    <div className="casca">
      <header className="lateral">
        <Marca />
        <nav className="navegacao" aria-label="Principal">
          {destinos.map(({ para, rotulo }) => (
            <NavLink key={para} to={para} end className="navegacao-link">
              {rotulo}
            </NavLink>
          ))}
        </nav>
        <button type="button" className="navegacao-link navegacao-sair" onClick={() => definirToken(null)}>
          Sair
        </button>
      </header>
      <main className="conteudo">
        <Outlet />
      </main>
    </div>
  )
}
