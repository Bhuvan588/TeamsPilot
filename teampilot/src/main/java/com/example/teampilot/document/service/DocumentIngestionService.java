package com.example.teampilot.document.service;

import com.example.teampilot.document.extractor.DocumentTextExtractor;
import com.example.teampilot.document.model.ExtractedDocument;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

@Service
public class DocumentIngestionService {

    private final DocumentTextExtractor textExtractor;

    public DocumentIngestionService(DocumentTextExtractor textExtractor) {
        this.textExtractor = textExtractor;
    }

    // Existing REST upload flow
    public ExtractedDocument ingest(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please upload a valid document"
            );
        }

        if (file.getSize() > 10 * 1024 * 1024) {
            throw new IllegalArgumentException(
                    "File size cannot exceed 10 MB"
            );
        }

        try (InputStream inputStream = file.getInputStream()) {
            return ingest(inputStream, file.getOriginalFilename());

        } catch (IOException e) {
            throw new RuntimeException(
                    "Unable to read uploaded document", e
            );
        }
    }

    // Reusable ingestion flow for Teams and other integrations
    public ExtractedDocument ingest(
            InputStream inputStream,
            String filename) {

        if (inputStream == null) {
            throw new IllegalArgumentException(
                    "Document input stream cannot be null"
            );
        }

        if (filename == null || filename.isBlank()) {
            throw new IllegalArgumentException(
                    "Document filename cannot be empty"
            );
        }

        return textExtractor.extract(inputStream, filename);

    }
}