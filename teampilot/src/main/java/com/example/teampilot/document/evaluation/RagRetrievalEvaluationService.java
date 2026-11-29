
package com.example.teampilot.document.evaluation;

import com.example.teampilot.document.model.DocumentSearchFilter;
import com.example.teampilot.document.model.HybridSearchResult;
import com.example.teampilot.document.model.RagEvaluationCase;
import com.example.teampilot.document.service.ChunkReranker;
import com.example.teampilot.document.service.HybridSearchService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RagRetrievalEvaluationService {

    private static final int CANDIDATE_K = 20;
    private static final int FINAL_K = 5;

    private final HybridSearchService hybridSearchService;
    private final ChunkReranker chunkReranker;

    public RagRetrievalEvaluationService(
            HybridSearchService hybridSearchService,
            ChunkReranker chunkReranker) {

        this.hybridSearchService = hybridSearchService;
        this.chunkReranker = chunkReranker;
    }

    public List<RagRetrievalEvaluationResult> evaluate(
            List<RagEvaluationCase> evaluationCases) {

        return evaluationCases.stream()
                .map(this::evaluateCase)
                .toList();
    }

    private RagRetrievalEvaluationResult evaluateCase(
            RagEvaluationCase evaluationCase) {

        DocumentSearchFilter filter =
                new DocumentSearchFilter(
                        evaluationCase.documentId(),
                        null
                );

        // Retrieve the same candidate set for both pipelines.
        List<HybridSearchResult> candidates =
                hybridSearchService.search(
                        evaluationCase.query(),
                        CANDIDATE_K,
                        CANDIDATE_K,
                        filter
                );

        // Pipeline A: Hybrid Search + RRF
        List<HybridSearchResult> rrfResults =
                candidates.stream()
                        .limit(FINAL_K)
                        .toList();

        // Pipeline B: Hybrid Search + RRF + Cross-Encoder
        List<HybridSearchResult> rerankedResults =
                chunkReranker.rerank(
                        evaluationCase.query(),
                        candidates,
                        FINAL_K
                );

        // Calculate RRF metrics at K = 1, 3 and 5.
        RetrievalMetrics.Result rrfAt1 =
                calculateMetrics(rrfResults, evaluationCase, 1);

        RetrievalMetrics.Result rrfAt3 =
                calculateMetrics(rrfResults, evaluationCase, 3);

        RetrievalMetrics.Result rrfAt5 =
                calculateMetrics(rrfResults, evaluationCase, 5);

        // Calculate cross-encoder metrics at K = 1, 3 and 5.
        RetrievalMetrics.Result rerankedAt1 =
                calculateMetrics(rerankedResults, evaluationCase, 1);

        RetrievalMetrics.Result rerankedAt3 =
                calculateMetrics(rerankedResults, evaluationCase, 3);

        RetrievalMetrics.Result rerankedAt5 =
                calculateMetrics(rerankedResults, evaluationCase, 5);

        return new RagRetrievalEvaluationResult(
                evaluationCase.name(),
                evaluationCase.query(),

                rrfResults.stream()
                        .map(HybridSearchResult::chunkIndex)
                        .toList(),

                rerankedResults.stream()
                        .map(HybridSearchResult::chunkIndex)
                        .toList(),

                rrfAt1,
                rrfAt3,
                rrfAt5,

                rerankedAt1,
                rerankedAt3,
                rerankedAt5
        );
    }

    private RetrievalMetrics.Result calculateMetrics(
            List<HybridSearchResult> results,
            RagEvaluationCase evaluationCase,
            int k) {

        return RetrievalMetrics.calculate(
                results,
                evaluationCase.relevantChunkIndexes(),
                k
        );
    }

    public RagEvaluationReport evaluateAndSummarize(String documentId) {

        List<RagEvaluationCase> cases =
                RagEvaluationDataset.resumeCases(documentId);

        if (cases.isEmpty()) {
            throw new IllegalArgumentException(
                    "Evaluation dataset cannot be empty"
            );
        }

        List<RagRetrievalEvaluationResult> results = evaluate(cases);

        return new RagEvaluationReport(
                results,

                new RagEvaluationReport.MetricsSummary(
                        average(results, r -> r.rrfAt5().recallAtK()),
                        average(results, r -> r.rrfAt5().precisionAtK()),
                        average(results, r -> r.rrfAt5().reciprocalRank())
                ),

                new RagEvaluationReport.MetricsSummary(
                        average(results, r -> r.rerankedAt5().recallAtK()),
                        average(results, r -> r.rerankedAt5().precisionAtK()),
                        average(results, r -> r.rerankedAt5().reciprocalRank())
                )
        );
    }

    private double average(
            List<RagRetrievalEvaluationResult> results,
            java.util.function.ToDoubleFunction<RagRetrievalEvaluationResult> metric) {

        return results.stream()
                .mapToDouble(metric)
                .average()
                .orElse(0.0);
    }
}
