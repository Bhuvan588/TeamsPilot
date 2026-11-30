package com.example.teampilot.intelligence.controller;

import com.example.teampilot.intelligence.model.UnifiedContext;
import com.example.teampilot.intelligence.service.UnifiedContextBuilder;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestController
@RequestMapping("/api/v1/intelligence")
public class UnifiedContextController {

    private final UnifiedContextBuilder contextBuilder;

    public UnifiedContextController(
            UnifiedContextBuilder contextBuilder) {
        this.contextBuilder = contextBuilder;
    }

    @GetMapping("/context")
    public UnifiedContext buildContext(
            @RequestParam String personId,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            Instant from,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            Instant to,

            @RequestParam String query) {

        return contextBuilder.build(personId, from, to, query);
    }
}