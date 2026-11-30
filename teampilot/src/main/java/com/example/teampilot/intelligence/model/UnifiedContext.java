package com.example.teampilot.intelligence.model;

import com.example.teampilot.integration.teams.model.ChatMessage;

import java.util.List;

public record UnifiedContext(
        String personId,
        String personName,
        List<ChatMessage> messages,
        List<DocumentEvidence> documents
) {

    public record DocumentEvidence(
            String teamsDocumentId,
            String indexedDocumentId,
            String filename,
            List<ChunkEvidence> chunks
    ) {}

    public record ChunkEvidence(
            String chunkId,
            Integer chunkIndex,
            String section,
            String content,
            Double distance
    ) {}
}