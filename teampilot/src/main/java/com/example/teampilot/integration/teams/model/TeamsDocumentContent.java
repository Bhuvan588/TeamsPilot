package com.example.teampilot.integration.teams.model;

public record TeamsDocumentContent(
        String documentId,
        String filename,
        String contentType,
        byte[] content
) {}