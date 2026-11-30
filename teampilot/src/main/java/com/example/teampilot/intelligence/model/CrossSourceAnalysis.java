
package com.example.teampilot.intelligence.model;

import java.util.List;

public record CrossSourceAnalysis(
        String overallSummary,
        List<Decision> decisions,
        List<ActionItem> actionItems,
        List<CoverageFinding> documentCoverage,
        List<String> gaps,
        List<String> conflicts
) {

    public record Decision(
            String description,
            List<String> sourceMessageIds,
            List<String> sourceChunkIds
    ) {}

    public record ActionItem(
            String task,
            String owner,
            String deadline,
            List<String> sourceMessageIds,
            List<String> sourceChunkIds
    ) {}

    public record CoverageFinding(
            String topic,
            String discussionEvidence,
            String documentEvidence,
            String assessment,
            List<String> sourceMessageIds,
            List<String> sourceChunkIds
    ) {}
}
