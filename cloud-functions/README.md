## Cloud Functions untuk StockSaham

Struktur backend ini mengikuti arsitektur pada diagram Anda:

- `dataFetcher` mengambil data historis dari API bergaya yFinance dan menyimpannya di Firestore:
  - `price_history/{symbol}/candles/{autoId}`
- `trainingPipeline` menyimpan metadata model terlatih di Firestore dan file model (placeholder) di Storage:
  - `symbols/{symbol}/model_repo/latest`
  - `models/{symbol}/{timestamp}.tflite`
- `predictionGenerator` menulis hasil prediksi 1–7 hari ke:
  - `predictions/{symbol}/runs/{autoId}`
- `reportSystem` membuat file laporan di Storage dan metadata di Firestore:
  - `reports/{autoId}` dengan field `path` yang menunjuk ke `reports/{symbol}/report-{timestamp}.txt`

Sebelum deploy:

1. Install Firebase CLI dan login.
2. Jalankan `npm install` di folder `functions`.
3. Set API key untuk yFinance REST API di environment Functions dan sesuaikan URL dasar/host sesuai dokumentasi API Anda:

   ```bash
   # Jalankan perintah ini di folder cloud-functions
   firebase functions:config:set \
     yfinance.apikey="YOUR_API_KEY" \
     yfinance.baseurl="https://YOUR_BASE_URL" \
     yfinance.host="YOUR_HOST_HEADER"
   ```

   Contoh (pola RapidAPI – SESUAIKAN dengan service yang Anda pakai):

   ```bash
   firebase functions:config:set \
     yfinance.apikey="5622c441fdmsh252200626f0d7a3p1ef5eejsn098bf6a1b64e" \
     yfinance.baseurl="https://yfapi.net" \
     yfinance.host="yfapi.net"
   ```

4. Deploy Functions:

   ```bash
   firebase deploy --only functions
   ```

