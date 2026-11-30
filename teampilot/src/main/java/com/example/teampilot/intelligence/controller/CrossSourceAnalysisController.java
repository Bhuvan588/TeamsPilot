
package com.example.teampilot.intelligence.controller;

import com.example.teampilot.intelligence.model.CrossSourceAnalysis;
import com.example.teampilot.intelligence.model.UnifiedContext;
import com.example.teampilot.intelligence.service.CrossSourceAnalysisService;
import com.example.teampilot.intelligence.service.UnifiedContextBuilder;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestController
@RequestMapping("/api/v1/intelligence")
public class CrossSourceAnalysisController {

    private final UnifiedContextBuilder contextBuilder;
    private final CrossSourceAnalysisService analysisService;

    public CrossSourceAnalysisController(
            UnifiedContextBuilder contextBuilder,
            CrossSourceAnalysisService analysisService) {

        this.contextBuilder = contextBuilder;
        this.analysisService = analysisService;
    }

    @GetMapping("/analyze")
    public CrossSourceAnalysis analyze(
            @RequestParam String personId,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            Instant from,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            Instant to,

            @RequestParam String query) {

        UnifiedContext context = contextBuilder.build(
                personId,
                from,
                to,
                query
        );

        return analysisService.analyze(context);
    }
}
