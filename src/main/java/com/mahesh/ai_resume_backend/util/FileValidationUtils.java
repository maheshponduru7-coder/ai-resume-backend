package com.mahesh.ai_resume_backend.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

import org.springframework.web.multipart.MultipartFile;

/**
 * Utility methods for validating uploaded PDF resume files and sanitizing filenames.
 */
public final class FileValidationUtils {

    public static final long MAX_PDF_SIZE_BYTES = 5L * 1024L * 1024L;
    private static final byte[] PDF_MAGIC_HEADER = "%PDF-".getBytes(StandardCharsets.US_ASCII);

    private FileValidationUtils() {
    }

    /**
     * Validates that an uploaded MultipartFile is a non-empty PDF within the 5 MB limit
     * with a valid filename, PDF content type, and %PDF- magic header bytes.
     */
    public static void validatePdfUpload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Uploaded file cannot be empty.");
        }

        if (file.getSize() > MAX_PDF_SIZE_BYTES) {
            throw new IllegalArgumentException("Uploaded PDF exceeds the maximum allowed size of 5 MB.");
        }

        String sanitizedName = sanitizeFileName(file.getOriginalFilename());
        if (sanitizedName == null || !sanitizedName.toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            throw new IllegalArgumentException("Invalid file type. Only .pdf files are permitted.");
        }

        String contentType = file.getContentType();
        if (contentType != null && !contentType.isBlank()) {
            String normalizedType = contentType.trim().toLowerCase(Locale.ROOT);
            boolean validMime = normalizedType.equals("application/pdf")
                    || normalizedType.equals("application/x-pdf")
                    || normalizedType.equals("application/octet-stream");
            if (!validMime) {
                throw new IllegalArgumentException("Unsupported file content type. Expected application/pdf.");
            }
        }

        try (InputStream is = file.getInputStream()) {
            byte[] header = new byte[PDF_MAGIC_HEADER.length];
            int bytesRead = is.readNBytes(header, 0, PDF_MAGIC_HEADER.length);
            if (bytesRead < PDF_MAGIC_HEADER.length) {
                throw new IllegalArgumentException("Invalid or corrupted PDF file.");
            }
            for (int i = 0; i < PDF_MAGIC_HEADER.length; i++) {
                if (header[i] != PDF_MAGIC_HEADER[i]) {
                    throw new IllegalArgumentException("Invalid PDF file signature. File content is not a valid PDF.");
                }
            }
        } catch (IOException e) {
            throw new IllegalArgumentException("Unable to read uploaded PDF file.");
        }
    }

    /**
     * Sanitizes a filename or display name by removing path traversal segments,
     * directory separators, control characters, and unsafe markup characters.
     */
    public static String sanitizeFileName(String rawName) {
        if (rawName == null) {
            return null;
        }
        String cleaned = rawName.replace('\0', ' ')
                .replaceAll("[\\r\\n\\t]", " ")
                .trim();

        // Strip directory prefixes if present
        int lastSlash = Math.max(cleaned.lastIndexOf('/'), cleaned.lastIndexOf('\\'));
        if (lastSlash >= 0 && lastSlash < cleaned.length() - 1) {
            cleaned = cleaned.substring(lastSlash + 1);
        }

        cleaned = cleaned.replace("..", "")
                .replaceAll("[<>:\"|?*\\\\/]", "")
                .trim();

        if (cleaned.length() > 255) {
            cleaned = cleaned.substring(0, 255);
        }
        return cleaned;
    }
}
