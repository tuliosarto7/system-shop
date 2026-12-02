import { Navigate } from 'react-router-dom'
import { Layout } from '../components/Layout'
import { useToken } from './sessao'

export function RotaProtegida() {
  return useToken() ? <Layout /> : <Navigate to="/login" replace />
}
