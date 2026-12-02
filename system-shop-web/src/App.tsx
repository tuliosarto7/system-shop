import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom'
import { RotaProtegida } from './auth/RotaProtegida'
import { Caixa } from './pages/Caixa'
import { Clientes } from './pages/Clientes'
import { Login } from './pages/Login'
import { NovaVenda } from './pages/NovaVenda'
import { Produtos } from './pages/Produtos'
import { Repasses } from './pages/Repasses'
import { Trocas } from './pages/Trocas'
import { Vendas } from './pages/Vendas'

export default function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/login" element={<Login />} />
        <Route element={<RotaProtegida />}>
          <Route path="/vendas/nova" element={<NovaVenda />} />
          <Route path="/vendas" element={<Vendas />} />
          <Route path="/caixa" element={<Caixa />} />
          <Route path="/trocas" element={<Trocas />} />
          <Route path="/repasses" element={<Repasses />} />
          <Route path="/produtos" element={<Produtos />} />
          <Route path="/clientes" element={<Clientes />} />
        </Route>
        <Route path="*" element={<Navigate to="/vendas/nova" replace />} />
      </Routes>
    </BrowserRouter>
  )
}
