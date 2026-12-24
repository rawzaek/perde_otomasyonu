import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'
import { VitePWA } from 'vite-plugin-pwa'

// Vite ayarları: React eklentisi, PWA (telefona uygulama gibi kurulabilme) ve geliştirme sunucusu
export default defineConfig({
  plugins: [
    react(),
    // PWA: uygulama telefonda ana ekrana eklenebilir, dosyalar önbelleğe alınır
    VitePWA({
      // Yeni sürüm yayınlanınca kullanıcıya sormadan güncellenir
      registerType: 'autoUpdate',
      includeAssets: ['favicon.svg', 'apple-touch-icon.png'],
      // Ana ekrana eklenince görünen ad, renkler ve simgeler
      manifest: {
        name: 'Perde Otomasyonu',
        short_name: 'Perde',
        description: 'Perde dükkanı için sipariş, ölçü, üretim, ödeme ve finans takibi',
        lang: 'tr',
        start_url: '/',
        display: 'standalone',
        background_color: '#ffffff',
        theme_color: '#12505a',
        icons: [
          { src: 'ikon-192.png', sizes: '192x192', type: 'image/png' },
          { src: 'ikon-512.png', sizes: '512x512', type: 'image/png' },
          { src: 'ikon-maskable-512.png', sizes: '512x512', type: 'image/png', purpose: 'maskable' },
        ],
      },
      workbox: {
        // API yanıtları önbelleğe alınmaz; uygulama her zaman güncel veriyi görür.
        navigateFallbackDenylist: [/^\/api\//],
      },
    }),
  ],
  server: {
    // Geliştirmede /api istekleri Spring Boot'a (8080) yönlendirilir.
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
})
