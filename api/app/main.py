from fastapi import FastAPI

app = FastAPI(title="SobraZero API")


@app.get("/health")
def health():
    return {"ok": True}
