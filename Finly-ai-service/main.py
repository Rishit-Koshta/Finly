import os
import re
import threading
from pathlib import Path
from typing import Optional

import joblib
from fastapi import FastAPI, HTTPException
from pydantic import BaseModel, Field
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.metrics.pairwise import cosine_similarity


DEFAULT_DOCUMENTS = [
    {
        "id": "budgeting-basics",
        "content": "Create a realistic monthly budget by listing income, fixed costs, variable expenses, and savings goals.",
    },
    {
        "id": "emergency-fund",
        "content": "Build an emergency fund gradually and keep it available for essential unexpected expenses.",
    },
    {
        "id": "spending-review",
        "content": "Review spending categories regularly to identify recurring costs and opportunities to reduce expenses.",
    },
    {
        "id": "debt-repayment",
        "content": "Prioritize high-interest debt while making required minimum payments on other debts.",
    },
    {
        "id": "savings-goals",
        "content": "Set specific savings goals and automate affordable contributions after accounting for essential expenses.",
    },
]

WORD_PATTERN = re.compile(r"[a-z0-9]+")
STOP_WORDS = {
    "a", "an", "and", "are", "as", "at", "be", "by", "for", "from",
    "how", "i", "in", "is", "it", "me", "of", "on", "or", "that",
    "the", "this", "to", "was", "what", "when", "where", "with", "you",
}


def preprocess_text(text: str) -> str:
    tokens = WORD_PATTERN.findall(text.casefold())
    return " ".join(token for token in tokens if token not in STOP_WORDS)


class IndexDocument(BaseModel):
    id: Optional[str] = Field(default=None, max_length=128)
    content: str = Field(min_length=1, max_length=10000)


class IndexRequest(BaseModel):
    documents: list[IndexDocument] = Field(min_length=1, max_length=5000)


class RetrieveRequest(BaseModel):
    query: str = Field(min_length=1, max_length=4000)
    top_k: int = Field(default=3, ge=1, le=10)


class RetrievedDocument(BaseModel):
    id: str
    content: str
    score: float


class RetrievalResponse(BaseModel):
    documents: list[RetrievedDocument]


class TfidfIndex:
    def __init__(self, path: Path, defaults: list[dict[str, str]]):
        self.path = path
        self.lock = threading.RLock()
        self.documents: dict[str, str] = {}
        self.vectorizer: Optional[TfidfVectorizer] = None
        self.matrix = None

        if self.path.exists():
            saved = joblib.load(self.path)
            self.documents = saved["documents"]
            self.vectorizer = saved["vectorizer"]
            self.matrix = saved["matrix"]
        else:
            self.upsert(defaults)

    def upsert(self, documents: list[dict[str, str]]) -> int:
        with self.lock:
            updated_documents = self.documents.copy()
            for item in documents:
                document_id = item.get("id") or os.urandom(16).hex()
                content = item["content"].strip()
                if not content or not preprocess_text(content):
                    raise ValueError("Document content must contain searchable terms")
                updated_documents[document_id] = content

            previous_documents = self.documents
            self.documents = updated_documents
            try:
                self._fit()
            except ValueError:
                self.documents = previous_documents
                self._fit()
                raise
            self._save()
            return len(documents)

    def retrieve(self, query: str, top_k: int) -> list[RetrievedDocument]:
        cleaned_query = query.strip()
        with self.lock:
            if not cleaned_query or not self.documents or self.vectorizer is None:
                return []

            query_vector = self.vectorizer.transform([cleaned_query])
            scores = cosine_similarity(query_vector, self.matrix).flatten()
            ranked = sorted(
                enumerate(scores),
                key=lambda item: item[1],
                reverse=True,
            )
            results = []
            document_items = list(self.documents.items())
            for index, score in ranked:
                if score <= 0 or len(results) >= top_k:
                    break
                document_id, content = document_items[index]
                results.append(
                    RetrievedDocument(id=document_id, content=content, score=float(score))
                )
            return results

    def _fit(self) -> None:
        if not self.documents:
            self.vectorizer = None
            self.matrix = None
            return

        self.vectorizer = TfidfVectorizer(
            preprocessor=preprocess_text,
            token_pattern=r"(?u)\b\w+\b",
            ngram_range=(1, 2),
        )
        self.matrix = self.vectorizer.fit_transform(list(self.documents.values()))

    def _save(self) -> None:
        self.path.parent.mkdir(parents=True, exist_ok=True)
        temporary_path = self.path.with_suffix(self.path.suffix + ".tmp")
        joblib.dump(
            {
                "documents": self.documents,
                "vectorizer": self.vectorizer,
                "matrix": self.matrix,
            },
            temporary_path,
        )
        os.replace(temporary_path, self.path)


index_path = Path(os.environ.get("TFIDF_INDEX_PATH", "data/tfidf-index.joblib"))
document_index = TfidfIndex(index_path, DEFAULT_DOCUMENTS)
app = FastAPI(title="Finly finance knowledge retrieval")


@app.post("/index")
def index_documents(request: IndexRequest) -> dict[str, int]:
    try:
        indexed = document_index.upsert(
            [document.model_dump() for document in request.documents]
        )
    except ValueError as exception:
        raise HTTPException(status_code=422, detail="Documents contain no searchable terms") from exception
    return {"indexed": indexed, "total_documents": len(document_index.documents)}


@app.post("/retrieve", response_model=RetrievalResponse)
def retrieve_documents(request: RetrieveRequest) -> RetrievalResponse:
    return RetrievalResponse(
        documents=document_index.retrieve(request.query, request.top_k)
    )


@app.get("/health")
def health() -> dict[str, str]:
    return {"status": "ok"}
