
package com.example.teampilot.integration.teams.controller;

import com.example.teampilot.integration.teams.model.TeamsDocumentIngestionResult;
import com.example.teampilot.integration.teams.service.TeamsDocumentIngestionService;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/teams/documents")
public class TeamsDocumentIngestionController {

    private final TeamsDocumentIngestionService ingestionService;

    public TeamsDocumentIngestionController(
            TeamsDocumentIngestionService ingestionService) {
        this.ingestionService = ingestionService;
    }

    @PostMapping("/{documentId}/ingest")
    @ResponseStatus(HttpStatus.OK)
    public TeamsDocumentIngestionResult ingest(
            @PathVariable String documentId) {

        return ingestionService.ingest(documentId);
    }
}
