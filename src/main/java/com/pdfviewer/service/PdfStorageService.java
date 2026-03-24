package com.pdfviewer.service;

import com.pdfviewer.model.PdfInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * PDF verilerini geçici olarak bellekte saklayan servis.
 *
 * NOT: Bu uygulama PDF verilerini in-memory (RAM) olarak tutar.
 * Production ortamında Redis veya veritabanı kullanılması önerilir.
 * Her entry için TTL (Time-To-Live) uygulanmıştır.
 *
 * Temizleme iki kanaldan tetiklenir:
 *   1. storePdf() çağrısında anlık temizleme (küçük koruma)
 *   2. PdfCleanupScheduler tarafından her 10 dakikada bir periyodik temizleme
 */
@Service
public class PdfStorageService {

    private static final Logger logger = LoggerFactory.getLogger(PdfStorageService.class);

    /** PDF verilerini tutan harita: sessionKey -> byte[] */
    private final Map<String, byte[]> pdfDataStore = new ConcurrentHashMap<>();

    /** PDF meta verilerini tutan harita: sessionKey -> PdfInfo */
    private final Map<String, PdfInfo> pdfInfoStore = new ConcurrentHashMap<>();

    /** Maksimum saklama süresi: 30 dakika (milisaniye) */
    private static final long MAX_AGE_MS = 30 * 60 * 1000L;

    /**
     * PDF verisini bellekte saklar ve bir sessionKey döner.
     *
     * @param pdfData     PDF byte array
     * @param fileName    Dosya adı
     * @param description Açıklama (isteğe bağlı)
     * @return Oluşturulan benzersiz sessionKey
     */
    public String storePdf(byte[] pdfData, String fileName, String description) {
        // Yeni kayıt öncesi anlık temizlik (küçük bir güvence)
        removeExpiredEntries();

        String sessionKey = UUID.randomUUID().toString();
        pdfDataStore.put(sessionKey, pdfData);
        pdfInfoStore.put(sessionKey, new PdfInfo(sessionKey, fileName, description, pdfData.length));

        logger.info("PDF stored: key={}, fileName={}, size={} bytes", sessionKey, fileName, pdfData.length);
        return sessionKey;
    }

    /**
     * sessionKey ile PDF verisini getirir.
     *
     * @param sessionKey Daha önce üretilen anahtar
     * @return PDF byte array veya null (bulunamazsa)
     */
    public byte[] getPdfData(String sessionKey) {
        if (sessionKey == null || sessionKey.isEmpty()) {
            return null;
        }
        PdfInfo info = pdfInfoStore.get(sessionKey);
        if (info == null) {
            logger.warn("PDF not found for key: {}", sessionKey);
            return null;
        }
        if (isExpired(info)) {
            remove(sessionKey);
            logger.warn("PDF expired for key: {}", sessionKey);
            return null;
        }
        return pdfDataStore.get(sessionKey);
    }

    /**
     * sessionKey ile PDF meta bilgilerini getirir.
     *
     * @param sessionKey Daha önce üretilen anahtar
     * @return PdfInfo veya null
     */
    public PdfInfo getPdfInfo(String sessionKey) {
        if (sessionKey == null || sessionKey.isEmpty()) {
            return null;
        }
        PdfInfo info = pdfInfoStore.get(sessionKey);
        if (info != null && isExpired(info)) {
            remove(sessionKey);
            return null;
        }
        return info;
    }

    /**
     * Belirtilen key'i storage'dan siler.
     */
    public void remove(String sessionKey) {
        pdfDataStore.remove(sessionKey);
        pdfInfoStore.remove(sessionKey);
        logger.info("PDF removed: key={}", sessionKey);
    }

    /**
     * Key'in mevcut olup olmadığını kontrol eder.
     */
    public boolean exists(String sessionKey) {
        return getPdfInfo(sessionKey) != null;
    }

    /**
     * Süresi dolmuş tüm PDF kayıtlarını memory'den temizler.
     * PdfCleanupScheduler tarafından her 10 dakikada bir çağrılır.
     *
     * @return Silinen kayıt sayısı
     */
    public int removeExpiredEntries() {
        List<String> expiredKeys = new ArrayList<>();

        for (Map.Entry<String, PdfInfo> entry : pdfInfoStore.entrySet()) {
            if (isExpired(entry.getValue())) {
                expiredKeys.add(entry.getKey());
            }
        }

        for (String key : expiredKeys) {
            pdfDataStore.remove(key);
            pdfInfoStore.remove(key);
            logger.debug("Expired PDF cleaned up by scheduler: key={}", key);
        }

        return expiredKeys.size();
    }

    /**
     * Mevcut toplam kayıt sayısını döner (izleme/logging için).
     */
    public int getStoredCount() {
        return pdfInfoStore.size();
    }

    // ====== Private Helpers ======

    private boolean isExpired(PdfInfo info) {
        return (System.currentTimeMillis() - info.getUploadedAt()) > MAX_AGE_MS;
    }
}
