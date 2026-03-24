package com.pdfviewer.scheduler;

import com.pdfviewer.service.PdfStorageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Zamanlanmış görev: Her 10 dakikada bir süresi dolmuş PDF kayıtlarını
 * memory'den temizler.
 *
 * TTL (Time-To-Live) süresi PdfStorageService içinde tanımlıdır (varsayılan 30 dk).
 * Bu görev TTL'i dolmuş tüm kayıtları periyodik olarak tarayıp siler.
 */
@Component
public class PdfCleanupScheduler {

    private static final Logger logger = LoggerFactory.getLogger(PdfCleanupScheduler.class);

    @Autowired
    private PdfStorageService pdfStorageService;

    /**
     * Her 10 dakikada bir çalışır (600.000 ms).
     * fixedDelay: bir çalışma bitmeden sonraki başlamaz.
     * initialDelay: uygulama ayağa kalktıktan 1 dakika sonra ilk çalışma başlar.
     */
    @Scheduled(fixedDelay = 600_000, initialDelay = 60_000)
    public void cleanupExpiredPdfs() {
        logger.info("PDF cleanup görevi başladı...");

        int removedCount = pdfStorageService.removeExpiredEntries();

        if (removedCount > 0) {
            logger.info("PDF cleanup tamamlandı: {} adet süresi dolmuş kayıt silindi.", removedCount);
        } else {
            logger.debug("PDF cleanup tamamlandı: Silinecek süresi dolmuş kayıt bulunamadı.");
        }
    }
}
