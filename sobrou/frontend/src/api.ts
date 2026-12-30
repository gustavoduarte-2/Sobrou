/** Todas as chamadas ao Java passam por aqui. */
export async function api<T = void>(caminho: string, metodo = 'GET', corpo?: unknown): Promise<T> {
  let resposta: Response
  try {
    resposta = await fetch(`/api${caminho}`, {
      method: metodo,
      headers: { 'X-Sobrou': '1', ...(corpo === undefined ? {} : { 'Content-Type': 'application/json' }) },
      body: corpo === undefined ? undefined : JSON.stringify(corpo),
    })
  } catch {
    throw new Error('Sem resposta do servidor. O Java está rodando?')
  }
  const texto = await resposta.text()
  if (!resposta.ok) {
    let mensagem = 'Algo deu errado. Tente de novo.'
    try { mensagem = JSON.parse(texto).erro ?? mensagem } catch { /* resposta sem JSON */ }
    throw new Error(mensagem)
  }
  return (texto ? JSON.parse(texto) : undefined) as T
}
