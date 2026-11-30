package com.example.teampilot.integration.teams.service;

import com.example.teampilot.document.model.DocumentChunk;
import com.example.teampilot.document.model.ExtractedDocument;
import com.example.teampilot.document.service.DocumentChunkingService;
import com.example.teampilot.document.service.DocumentIngestionService;
import com.example.teampilot.document.service.DocumentVectorStoreService;
import com.example.teampilot.integration.teams.client.TeamsClient;
import com.example.teampilot.integration.teams.model.TeamsDocumentContent;
import com.example.teampilot.integration.teams.model.TeamsDocumentIngestionResult;

import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class TeamsDocumentIngestionService {

    private static final int MAX_FILE_SIZE = 10 * 1024 * 1024;

    private final TeamsClient teamsClient;
    private final DocumentIngestionService documentIngestionService;
    private final DocumentChunkingService documentChunkingService;
    private final DocumentVectorStoreService documentVectorStoreService;

    public TeamsDocumentIngestionService(
            TeamsClient teamsClient,
            DocumentIngestionService documentIngestionService,
            DocumentChunkingService documentChunkingService,
            DocumentVectorStoreService documentVectorStoreService) {

        this.teamsClient = teamsClient;
        this.documentIngestionService = documentIngestionService;
        this.documentChunkingService = documentChunkingService;
        this.documentVectorStoreService = documentVectorStoreService;
    }

    public TeamsDocumentIngestionResult ingest(String teamsDocumentId) {

        // 1. Download the document from Teams
        TeamsDocumentContent teamsDocument = teamsClient
                .downloadDocument(teamsDocumentId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Teams document not found: " + teamsDocumentId
                ));

        byte[] content = teamsDocument.content();

        if (content == null || content.length == 0) {
            throw new IllegalArgumentException(
                    "Downloaded document is empty"
            );
        }

        if (content.length > MAX_FILE_SIZE) {
            throw new IllegalArgumentException(
                    "File size cannot exceed 10 MB"
            );
        }

        // 2. Extract text using Apache Tika
        ExtractedDocument extractedDocument =
                documentIngestionService.ingest(
                        new ByteArrayInputStream(content),
                        teamsDocument.filename()
                );

        if (extractedDocument.extractedText() == null
                || extractedDocument.extractedText().isBlank()) {
            throw new IllegalArgumentException(
                    "No readable text found in Teams document"
            );
        }

        // 3. Chunk the extracted document
        List<DocumentChunk> chunks =
                documentChunkingService.chunk(extractedDocument);

        if (chunks.isEmpty()) {
            throw new IllegalStateException(
                    "Document chunking produced no chunks"
            );
        }

        // 4. Generate an internal TeamPilot document ID
        String indexedDocumentId = UUID.randomUUID().toString();

        // 5. Store chunks and their source metadata in pgvector
        documentVectorStoreService.storeChunks(
                chunks,
                indexedDocumentId,
                teamsDocument.filename(),
                Map.of(
                        "sourceType", "TEAMS",
                        "teamsDocumentId", teamsDocument.documentId()
                )
        );

        return new TeamsDocumentIngestionResult(
                teamsDocument.documentId(),
                indexedDocumentId,
                teamsDocument.filename(),
                chunks.size(),
                "COMPLETED"
        );
    }
}