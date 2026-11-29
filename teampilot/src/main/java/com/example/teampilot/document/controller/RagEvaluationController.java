
package com.example.teampilot.document.controller;

import com.example.teampilot.document.evaluation.RagEvaluationReport;
import com.example.teampilot.document.evaluation.RagRetrievalEvaluationService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/documents")
public class RagEvaluationController {

    private final RagRetrievalEvaluationService evaluationService;

    public RagEvaluationController(
            RagRetrievalEvaluationService evaluationService) {
        this.evaluationService = evaluationService;
    }

    @GetMapping("/evaluation")
    public RagEvaluationReport evaluate(
            @RequestParam String documentId) {

        return evaluationService.evaluateAndSummarize(documentId);
    }
}
