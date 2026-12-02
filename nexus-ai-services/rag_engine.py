import os
import psycopg2
from sentence_transformers import SentenceTransformer
from langchain_text_splitters import RecursiveCharacterTextSplitter
from pypdf import PdfReader
from dotenv import load_dotenv
from uuid import uuid4
from datetime import datetime

load_dotenv()
DB_URL = os.getenv("DATABASE_URL", "postgresql://nexus:nexus@localhost:5432/nexus")
EMBEDDING_MODEL = "sentence-transformers/all-MiniLM-L6-v2"

_model = None


def get_model():
    global _model
    if _model is None:
        print(f"Loading enbading model: {EMBEDDING_MODEL}")
        _model = SentenceTransformer(EMBEDDING_MODEL)
    return _model


def get_db_connection():
    return psycopg2.connect(DB_URL)


def extract_text_from_pdf(file_path: str) -> str:
    reader = PdfReader(file_path)
    return "\n".join(page.extract_text() for page in reader.pages)


def chunk_text(text: str) -> list[str]:
    splitter = RecursiveCharacterTextSplitter(
        separators=["\n\n", "\n", ".", " "],
        chunk_size=500,
        chunk_overlap=50,
    )
    return splitter.split_text(text)


def ingest_document(file_path: str, filename: str) -> dict:
    # Extract text
    text = extract_text_from_pdf(file_path)
    if not text.strip():
        raise ValueError("PDF not contain exicutable text")

    # Chunk text
    chunks = chunk_text(text)
    if not chunks:
        raise ValueError("Failed to chunk text")

    # Generate embeddings
    model = get_model()
    embeddings = model.encode(chunks, show_progress_bar=True, convert_to_numpy=True)

    # Save to DB
    document_id = str(uuid4())
    conn = get_db_connection()
    try:
        with conn.cursor() as cursor:
            # Insert document metadata
            cursor.execute(
                "INSERT INTO documents (id, filename, uploaded_at, status) VALUES (%s, %s, %s, %s)",
                (document_id, filename, datetime.utcnow(), "PROCESSED"),
            )
            for index, (chunk, embedding) in enumerate(zip(chunks, embeddings)):
                # 1. Force it to be a standard Python list
                # 2. Format it as a string exactly like '[0.1, 0.2, ...]'
                embedding_str = "[" + ",".join(str(float(x)) for x in embedding) + "]"

                cursor.execute(
                    """
                    INSERT INTO document_chunks (id, document_id, chunk_index, content, embedding, created_at)
                    VALUES (%s, %s, %s, %s, %s, %s)
                    """,
                    (
                        str(uuid4()),
                        document_id,
                        index,
                        chunk,
                        embedding_str,
                        datetime.utcnow(),
                    ),
                )
                conn.commit()
    except Exception as e:
        conn.rollback()
        raise e
    finally:
        conn.close()
    return {
        "document_id": document_id,
        "chunks_processed": len(chunks),
        "status": "PROCESSED",
    }
