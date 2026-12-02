export function AvisoErro({ mensagem }: { mensagem: string | null }) {
  if (!mensagem) return null
  return (
    <p className="aviso aviso-erro" role="alert">
      {mensagem}
    </p>
  )
}
