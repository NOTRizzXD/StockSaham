## Skema Firestore & Storage untuk StockSaham

Skema ini mengikuti rencana di file arsitektur:

### Koleksi Firestore

- `users/{uid}`
  - `email`: string
  - `displayName`: string
  - `watchlist`: array<string> (daftar simbol saham)
  - `createdAt`: timestamp

- `symbols/{symbol}`
  - `name`: string
  - `sector`: string
  - `exchange`: string

- `symbols/{symbol}/model_repo/latest`
  - `symbol`: string
  - `path`: string (mis. `models/BBCA/1707139200000.tflite`)
  - `trainedAt`: number (epoch millis)

- `price_history/{symbol}/candles/{candleId}`
  - `open`: number
  - `high`: number
  - `low`: number
  - `close`: number
  - `volume`: number
  - `timestamp`: number (epoch millis)

- `predictions/{symbol}/runs/{runId}`
  - `symbol`: string
  - `createdAt`: number (epoch millis)
  - `horizonDays`: number (contoh: 7)
  - `values`: array<any> (isi nanti dengan struktur prediksi yang Anda inginkan)

- `reports/{reportId}`
  - `symbol`: string
  - `path`: string (mis. `reports/BBCA/report-1707139200000.txt`)
  - `createdAt`: number (epoch millis)
  - `type`: string (mime type, mis. `application/pdf`, `text/csv`, `image/png`, dll)

### Struktur Firebase Storage

- `models/{symbol}/{timestamp}.tflite`
  - File model ML terlatih (atau format lain yang Anda pakai).

- `reports/{symbol}/report-{timestamp}.pdf`
- `reports/{symbol}/report-{timestamp}.csv`
- `reports/{symbol}/report-{timestamp}.png`
  - Berbagai format laporan (PDF/CSV/Gambar). Skeleton Cloud Functions saat ini memakai file teks placeholder, tapi path-nya sudah disiapkan.

