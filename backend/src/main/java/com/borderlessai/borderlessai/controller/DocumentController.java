

package com.borderlessai.borderlessai.controller;

import com.borderlessai.borderlessai.model.Document;
import com.borderlessai.borderlessai.repository.DocumentRepository;
import com.borderlessai.borderlessai.service.GeminiService;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/documents")
@CrossOrigin(origins = "*")
public class DocumentController {

    private final DocumentRepository repository;
    private final GeminiService geminiService;

    private final Path uploadDirectory =
            Paths.get(System.getenv().getOrDefault("UPLOAD_DIR", "uploads")).toAbsolutePath().normalize();

    public DocumentController(
            DocumentRepository repository,
            GeminiService geminiService) throws IOException {

        this.repository = repository;
        this.geminiService = geminiService;

        Files.createDirectories(uploadDirectory);
    }

    @PostMapping("/upload")
    public Map<String, Object> uploadDocument(
            @RequestParam("file") MultipartFile file)
            throws IOException {

        if (file == null || file.isEmpty()) {
            throw new RuntimeException("Please select a file.");
        }

        if (file.getSize() > 10 * 1024 * 1024) {
            throw new RuntimeException("File size must be below 10 MB.");
        }

        String originalName = Paths.get(file.getOriginalFilename())
                .getFileName().toString();

        String extension = originalName.contains(".")
                ? originalName.substring(
                        originalName.lastIndexOf(".")).toLowerCase()
                : "";

        List<String> allowedExtensions = Arrays.asList(
                ".pdf", ".doc", ".docx",
                ".jpg", ".jpeg", ".png", ".xlsx"
        );

        if (!allowedExtensions.contains(extension)) {
            throw new RuntimeException("File type not allowed.");
        }

        String id = UUID.randomUUID().toString();
        String storedFileName = id + extension;

        Path targetPath = uploadDirectory.resolve(storedFileName);

        Files.copy(file.getInputStream(), targetPath);

        Document document = new Document(
                id,
                originalName,
                file.getSize(),
                extension,
                storedFileName,
                LocalDateTime.now()
        );

        repository.save(document);

        return createResponse(document);
    }

    @GetMapping
    public List<Map<String, Object>> getDocuments() {

        List<Document> documents = repository.findAll();

        List<Map<String, Object>> result = new ArrayList<>();

        for (Document document : documents) {
            result.add(createResponse(document));
        }

        return result;
    }

    @PostMapping("/{id}/analyze")
    public ResponseEntity<Map<String, Object>> analyzeDocument(
            @PathVariable String id) throws IOException {

        Optional<Document> optionalDocument =
                repository.findById(id);

        if (optionalDocument.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Document document = optionalDocument.get();

        if (!".pdf".equalsIgnoreCase(document.getType())) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", "AI analysis currently supports PDF files only.")
            );
        }

        Path filePath = uploadDirectory.resolve(
                document.getStoredFileName()).normalize();

        if (!filePath.startsWith(uploadDirectory)) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", "Invalid file path.")
            );
        }

        if (!Files.exists(filePath)) {
            return ResponseEntity.notFound().build();
        }

        String extractedText;

        try (PDDocument pdf = Loader.loadPDF(filePath.toFile())) {
            extractedText = new PDFTextStripper().getText(pdf);
        }

        if (extractedText == null || extractedText.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", "No readable text found in this PDF.")
            );
        }

        // Limit text sent to Gemini
        int maxLength = 25000;

        if (extractedText.length() > maxLength) {
            extractedText = extractedText.substring(0, maxLength);
        }

        String prompt = """
                You are an AI Global Compliance Analyst for BorderlessAI.

                Analyze the following uploaded document.

                Provide your response using these sections:

                1. Document Summary
                2. Important Rules and Regulations
                3. Potential Compliance Gaps
                4. Data Protection and Privacy Issues
                5. Legal and Regulatory Risks
                6. Recommended Actions

                If information is missing, clearly mention it.
                Do not invent laws or regulations.
                Mention that legal findings require official verification.

                DOCUMENT TEXT:
                """ + extractedText;

        List<Map<String, String>> history = List.of(
                Map.of(
                        "role", "user",
                        "text", prompt
                )
        );

        String analysis = geminiService.askGemini(history);

        Map<String, Object> response = new LinkedHashMap<>();

        response.put("documentId", document.getId());
        response.put("documentName", document.getName());
        response.put("extractedTextLength", extractedText.length());
        response.put("analysis", analysis);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> downloadDocument(
            @PathVariable String id) {

        Optional<Document> optionalDocument =
                repository.findById(id);

        if (optionalDocument.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Document document = optionalDocument.get();

        Path filePath = uploadDirectory.resolve(
                document.getStoredFileName()).normalize();

        if (!filePath.startsWith(uploadDirectory)) {
            return ResponseEntity.badRequest().build();
        }

        Resource resource = new FileSystemResource(filePath);

        if (!resource.exists()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" +
                                document.getName() + "\""
                )
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteDocument(
            @PathVariable String id) throws IOException {

        Optional<Document> optionalDocument =
                repository.findById(id);

        if (optionalDocument.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Document document = optionalDocument.get();

        Path filePath = uploadDirectory.resolve(
                document.getStoredFileName()).normalize();

        if (!filePath.startsWith(uploadDirectory)) {
            return ResponseEntity.badRequest().build();
        }

        Files.deleteIfExists(filePath);

        repository.delete(document);

        return ResponseEntity.ok(
                "Document deleted successfully!"
        );
    }

    private Map<String, Object> createResponse(Document document) {

        Map<String, Object> response = new LinkedHashMap<>();

        response.put("id", document.getId());
        response.put("name", document.getName());
        response.put("size", document.getSize());
        response.put("type", document.getType());
        response.put("date", document.getUploadDate().toString());

        return response;
    }
}
