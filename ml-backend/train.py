"""
Train LSTM/GRU model for stock price prediction.
Usage: python train.py --symbol BBCA.JK [--model lstm|gru] [--lookback 60] [--epochs 50]
"""
import argparse
import os

# Disable oneDNN custom ops to avoid log message and get more reproducible numerics
os.environ["TF_ENABLE_ONEDNN_OPTS"] = "0"

import numpy as np
import pandas as pd
import yfinance as yf
from sklearn.preprocessing import MinMaxScaler
import tensorflow as tf
from tensorflow import keras
from tensorflow.keras import layers


def download_history(symbol: str, period: str = "2y") -> pd.Series:
    ticker = yf.Ticker(symbol)
    df = ticker.history(period=period)
    if df.empty or len(df) < 100:
        raise ValueError(f"Not enough history for {symbol}")
    return df["Close"]


def prepare_sequences(series: pd.Series, lookback: int) -> tuple[np.ndarray, np.ndarray]:
    scaler = MinMaxScaler(feature_range=(0, 1))
    scaled = scaler.fit_transform(series.values.reshape(-1, 1)).flatten()

    X, y = [], []
    for i in range(lookback, len(scaled)):
        X.append(scaled[i - lookback : i])
        y.append(scaled[i])
    return np.array(X), np.array(y), scaler


def build_model(shape: tuple, model_type: str = "lstm") -> keras.Model:
    inp = keras.Input(shape=shape)
    if model_type.lower() == "gru":
        x = layers.GRU(64, return_sequences=True)(inp)
        x = layers.GRU(32)(x)
    else:
        x = layers.LSTM(64, return_sequences=True)(inp)
        x = layers.LSTM(32)(x)
    x = layers.Dropout(0.2)(x)
    out = layers.Dense(1)(x)
    model = keras.Model(inp, out)
    model.compile(optimizer="adam", loss="mse", metrics=["mae"])
    return model


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--symbol", default="BBCA.JK", help="Stock symbol (e.g. BBCA.JK)")
    parser.add_argument("--model", choices=["lstm", "gru"], default="lstm")
    parser.add_argument("--lookback", type=int, default=60)
    parser.add_argument("--epochs", type=int, default=50)
    parser.add_argument("--outdir", default="models", help="Directory to save model and scaler")
    args = parser.parse_args()

    os.makedirs(args.outdir, exist_ok=True)
    base = args.symbol.replace(".", "_")

    print(f"Downloading history for {args.symbol}...")
    series = download_history(args.symbol)
    print(f"Got {len(series)} days")

    X, y, scaler = prepare_sequences(series, args.lookback)
    X = X.reshape(X.shape[0], X.shape[1], 1)

    model = build_model((args.lookback, 1), args.model)
    model.fit(X, y, epochs=args.epochs, batch_size=32, validation_split=0.1, verbose=1)

    model_path = os.path.join(args.outdir, f"{base}_{args.model}.keras")
    scaler_path = os.path.join(args.outdir, f"{base}_scaler.npz")
    model.save(model_path)
    np.savez(scaler_path, min=scaler.min_, scale=scaler.scale_)
    print(f"Saved model to {model_path}, scaler to {scaler_path}")


if __name__ == "__main__":
    main()
