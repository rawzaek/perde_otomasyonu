import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
// Uygulamanın yazı tipi (Archivo)
import './yazitipi/archivo.css'
// Bütün sayfaların ortak stilleri (renkler, temalar, yerleşim)
import './index.css'
import App from './App.tsx'
import { kayitliTema, temaUygula } from './tema/temalar.ts'

// Kayıtlı tema ilk çizimden önce uygulanır, sayfa yanlış renkte yanıp sönmez.
temaUygula(kayitliTema())

// index.html'deki #root kutusuna uygulamayı çizer.
// StrictMode: geliştirmede olası hataları erken göstermek için bileşenleri iki kez çalıştırır.
createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <App />
  </StrictMode>,
)
