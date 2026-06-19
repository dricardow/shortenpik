import { useState, type FormEvent } from 'react'

interface ShortUrlResponse {
  shortCode: string
  originalUrl: string
  shortUrl: string
  createdAt: string
  clicks: number
}

function App() {
  const [url, setUrl] = useState('')
  const [loading, setLoading] = useState(false)
  const [result, setResult] = useState<ShortUrlResponse | null>(null)
  const [error, setError] = useState('')
  const [copied, setCopied] = useState(false)

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault()
    setError('')
    setResult(null)

    if (!url.trim()) {
      setError('Ingresa una URL')
      return
    }

    setLoading(true)
    try {
      const res = await fetch('/shorten', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ url: url.trim() }),
      })

      if (!res.ok) {
        const err = await res.json().catch(() => null)
        throw new Error(err?.message ?? 'Error al acortar la URL')
      }

      const data: ShortUrlResponse = await res.json()
      setResult(data)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Error de conexión')
    } finally {
      setLoading(false)
    }
  }

  const handleCopy = async () => {
    if (!result) return
    try {
      await navigator.clipboard.writeText(result.shortUrl)
      setCopied(true)
      setTimeout(() => setCopied(false), 2000)
    } catch {
      setError('No se pudo copiar al portapapeles')
    }
  }

  return (
    <div className="container">
      <header className="header">
        <h1 className="title">shortenpik</h1>
        <p className="subtitle">Acorta URLs al instante</p>
      </header>

      <form className="form" onSubmit={handleSubmit}>
        <input
          className="input"
          type="url"
          placeholder="https://ejemplo.com/muy/larga/que-quiero-acortar"
          value={url}
          onChange={(e) => setUrl(e.target.value)}
          disabled={loading}
        />
        <button className="button" type="submit" disabled={loading}>
          {loading ? 'Acortando...' : 'Shorten'}
        </button>
      </form>

      {error && (
        <div className="error">
          <span>{error}</span>
        </div>
      )}

      {result && (
        <div className="result">
          <p className="result-label">URL acortada</p>
          <div className="result-row">
            <span className="result-url">{result.shortUrl}</span>
            <button className="copy-button" onClick={handleCopy}>
              {copied ? 'Copiado' : 'Copiar'}
            </button>
          </div>
          <p className="result-meta">
            {result.clicks} clics · Creada el{' '}
            {new Date(result.createdAt).toLocaleDateString()}
          </p>
        </div>
      )}
    </div>
  )
}

export default App
