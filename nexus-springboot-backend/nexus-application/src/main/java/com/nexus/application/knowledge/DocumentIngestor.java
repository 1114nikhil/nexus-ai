package com.nexus.application.knowledge;


public interface DocumentIngestor {
    IngestResult ingest(String filename, byte[] content);

    record IngestResult(String documentId, int chunks,String status){}
}
