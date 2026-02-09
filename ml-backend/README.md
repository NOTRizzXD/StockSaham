# ML Backend - Stock Prediction (LSTM/GRU)

## Setup

```bash
cd ml-backend
pip install -r requirements.txt
```

## Train model

```bash
python train.py --symbol BBCA.JK [--model lstm|gru] [--lookback 60] [--epochs 50]
```

Model and scaler are saved in `models/` (e.g. `BBCA_JK_lstm.keras`, `BBCA_JK_scaler.npz`).

## Run API server

From the `ml-backend` folder (use the same Python where you ran `pip install`):

```bash
python -m uvicorn app:app --reload --host 0.0.0.0 --port 8000
```

On Windows PowerShell, if `uvicorn` is not recognized, always use `python -m uvicorn` instead of `uvicorn`.

- **Android emulator**: use base URL `http://10.0.2.2:8000/`
- **Device on same network**: use your PC IP, e.g. `http://192.168.1.x:8000/`

## API

- `GET /health` — health check
- `POST /predict` — body: `{ "symbol": "BBCA.JK", "days": 7, "model": "lstm" }`  
  Response: `{ "symbol": "BBCA.JK", "predictions": [{ "day": 1, "price": 9150.0 }, ...] }`
