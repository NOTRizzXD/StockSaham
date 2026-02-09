import * as functions from "firebase-functions";
import * as admin from "firebase-admin";
import fetch from "node-fetch";

admin.initializeApp();

const db = admin.firestore();
const storage = admin.storage();

// Konfigurasi diambil dari Firebase Functions config:
//   firebase functions:config:set \
//     yfinance.apikey="YOUR_API_KEY" \
//     yfinance.baseurl="https://YOUR_BASE_URL" \
//     yfinance.host="YOUR_HOST_HEADER"
const runtimeConfig = functions.config();
const yfinanceConfig = runtimeConfig.yfinance || {};
const YFINANCE_BASE_URL: string =
  yfinanceConfig.baseurl || "https://yfinancerestapi.com";
const YFINANCE_API_KEY: string | undefined = yfinanceConfig.apikey;
const YFINANCE_HOST: string | undefined = yfinanceConfig.host;

/**
 * Callable function to fetch latest historical data for a symbol
 * from a yFinance-style REST API and cache it into Firestore:
 *  price_history/{symbol}/candles/{autoId}
 */
export const dataFetcher = functions.https.onCall(async (data, context) => {
  const symbol: string = data.symbol;
  if (!symbol) {
    throw new functions.https.HttpsError(
      "invalid-argument",
      "symbol is required"
    );
  }

  if (!YFINANCE_API_KEY) {
    throw new functions.https.HttpsError(
      "failed-precondition",
      "YFINANCE_API_KEY is not configured in functions config (yfinance.apikey)",
    );
  }

  if (!YFINANCE_HOST) {
    throw new functions.https.HttpsError(
      "failed-precondition",
      "YFINANCE_HOST is not configured in functions config (yfinance.host)",
    );
  }

  // Example call, adjust path/query to match your real endpoint.
  const url = `${YFINANCE_BASE_URL}/historical?symbol=${encodeURIComponent(
    symbol,
  )}&interval=1d&range=2y`;

  const response = await fetch(url, {
    headers: {
      // Pola umum untuk RapidAPI. Sesuaikan dengan dokumentasi API Anda.
      "x-rapidapi-key": YFINANCE_API_KEY,
      "x-rapidapi-host": YFINANCE_HOST,
    },
  });
  if (!response.ok) {
    throw new functions.https.HttpsError(
      "internal",
      `Failed to fetch data: ${response.statusText}`,
    );
  }

  const json: any = await response.json();
  const candles = json?.candles ?? [];

  const batch = db.batch();
  const priceHistoryRef = db
    .collection("price_history")
    .doc(symbol)
    .collection("candles");

  candles.forEach((c: any) => {
    const docRef = priceHistoryRef.doc();
    batch.set(docRef, {
      open: c.open,
      high: c.high,
      low: c.low,
      close: c.close,
      volume: c.volume,
      timestamp: c.timestamp,
    });
  });

  await batch.commit();
  return {count: candles.length};
});

/**
 * Skeleton training pipeline – delegates heavy ML work to another service
 * (e.g. Cloud Run with Python/TensorFlow). Here we simply mark the latest
 * model metadata stored in Firestore and a placeholder file in Storage.
 */
export const trainingPipeline = functions.https.onCall(async (data, context) => {
  const symbol: string = data.symbol;
  if (!symbol) {
    throw new functions.https.HttpsError(
      "invalid-argument",
      "symbol is required"
    );
  }

  const now = Date.now();
  const modelPath = `models/${symbol}/${now}.tflite`;

  // TODO: upload a real model file here instead of a placeholder.
  const bucket = storage.bucket();
  const file = bucket.file(modelPath);
  await file.save("MODEL_PLACEHOLDER", {
    contentType: "application/octet-stream",
  });

  await db
    .collection("symbols")
    .doc(symbol)
    .collection("model_repo")
    .doc("latest")
    .set({
      symbol,
      path: modelPath,
      trainedAt: now,
    });

  return {modelPath};
});

/**
 * Skeleton prediction generator. In a real system this would load the
 * trained model and compute 1–7 day forecasts. For now it writes a
 * placeholder prediction document to:
 *   predictions/{symbol}/runs/{autoId}
 */
export const predictionGenerator = functions.https.onCall(
  async (data, context) => {
    const symbol: string = data.symbol;
    if (!symbol) {
      throw new functions.https.HttpsError(
        "invalid-argument",
        "symbol is required"
      );
    }

    const now = Date.now();
    const predRef = db
      .collection("predictions")
      .doc(symbol)
      .collection("runs")
      .doc();

    await predRef.set({
      symbol,
      createdAt: now,
      horizonDays: 7,
      // TODO: replace with real prediction values from ML engine.
      values: [],
    });

    return {id: predRef.id};
  },
);

/**
 * Skeleton report system – generates a placeholder report file in Storage
 * and stores its metadata into a top-level 'reports' collection.
 */
export const reportSystem = functions.https.onCall(async (data, context) => {
  const symbol: string = data.symbol;
  if (!symbol) {
    throw new functions.https.HttpsError(
      "invalid-argument",
      "symbol is required"
    );
  }

  const now = Date.now();
  const reportPath = `reports/${symbol}/report-${now}.txt`;

  const bucket = storage.bucket();
  const file = bucket.file(reportPath);
  await file.save(`Placeholder report for ${symbol} at ${now}`, {
    contentType: "text/plain",
  });

  const reportDoc = await db.collection("reports").add({
    symbol,
    path: reportPath,
    createdAt: now,
    type: "text/plain",
  });

  return {id: reportDoc.id, path: reportPath};
});

