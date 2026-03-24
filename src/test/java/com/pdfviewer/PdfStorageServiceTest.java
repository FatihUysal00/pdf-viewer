package com.pdfviewer;

import com.pdfviewer.model.PdfInfo;
import com.pdfviewer.service.PdfStorageService;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * PdfStorageService için birim testleri.
 */
public class PdfStorageServiceTest {

    private PdfStorageService storageService;

    /** Minimum geçerli PDF simülasyonu */
    private static byte[] makeFakePdf(int size) {
        byte[] data = new byte[size];
        data[0] = 0x25; data[1] = 0x50; data[2] = 0x44; data[3] = 0x46;
        return data;
    }

    @Before
    public void setUp() {
        storageService = new PdfStorageService();
    }

    @Test
    public void testStorePdfReturnsKey() {
        byte[] pdf = makeFakePdf(200);
        String key = storageService.storePdf(pdf, "test.pdf", "Test açıklaması");
        assertNotNull("Session key null olmamalı", key);
        assertFalse("Session key boş olmamalı", key.isEmpty());
    }

    @Test
    public void testStoredPdfCanBeRetrieved() {
        byte[] pdf = makeFakePdf(500);
        String key = storageService.storePdf(pdf, "belge.pdf", null);

        byte[] retrieved = storageService.getPdfData(key);
        assertNotNull("PDF geri alınabilmeli", retrieved);
        assertArrayEquals("Geri alınan PDF orijinal ile aynı olmalı", pdf, retrieved);
    }

    @Test
    public void testGetPdfInfo() {
        byte[] pdf = makeFakePdf(1024);
        String key = storageService.storePdf(pdf, "info-test.pdf", "Açıklama");

        PdfInfo info = storageService.getPdfInfo(key);
        assertNotNull("Info null olmamalı", info);
        assertEquals("Dosya adı eşleşmeli", "info-test.pdf", info.getFileName());
        assertEquals("Dosya boyutu eşleşmeli", 1024L, info.getFileSize());
        assertEquals("Açıklama eşleşmeli", "Açıklama", info.getDescription());
        assertEquals("Session key eşleşmeli", key, info.getSessionKey());
    }

    @Test
    public void testExistsReturnsTrueForStoredKey() {
        byte[] pdf = makeFakePdf(200);
        String key = storageService.storePdf(pdf, "mevcut.pdf", null);
        assertTrue("Mevcut key exists() ile bulunmalı", storageService.exists(key));
    }

    @Test
    public void testExistsReturnsFalseForUnknownKey() {
        assertFalse("Bilinmeyen key exists() false dönmeli",
                storageService.exists("bilinmeyen-key-123"));
    }

    @Test
    public void testRemove() {
        byte[] pdf = makeFakePdf(200);
        String key = storageService.storePdf(pdf, "silinecek.pdf", null);
        assertTrue(storageService.exists(key));

        storageService.remove(key);

        assertFalse("Silinen key artık bulunamaz", storageService.exists(key));
        assertNull("Silinen key için veri null dönmeli", storageService.getPdfData(key));
    }

    @Test
    public void testGetPdfDataForNonExistentKey() {
        assertNull("Olmayan key için null dönmeli",
                storageService.getPdfData("olmayan-key-xyz"));
    }

    @Test
    public void testGetPdfInfoForNonExistentKey() {
        assertNull("Olmayan key için info null dönmeli",
                storageService.getPdfInfo("olmayan-key-xyz"));
    }

    @Test
    public void testNullKeyHandling() {
        assertNull(storageService.getPdfData(null));
        assertNull(storageService.getPdfInfo(null));
        assertFalse(storageService.exists(null));
    }

    @Test
    public void testMultiplePdfsStoredWithUniqueKeys() {
        byte[] pdf1 = makeFakePdf(100);
        byte[] pdf2 = makeFakePdf(200);

        String key1 = storageService.storePdf(pdf1, "dosya1.pdf", null);
        String key2 = storageService.storePdf(pdf2, "dosya2.pdf", null);

        assertNotEquals("İki farklı PDF farklı key almalı", key1, key2);
        assertEquals(100L, storageService.getPdfInfo(key1).getFileSize());
        assertEquals(200L, storageService.getPdfInfo(key2).getFileSize());
    }

    @Test
    public void testFileSizeFormatted() {
        byte[] pdf = makeFakePdf(1536); // 1.5 KB
        String key = storageService.storePdf(pdf, "boyut.pdf", null);
        PdfInfo info = storageService.getPdfInfo(key);

        String formatted = info.getFileSizeFormatted();
        assertNotNull(formatted);
        assertTrue("Boyut formatlanmış olmalı",
                formatted.contains("KB") || formatted.contains("B") || formatted.contains("MB"));
    }
}
