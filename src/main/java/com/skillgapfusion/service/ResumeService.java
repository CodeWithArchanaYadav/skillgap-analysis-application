package com.skillgapfusion.service;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
//import org.apache.poi.hwpf.HWPFDocument;
//import org.apache.poi.hwpf.extractor.WordExtractor;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Set;

@Service
public class ResumeService {

    private static final long    MAX_FILE_BYTES  = 8 * 1024 * 1024L; // 8 MB
    private static final Set<String> ALLOWED_EXTS = Set.of(".pdf", ".docx", ".txt", ".md");

    public String extractText(MultipartFile file) {
        // ── Validate presence ────────────────────────────────────────────────
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please choose a resume file before uploading.");
        }

        // ── Validate size ────────────────────────────────────────────────────
        if (file.getSize() > MAX_FILE_BYTES) {
            throw new IllegalArgumentException(
                    String.format("File is too large (%.1f MB). Maximum allowed size is 8 MB.",
                            file.getSize() / (1024.0 * 1024.0)));
        }

        // ── Validate type ────────────────────────────────────────────────────
        String filename = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase(Locale.ROOT);
        String ext = filename.contains(".") ? filename.substring(filename.lastIndexOf('.')) : "";
        if (!ALLOWED_EXTS.contains(ext)) {
            throw new IllegalArgumentException(
                    "Unsupported file type '" + ext + "'. Please upload a PDF, DOC, DOCX, TXT, or MD file.");
        }

        try {
            return switch (ext) {
                case ".pdf"  -> readPdf(file);
                case ".docx" -> readDocx(file);
               // case ".doc"  -> readDoc(file);
                default      -> new String(file.getBytes(), StandardCharsets.UTF_8);
            };
        } catch (IOException ex) {
            throw new IllegalArgumentException("Could not read this resume file. The file may be corrupted — please try another file.");
        }
    }

    private String readPdf(MultipartFile file) throws IOException {
        try (PDDocument document = PDDocument.load(file.getInputStream())) {
            return new PDFTextStripper().getText(document);
        }
    }

    private String readDocx(MultipartFile file) throws IOException {
        try (XWPFDocument document = new XWPFDocument(file.getInputStream());
             XWPFWordExtractor extractor = new XWPFWordExtractor(document)) {
            return extractor.getText();
        }
    }

    /* private String readDoc(MultipartFile file) throws IOException {
        try (HWPFDocument document = new HWPFDocument(file.getInputStream());
             WordExtractor extractor = new WordExtractor(document)) {
            return extractor.getText();
        }
    }*/
}
