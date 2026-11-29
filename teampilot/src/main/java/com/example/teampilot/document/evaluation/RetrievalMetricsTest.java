//package com.example.teampilot.document.evaluation;
//
//import com.example.teampilot.document.model.HybridSearchResult;
//import org.junit.jupiter.api.Test;
//
//import java.util.List;
//import java.util.Set;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//class RetrievalMetricsTest {
//
//    @Test
//    void shouldCalculateRetrievalMetrics() {
//
//        List<HybridSearchResult> results = List.of(
//                createResult(5),
//                createResult(2),
//                createResult(4),
//                createResult(3),
//                createResult(1)
//        );
//
//        Set<Integer> relevantChunks = Set.of(2, 3);
//
//        RetrievalMetrics.Result metrics =
//                RetrievalMetrics.calculate(
//                        results,
//                        relevantChunks,
//                        5
//                );
//
//        assertEquals(1.0, metrics.recallAtK());
//        assertEquals(0.4, metrics.precisionAtK());
//        assertEquals(0.5, metrics.reciprocalRank());
//    }
//
//    private HybridSearchResult createResult(int chunkIndex) {
//        return new HybridSearchResult(
//                "chunk-" + chunkIndex,
//                "Sample content",
//                "resume.pdf",
//                "document-123",
//                chunkIndex,
//                "GENERAL",
//                0.01
//        );
//    }
//}