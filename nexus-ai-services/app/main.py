# from fastapi import FastAPI
# from pydantic import BaseModel


# app= FastAPI(title="Nexus AI Service")

# class ClassifyRequest(BaseModel):
#     text:str

# class ClassifyResponse(BaseModel):
#     priority:str
#     confidence:str

# @app.get("/health")
# def health_check():
#     return {"status":"ok"}

# @app.post("/classify",response_model=ClassifyResponse)
# def classify___ticket(request:ClassifyRequest):
#     text_lower=request.text.lower()
#     if "urgent" in text_lower or "crash" in text_lower :
#         return ClassifyResponse(priority="CRITICAL", confidence=0.95)
#     elif "bug" in text_lower or "error" in text_lower:
#         return ClassifyResponse(priority="HIGH", confidece=0.85)
#     else:
#         return ClassifyResponse(priority="MEDIUM", confidence=0.60)

# # ==========x==========x============x=================x===========x==============x=============x============x=============x==========
# from fastapi import FastAPI
# from  pydantic import BaseModel
# import joblib
# import os

# app= FastAPI(title="Nexus AI Service")

# MODEL_PATH="model.pkl"

# if os.path.exists(MODEL_PATH):
#     model=joblib.load(MODEL_PATH)
# else:
#     model=None
#     print("Warning: Model not found,Please run train_model.pk1")


# class ClassifyRequest(BaseModel):
#     text:str

# class ClassifyResponse(BaseModel):
#     priority:str
#     confidence:float

# @app.get("/health")
# def health_check():
#     return {"status":"ok","model_loded":model is not None}

# @app.post("/classify",response_model=ClassifyResponse)
# def classify___ticket(request:ClassifyRequest):
#     if model is None:
#         return ClassifyResponse(priority="MEDIUM",confidence=0.0)
#     prediction = model.predict([request.text])[0]
#     probabilities = model.predict_proba([request.text])[0]
#     confidence = float(max(probabilities))

#     return ClassifyResponse(priority=prediction, confidence=round(confidence, 2))
# ==========x==========x============x=================x===========x==============x=============x============x=============x===========
from pydantic import BaseModel
from fastapi import UploadFile, File, HTTPException, FastAPI
from app.rag_engine import ingest_document, search_similar_chunks
import tempfile, os

app = FastAPI(title="Nexus AI Service")


@app.post("/ingest")
async def ingest(file: UploadFile = File(...)):
    if not file.filename.endswith(".pdf"):
        raise HTTPException(status_code=400, detail="Only PDF files are allowed")

    # Saved upload to temp file
    with tempfile.NamedTemporaryFile(delete=False, suffix=".pdf") as tmp:
        tmp.write(await file.read())
        tmp_path = tmp.name

    try:
        result = ingest_document(tmp_path, file.filename)
        return result
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Ingestion failed : {str(e)}")
    finally:
        os.unlink(tmp_path)


class AskRequest(BaseModel):
    question: str


class AskResponse(BaseModel):
    answer: str
    sources: list[dict]


@app.post("/ask", response_model=AskResponse)
def ask_knowledge_base(request: AskRequest):
    chunks = search_similar_chunks(request.question, limit=3)

    if not chunks:
        return AskResponse(
            answer="Sorry , I couldn't find relevant information in the documents.",
            sources=[],
        )

    mock_answer = f"Based on the documents, here is what I found regarding '{request.question}':\n\n"
    for i, chunk in enumerate(chunks):
        mock_answer += f"[{i+1}] {chunk['content'][:150]}...\n\n"

    sources = [
        {"filename": c["filename"], "chunk_index": c["chunk_index"]} for c in chunks
    ]

    return AskResponse(answer=mock_answer, sources=sources)
