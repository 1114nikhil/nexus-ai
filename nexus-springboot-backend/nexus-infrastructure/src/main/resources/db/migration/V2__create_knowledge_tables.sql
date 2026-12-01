CREATE EXTENSION IF NOT EXISTS vector;

CREATE TABLE documents (
                           id UUID PRIMARY KEY,
                           filename VARCHAR(255) NOT NULL,
                           uploaded_at TIMESTAMP NOT NULL,
                           status VARCHAR(20) NOT NULL
);

CREATE TABLE document_chunks (
                                 id UUID PRIMARY KEY,
                                 document_id UUID NOT NULL REFERENCES documents(id) ON DELETE CASCADE,
                                 chunk_index INT NOT NULL,
                                 content TEXT NOT NULL,
                                 embedding vector(384) NOT NULL,
                                 created_at TIMESTAMP NOT NULL
);

CREATE INDEX ON document_chunks USING hnsw (embedding vector_cosine_ops);
CREATE INDEX idx_chunks_document_id ON document_chunks (document_id);