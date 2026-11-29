package com.example.teampilot.document.model;

import java.util.Set;

public record RagEvaluationCase(
        String name,
        String query,
        String documentId,
        Set<Integer> relevantChunkIndexes
) {}