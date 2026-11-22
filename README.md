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
npm install
npm run dev
```
A API fica em `http://localhost:3000`.
 