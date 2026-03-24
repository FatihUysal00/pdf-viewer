package com.pdfviewer.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * PDF verisini doğrulayan servis.
 * Gelen byte array'in gerçekten PDF formatında olup olmadığını kontrol eder.
 */
@Service
public class PdfValidationService {

    private static final Logger logger = LoggerFactory.getLogger(PdfValidationService.class);

    /** PDF magic bytes: %PDF */
    private static final byte[] PDF_MAGIC_BYTES = {0x25, 0x50, 0x44, 0x46}; // %PDF

    /** Maksimum kabul edilen dosya boyutu: 50 MB */
    private static final long MAX_FILE_SIZE = 50 * 1024 * 1024L;

    /** Minimum dosya boyutu: 100 bytes (geçerli bir PDF için minimum) */
    private static final int MIN_FILE_SIZE = 100;

    /**
     * Verilen byte array'in geçerli bir PDF olup olmadığını kontrol eder.
     *
     * @param pdfData Kontrol edilecek byte array
     * @return true: geçerli PDF, false: geçersiz
     */
    public boolean isValidPdf(byte[] pdfData) {
        if (pdfData == null) {
            logger.warn("PDF validation failed: data is null");
            return false;
        }

        if (pdfData.length < MIN_FILE_SIZE) {
            logger.warn("PDF validation failed: data too small ({} bytes)", pdfData.length);
            return false;
        }

        if (pdfData.length > MAX_FILE_SIZE) {
            logger.warn("PDF validation failed: data too large ({} bytes)", pdfData.length);
            return false;
        }

        if (!hasPdfMagicBytes(pdfData)) {
            logger.warn("PDF validation failed: missing PDF magic bytes");
            return false;
        }

        logger.debug("PDF validation passed: {} bytes", pdfData.length);
        return true;
    }

    /**
     * Dosyanın ilk 4 byte'ını kontrol ederek PDF signature'ı doğrular.
     */
    private boolean hasPdfMagicBytes(byte[] data) {
        if (data.length < PDF_MAGIC_BYTES.length) {
            return false;
        }
        for (int i = 0; i < PDF_MAGIC_BYTES.length; i++) {
            if (data[i] != PDF_MAGIC_BYTES[i]) {
                return false;
            }
        }
        return true;
    }

    /**
     * Dosya adının .pdf uzantısına sahip olup olmadığını kontrol eder.
     */
    public boolean hasValidExtension(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return false;
        }
        return fileName.toLowerCase().endsWith(".pdf");
    }

    /**
     * Dosya adını temizler ve güvenli hale getirir (path traversal önlemi).
     */
    public String sanitizeFileName(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return "document.pdf";
        }
        // Önce path separator'larla ayrılmış son parçayı al (/ ve \ için)
        String sanitized = fileName;
        int lastSlash = Math.max(sanitized.lastIndexOf('/'), sanitized.lastIndexOf('\\'));
        if (lastSlash >= 0) {
            sanitized = sanitized.substring(lastSlash + 1);
        }
        // ".." path traversal dizilerini kaldır
        sanitized = sanitized.replace("..", "");
        // Tehlikeli karakterleri _ ile değiştir
        sanitized = sanitized.replaceAll("[/\\\\:*?\"<>|]", "_");
        // Başta/sonda nokta ve boşluk bırakma
        sanitized = sanitized.replaceAll("^[.\\s]+|[.\\s]+$", "");
        // Boşsa varsayılan isim ver
        if (sanitized.isEmpty()) {
            sanitized = "document";
        }
        // .pdf uzantısı yoksa ekle
        if (!sanitized.toLowerCase().endsWith(".pdf")) {
            sanitized = sanitized + ".pdf";
        }
        return sanitized;
    }

    public long getMaxFileSize() {
        return MAX_FILE_SIZE;
    }
}
