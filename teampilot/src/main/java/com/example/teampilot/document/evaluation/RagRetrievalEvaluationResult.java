
package com.example.teampilot.document.evaluation;

import java.util.List;

public record RagRetrievalEvaluationResult(
        String caseName,
        String query,

        List<Integer> rrfRetrievedChunkIndexes,
        List<Integer> rerankedRetrievedChunkIndexes,

        RetrievalMetrics.Result rrfAt1,
        RetrievalMetrics.Result rrfAt3,
        RetrievalMetrics.Result rrfAt5,

        RetrievalMetrics.Result rerankedAt1,
        RetrievalMetrics.Result rerankedAt3,
        RetrievalMetrics.Result rerankedAt5
) {}

