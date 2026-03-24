package com.pdfviewer;

import com.pdfviewer.service.PdfValidationService;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * PdfValidationService için birim testleri.
 */
public class PdfValidationServiceTest {

    private PdfValidationService validationService;

    @Before
    public void setUp() {
        validationService = new PdfValidationService();
    }

    @Test
    public void testValidPdf() {
        // %PDF magic bytes ile başlayan geçerli bir PDF simülasyonu
        byte[] validPdf = new byte[200];
        validPdf[0] = 0x25; // %
        validPdf[1] = 0x50; // P
        validPdf[2] = 0x44; // D
        validPdf[3] = 0x46; // F
        assertTrue("Geçerli PDF kabul edilmeli", validationService.isValidPdf(validPdf));
    }

    @Test
    public void testNullData() {
        assertFalse("Null veri reddedilmeli", validationService.isValidPdf(null));
    }

    @Test
    public void testEmptyData() {
        assertFalse("Boş byte array reddedilmeli", validationService.isValidPdf(new byte[0]));
    }

    @Test
    public void testTooSmallData() {
        byte[] tinyData = new byte[50]; // MIN_FILE_SIZE = 100
        assertFalse("Çok küçük veri reddedilmeli", validationService.isValidPdf(tinyData));
    }

    @Test
    public void testInvalidMagicBytes() {
        byte[] notPdf = new byte[200];
        notPdf[0] = 0x00;
        notPdf[1] = 0x01;
        notPdf[2] = 0x02;
        notPdf[3] = 0x03;
        assertFalse("Geçersiz magic byte'lar reddedilmeli", validationService.isValidPdf(notPdf));
    }

    @Test
    public void testSanitizeFileName_Normal() {
        assertEquals("rapor.pdf", validationService.sanitizeFileName("rapor.pdf"));
    }

    @Test
    public void testSanitizeFileName_AddExtension() {
        assertEquals("rapor.pdf", validationService.sanitizeFileName("rapor"));
    }

    @Test
    public void testSanitizeFileName_Null() {
        assertEquals("document.pdf", validationService.sanitizeFileName(null));
    }

    @Test
    public void testSanitizeFileName_PathTraversal() {
        String result = validationService.sanitizeFileName("../../../etc/passwd.pdf");
        assertFalse("Path traversal '..' temizlenmeli", result.contains(".."));
        assertTrue("Sonuç .pdf ile bitmeli", result.endsWith(".pdf"));
    }

    @Test
    public void testSanitizeFileName_DangerousChars() {
        String result = validationService.sanitizeFileName("file<>:\"/\\|?*.pdf");
        assertFalse(result.contains("<"));
        assertFalse(result.contains(">"));
        assertFalse(result.contains(":"));
        assertTrue(result.endsWith(".pdf"));
    }

    @Test
    public void testHasValidExtension() {
        assertTrue(validationService.hasValidExtension("dosya.pdf"));
        assertTrue(validationService.hasValidExtension("dosya.PDF"));
        assertFalse(validationService.hasValidExtension("dosya.doc"));
        assertFalse(validationService.hasValidExtension(null));
        assertFalse(validationService.hasValidExtension(""));
    }
}
