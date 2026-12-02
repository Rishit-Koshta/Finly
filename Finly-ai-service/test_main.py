from pathlib import Path

from main import TfidfIndex


def test_retrieval_ranks_matching_finance_document_first(tmp_path: Path):
    index = TfidfIndex(
        tmp_path / "index.joblib",
        [
            {"id": "rent", "content": "Keep housing and rent expenses within a planned budget."},
            {"id": "saving", "content": "Build savings for unexpected emergency expenses."},
        ],
    )

    result = index.retrieve("How much should I budget for rent?", 2)

    assert result[0].id == "rent"
    assert result[0].score > 0


def test_index_persists_documents_and_rebuilds_vectorizer(tmp_path: Path):
    path = tmp_path / "index.joblib"
    TfidfIndex(path, []).upsert(
        [{"id": "debt", "content": "Pay down high interest debt first."}]
    )

    restored = TfidfIndex(path, [])

    assert restored.retrieve("high interest debt", 1)[0].id == "debt"
