
package com.example.teampilot.document.evaluation;

import java.util.List;

public record RagEvaluationReport(
        List<RagRetrievalEvaluationResult> results,
        MetricsSummary rrfAverage,
        MetricsSummary rerankedAverage
) {
    public record MetricsSummary(
            double recallAt5,
            double precisionAt5,
            double mrr
    ) {}
}
