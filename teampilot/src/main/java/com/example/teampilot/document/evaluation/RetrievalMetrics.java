package com.example.teampilot.document.evaluation;

import com.example.teampilot.document.model.HybridSearchResult;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class RetrievalMetrics {

    public record Result(
            double recallAtK,
            double precisionAtK,
            double reciprocalRank
    ) {}

    public static Result calculate(
            List<HybridSearchResult> retrievedResults,
            Set<Integer> relevantChunkIndexes,
            int k) {

        if (retrievedResults == null) {
            throw new IllegalArgumentException(
                    "Retrieved results cannot be null");
        }

        if (relevantChunkIndexes == null ||
                relevantChunkIndexes.isEmpty()) {
            throw new IllegalArgumentException(
                    "Relevant chunk indexes cannot be empty");
        }

        if (k <= 0) {
            throw new IllegalArgumentException(
                    "K must be greater than zero");
        }

        List<HybridSearchResult> topKResults =
                retrievedResults.stream()
                        .limit(k)
                        .toList();

        // Collect unique relevant chunks retrieved
        Set<Integer> retrievedRelevantChunks = new HashSet<>();

        for (HybridSearchResult result : topKResults) {

            if (result.chunkIndex() != null &&
                    relevantChunkIndexes.contains(result.chunkIndex())) {

                retrievedRelevantChunks.add(result.chunkIndex());
            }
        }

        // Recall@K
        double recallAtK =
                (double) retrievedRelevantChunks.size()
                        / relevantChunkIndexes.size();

        // Precision@K: denominator remains K
        double precisionAtK =
                (double) retrievedRelevantChunks.size() / k;

        // Reciprocal Rank
        double reciprocalRank = 0.0;

        for (int i = 0; i < topKResults.size(); i++) {

            Integer chunkIndex = topKResults.get(i).chunkIndex();

            if (chunkIndex != null &&
                    relevantChunkIndexes.contains(chunkIndex)) {

                reciprocalRank = 1.0 / (i + 1);
                break;
            }
        }

        return new Result(
                recallAtK,
                precisionAtK,
                reciprocalRank
        );
    }
}