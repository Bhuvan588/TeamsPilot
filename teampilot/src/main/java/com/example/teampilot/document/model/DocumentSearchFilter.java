package com.example.teampilot.document.model;

public record DocumentSearchFilter(
        String documentId,
        String section,
        String teamsDocumentId
) {

    // Preserve compatibility with existing two-argument calls.
    public DocumentSearchFilter(String documentId, String section) {
        this(documentId, section, null);
    }
}