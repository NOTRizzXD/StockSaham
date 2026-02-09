"""
FastAPI server: POST /predict with symbol, days (1-7), model (lstm/gru).
Loads pre-trained model, fetches latest data via yfinance, runs inference.
"""
import os

# Disable oneDNN custom ops to avoid log message and get more reproducible numerics
os.environ["TF_ENABLE_ONEDNN_OPTS"] = "0"

import numpy as np
import pandas as pd
import yfinance as yf
from fastapi import FastAPI, HTTPException
from pydantic import BaseModel, Field
from sklearn.preprocessing import MinMaxScaler
import tensorflow as tf

app = FastAPI(title="Stock Prediction API", version="1.0")
MODELS_DIR = os.environ.get("MODELS_DIR", "models")
LOOKBACK = 60


class PredictRequest(BaseModel):
    symbol: str = Field(..., example="BBCA.JK")
    days: int = Field(1, ge=1, le=7, description="Days to predict (1-7)")
    model: str = Field("lstm", description="lstm or gru")


class DayPrediction(BaseModel):
    day: int
    price: float


class PredictResponse(BaseModel):
    symbol: str
    predictions: list[DayPrediction]


def _model_path(symbol: str, model_type: str) -> str:
    base = symbol.replace(".", "_")
    return os.path.join(MODELS_DIR, f"{base}_{model_type}.keras")


def _scaler_path(symbol: str) -> str:
    base = symbol.replace(".", "_")
    return os.path.join(MODELS_DIR, f"{base}_scaler.npz")


def load_model_and_scaler(symbol: str, model_type: str):
    model_path = _model_path(symbol, model_type)
    scaler_path = _scaler_path(symbol)
    if not os.path.isfile(model_path):
        raise FileNotFoundError(f"Model not found: {model_path}. Run train.py first.")
    if not os.path.isfile(scaler_path):
        raise FileNotFoundError(f"Scaler not found: {scaler_path}")
    model = tf.keras.models.load_model(model_path)
    data = np.load(scaler_path)
    scaler = MinMaxScaler()
    scaler.min_ = data["min"]
    scaler.scale_ = data["scale"]
    return model, scaler


def get_latest_prices(symbol: str, lookback: int = LOOKBACK) -> np.ndarray:
    ticker = yf.Ticker(symbol)
    df = ticker.history(period="3mo")
    if df.empty or len(df) < lookback:
        raise ValueError(f"Insufficient history for {symbol}")
    close = df["Close"].values[-lookback:]
    return close.astype(np.float64)


@app.post("/predict", response_model=PredictResponse)
def predict(req: PredictRequest):
    model_type = req.model.lower()
    if model_type not in ("lstm", "gru"):
        raise HTTPException(400, "model must be 'lstm' or 'gru'")

    try:
        model, scaler = load_model_and_scaler(req.symbol, model_type)
    except FileNotFoundError as e:
        raise HTTPException(404, str(e))

    try:
        last_prices = get_latest_prices(req.symbol)
    except Exception as e:
        raise HTTPException(400, f"Failed to fetch data: {e}")

    last_scaled = scaler.transform(last_prices.reshape(-1, 1)).flatten()
    current_seq = last_scaled[-LOOKBACK:].reshape(1, LOOKBACK, 1)

    predictions = []
    seq = current_seq.copy()

    for day in range(1, req.days + 1):
        pred_scaled = model.predict(seq, verbose=0)
        pred_price = float(scaler.inverse_transform(pred_scaled)[0, 0])
        predictions.append(DayPrediction(day=day, price=round(pred_price, 2)))
        new_val = pred_scaled[0, 0]
        seq = np.concatenate([seq[:, 1:, :], np.array([[[new_val]]])], axis=1)

    return PredictResponse(symbol=req.symbol, predictions=predictions)


@app.get("/health")
def health():
    return {"status": "ok"}
