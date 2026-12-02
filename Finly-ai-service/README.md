# Finly TF-IDF retrieval service

This FastAPI service provides lightweight finance-document retrieval for the Spring Boot chat assistant. It uses scikit-learn TF-IDF vectors and cosine similarity; the persisted index contains general finance references, not user transaction data.

## Run locally

```powershell
cd Finly-ai-service
python -m venv .venv
.\.venv\Scripts\Activate.ps1
pip install -r requirements.txt
uvicorn main:app --reload --host 127.0.0.1 --port 8000
```

The index is saved to `data/tfidf-index.joblib` by default. Set `TFIDF_INDEX_PATH` to change it. Keep this service private to the application network.

## API

- `GET /health` checks service availability.
- `POST /retrieve` accepts `{"query":"monthly budget","top_k":3}`.
- `POST /index` upserts documents, for example `{"documents":[{"id":"saving","content":"Build an emergency fund gradually."}]}`.

The Spring Boot service calls `/retrieve` at `http://localhost:8000` by default. Configure `ai.retrieval.base-url` to use another private URL.

For the Spring Boot service, copy `Finly-backend/src/main/resources/application.properties.example` to `application.properties`, set `GROQ_API_KEY` in the environment, and run the backend. Do not commit the copied properties file or API key.

Run tests with `pytest`.
