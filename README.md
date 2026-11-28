# SobraZero

## Base de dados
Na pasta `api/`:
```bash
docker compose up -d
docker exec SobraZeroBD mongorestore --archive=/seed/sobrazero.archive --gzip --drop
```

## API
Na pasta `api/`:
```bash
cp .env.example .env
python3 -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
uvicorn app.main:app --reload --host 0.0.0.0 --port 3000
```
A API fica em `http://localhost:3000`.