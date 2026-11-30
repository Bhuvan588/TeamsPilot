
package com.example.teampilot.intelligence.service;

import com.example.teampilot.document.model.DocumentSearchFilter;
import com.example.teampilot.document.model.DocumentSearchResult;
import com.example.teampilot.document.service.DocumentSearchService;
import com.example.teampilot.intelligence.model.UnifiedContext;
import com.example.teampilot.integration.teams.client.TeamsClient;
import com.example.teampilot.integration.teams.model.ChatMessage;
import com.example.teampilot.integration.teams.model.SharedDocument;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Service
public class UnifiedContextBuilder {

    private final TeamsClient teamsClient;
    private final DocumentSearchService documentSearchService;

    public UnifiedContextBuilder(
            TeamsClient teamsClient,
            DocumentSearchService documentSearchService) {

        this.teamsClient = teamsClient;
        this.documentSearchService = documentSearchService;
    }

    public UnifiedContext build(
            String personId,
            Instant from,
            Instant to,
            String query) {

        if (personId == null || personId.isBlank()) {
            throw new IllegalArgumentException("personId is required");
        }

        if (from == null || to == null || from.isAfter(to)) {
            throw new IllegalArgumentException("Invalid date range");
        }

        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException("query is required");
        }

        // 1. Retrieve the conversation
        List<ChatMessage> messages =
                teamsClient.getMessages(personId, from, to);

        // 2. Retrieve the latest document shared by this person
        SharedDocument sharedDocument =
                teamsClient.getLatestSharedDocument(personId)
                        .orElse(null);

        String personName = resolvePersonName(
                personId,
                messages,
                sharedDocument
        );

        // 3. Retrieve relevant chunks from that Teams document
        List<UnifiedContext.DocumentEvidence> documentEvidence =
                sharedDocument == null
                        ? List.of()
                        : retrieveDocumentEvidence(sharedDocument, query);

        // 4. Combine both sources
        return new UnifiedContext(
                personId,
                personName,
                messages,
                documentEvidence
        );
    }

    private List<UnifiedContext.DocumentEvidence> retrieveDocumentEvidence(
            SharedDocument sharedDocument,
            String query) {

        DocumentSearchFilter filter = new DocumentSearchFilter(
                null,
                null,
                sharedDocument.id()
        );

        List<DocumentSearchResult> searchResults =
                documentSearchService.search(query, 5, filter);

        if (searchResults.isEmpty()) {
            return List.of();
        }

        // All results belong to the same indexed Teams document.
        String indexedDocumentId = metadataString(
                searchResults.getFirst().metadata(),
                "documentId"
        );

        List<UnifiedContext.ChunkEvidence> chunks =
                searchResults.stream()
                        .map(result -> new UnifiedContext.ChunkEvidence(
                                result.id(),
                                metadataInteger(result.metadata(), "chunkIndex"),
                                metadataString(result.metadata(), "section"),
                                result.content(),
                                metadataDouble(result.metadata(), "distance")
                        ))
                        .toList();

        return List.of(
                new UnifiedContext.DocumentEvidence(
                        sharedDocument.id(),
                        indexedDocumentId,
                        sharedDocument.name(),
                        chunks
                )
        );
    }

    private String resolvePersonName(
            String personId,
            List<ChatMessage> messages,
            SharedDocument sharedDocument) {

        return messages.stream()
                .filter(message -> message.senderId().equals(personId))
                .map(ChatMessage::senderName)
                .findFirst()
                .orElseGet(() -> sharedDocument != null
                        ? sharedDocument.sharedByName()
                        : personId);
    }

    private String metadataString(
            Map<String, Object> metadata,
            String key) {

        Object value = metadata.get(key);
        return value == null ? null : value.toString();
    }

    private Integer metadataInteger(
            Map<String, Object> metadata,
            String key) {

        Object value = metadata.get(key);

        if (value instanceof Number number) {
            return number.intValue();
        }

        return value == null ? null : Integer.valueOf(value.toString());
    }

    private Double metadataDouble(
            Map<String, Object> metadata,
            String key) {

        Object value = metadata.get(key);

        if (value instanceof Number number) {
            return number.doubleValue();
        }

        return value == null ? null : Double.valueOf(value.toString());
    }
}
