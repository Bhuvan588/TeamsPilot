package com.example.teampilot.integration.teams.model;

public record TeamsDocumentIngestionResult(
        String teamsDocumentId,
        String indexedDocumentId,
        String filename,
        int chunksCreated,
        String status
) {}