package com.example.teampilot.document.service;

import com.example.teampilot.document.model.DocumentChunk;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class DocumentVectorStoreService {

    private final VectorStore vectorStore;

    public DocumentVectorStoreService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public void storeChunks(
            List<DocumentChunk> chunks,
            String documentId,
            String filename) {

        storeChunks(chunks, documentId, filename, Map.of());
    }

    public void storeChunks(
            List<DocumentChunk> chunks,
            String documentId,
            String filename,
            Map<String, Object> additionalMetadata) {

        List<Document> documents = chunks.stream()
                .map(chunk -> {
                    Map<String, Object> metadata = new java.util.HashMap<>(
                            additionalMetadata
                    );

                    metadata.put("documentId", documentId);
                    metadata.put("filename", filename);
                    metadata.put("chunkIndex", chunk.chunkIndex());
                    metadata.put(
                            "section",
                            chunk.section() == null ? "GENERAL" : chunk.section()
                    );

                    return new Document(chunk.content(), metadata);
                })
                .toList();

        vectorStore.add(documents);
    }
}