package com.example.teampilot.integration.teams.client;

import com.example.teampilot.integration.teams.model.*;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Component
@Profile("local")
public class MockTeamsClient implements TeamsClient {

    private final List<TeamsUser> users;

    private final List<ChatMessage> messages;

    private final List<SharedDocument> documents;

    private static final String MOCK_DOCUMENT_CONTENT = """
        Database Migration Plan

        Objective:
        Migrate the existing database to PostgreSQL.

        Migration Strategy:
        1. Analyze the existing database schema.
        2. Prepare the PostgreSQL schema.
        3. Migrate the data into a staging environment.
        4. Validate migrated records.
        5. Perform performance testing.

        Indexing:
        Evaluate indexing strategies for frequently accessed tables.

        Risks:
        - Data inconsistency during migration.
        - Query performance degradation.
        - Application downtime.

        Next Steps:
        - Rahul will prepare the migration plan by Friday.
        - The team will evaluate database indexing requirements.
        - Priya will evaluate database indexing requirements.
        """;

    public MockTeamsClient() {

        Instant now = Instant.now();

        users = List.of(
                new TeamsUser(
                        "user-101",
                        "Rahul Sharma",
                        "rahul@example.com"
                ),
                new TeamsUser(
                        "user-102",
                        "Priya Mehta",
                        "priya@example.com"
                )
        );

        messages = List.of(

                new ChatMessage(
                        "msg-1",
                        "chat-101",
                        "user-101",
                        "Rahul Sharma",
                        "We should migrate the database to PostgreSQL.",
                        now.minusSeconds(20*60*60)
                ),

                new ChatMessage(
                        "msg-2",
                        "chat-101",
                        "user-102",
                        "Priya Mehta",
                        "Agreed. We should first test migration in staging.",
                        now.minusSeconds(20*60*60)
                ),

                new ChatMessage(
                        "msg-3",
                        "chat-101",
                        "user-101",
                        "Rahul Sharma",
                        "I'll prepare the migration plan by Friday.",
                        now.minusSeconds(20*60*60)
                ),

                new ChatMessage(
                        "msg-4",
                        "chat-101",
                        "user-102",
                        "Priya Mehta",
                        "Let's also evaluate database indexing.",
                        now.minusSeconds(20*60*60)
                )
        );

        documents = List.of(
                new SharedDocument(
                        "doc-101",
                        "Database_Migration_Plan.txt",
                        "user-101",
                        "Rahul Sharma",
                        "chat-101",
                        "mock://doc-101",
                        "text/plain",
                        now.minusSeconds(20 * 60 * 60)
                )
        );
    }

    @Override
    public List<TeamsUser> searchUsers(String name) {

        return users.stream()
                .filter(user ->
                        user.displayName()
                                .toLowerCase()
                                .contains(name.toLowerCase())
                )
                .toList();
    }

    @Override
    public List<ChatMessage> getMessages(
            String personId,
            Instant from,
            Instant to) {

        // Identify chats in which the requested person participates.
        var chatIds = messages.stream()
                .filter(message ->
                        message.senderId().equals(personId))
                .map(ChatMessage::chatId)
                .collect(java.util.stream.Collectors.toSet());

        // Return all messages in those chats.
        return messages.stream()
                .filter(message ->
                        chatIds.contains(message.chatId()))
                .filter(message ->
                        !message.createdAt().isBefore(from))
                .filter(message ->
                        !message.createdAt().isAfter(to))
                .sorted(java.util.Comparator.comparing(
                        ChatMessage::createdAt))
                .toList();
    }

    @Override
    public Optional<SharedDocument> getLatestSharedDocument(
            String personId) {

        return documents.stream()
                .filter(document ->
                        document.sharedByUserId().equals(personId)
                )
                .max((a, b) ->
                        a.sharedAt().compareTo(b.sharedAt())
                );
    }

    @Override
    public Optional<TeamsDocumentContent> downloadDocument(String documentId) {

        return documents.stream()
                .filter(document -> document.id().equals(documentId))
                .findFirst()
                .map(document -> new TeamsDocumentContent(
                        document.id(),
                        document.name(),
                        document.mimeType(),
                        MOCK_DOCUMENT_CONTENT.getBytes(StandardCharsets.UTF_8)
                ));
    }
}