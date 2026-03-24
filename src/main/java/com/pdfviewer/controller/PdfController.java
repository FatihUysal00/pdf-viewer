package com.pdfviewer.controller;

import com.pdfviewer.model.ApiResponse;
import com.pdfviewer.model.PdfInfo;
import com.pdfviewer.model.PdfRequest;
import com.pdfviewer.service.PdfStorageService;
import com.pdfviewer.service.PdfValidationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

/**
 * Ana PDF Controller.
 *
 * REST Endpoint'leri:
 *   POST /api/pdf/upload        - Dış projeden byte array PDF alır
 *   GET  /api/pdf/view/{key}    - PDF'i inline görüntülemek için byte döner
 *   GET  /api/pdf/download/{key}- PDF'i indirmek için byte döner
 *   GET  /api/pdf/info/{key}    - PDF meta bilgilerini döner
 *   DELETE /api/pdf/{key}       - PDF'i bellekten siler
 *
 * JSP View Endpoint'leri:
 *   GET  /pdf/viewer/{key}      - PDF görüntüleme sayfası
 */
@Controller
public class PdfController {

    private static final Logger logger = LoggerFactory.getLogger(PdfController.class);

    @Autowired
    private PdfStorageService pdfStorageService;

    @Autowired
    private PdfValidationService pdfValidationService;

    // =========================================================
    // REST API Endpoint'leri
    // =========================================================

    /**
     * Dış projeden byte array formatında PDF alır.
     *
     * Örnek istek (JSON):
     * POST /api/pdf/upload
     * Content-Type: application/json
     * {
     *   "pdfData": "<Base64 encoded PDF bytes>",
     *   "fileName": "rapor.pdf",
     *   "description": "Yıllık rapor"
     * }
     *
     * @return sessionKey içeren ApiResponse
     */
    @PostMapping(
            value = "/api/pdf/upload",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @ResponseBody
    public ResponseEntity<ApiResponse<PdfInfo>> uploadPdf(
            @RequestBody PdfRequest request,
            HttpServletRequest httpRequest) {

        logger.info("PDF upload request received: {}", request);

        // Veri kontrolü
        if (request.getPdfData() == null || request.getPdfData().length == 0) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("PDF verisi boş olamaz.", "EMPTY_DATA"));
        }

        // PDF doğrulama
        if (!pdfValidationService.isValidPdf(request.getPdfData())) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Geçersiz PDF formatı.", "INVALID_PDF"));
        }

        // Dosya adı temizleme
        String fileName = pdfValidationService.sanitizeFileName(request.getFileName());

        // Depolama
        String sessionKey = pdfStorageService.storePdf(
                request.getPdfData(),
                fileName,
                request.getDescription()
        );

        PdfInfo info = pdfStorageService.getPdfInfo(sessionKey);

        logger.info("PDF stored successfully: key={}, fileName={}", sessionKey, fileName);

        return ResponseEntity.ok(
                ApiResponse.success("PDF başarıyla yüklendi.", info)
        );
    }

    /**
     * PDF'i tarayıcıda inline görüntülemek için byte array döner.
     * Content-Disposition: inline  →  tarayıcı PDF'i görüntüler.
     *
     * GET /api/pdf/view/{sessionKey}
     */
    @GetMapping("/api/pdf/view/{sessionKey}")
    @ResponseBody
    public ResponseEntity<byte[]> viewPdf(@PathVariable("sessionKey") String sessionKey) {
        logger.debug("PDF view request: key={}", sessionKey);

        byte[] pdfData = pdfStorageService.getPdfData(sessionKey);
        PdfInfo info = pdfStorageService.getPdfInfo(sessionKey);

        if (pdfData == null || info == null) {
            return ResponseEntity.notFound().build();
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentLength(pdfData.length);
        // inline → tarayıcı PDF'i gösterir
        headers.add(HttpHeaders.CONTENT_DISPOSITION,
                "inline; filename=\"" + encodeFileName(info.getFileName()) + "\"");
        // Cache-Control
        headers.add(HttpHeaders.CACHE_CONTROL, "no-cache, no-store, must-revalidate");

        return new ResponseEntity<>(pdfData, headers, HttpStatus.OK);
    }

    /**
     * PDF'i kullanıcının bilgisayarına indirir.
     * Content-Disposition: attachment  →  tarayıcı dosyayı indirir.
     *
     * GET /api/pdf/download/{sessionKey}
     */
    @GetMapping("/api/pdf/download/{sessionKey}")
    @ResponseBody
    public ResponseEntity<byte[]> downloadPdf(@PathVariable("sessionKey") String sessionKey) {
        logger.info("PDF download request: key={}", sessionKey);

        byte[] pdfData = pdfStorageService.getPdfData(sessionKey);
        PdfInfo info = pdfStorageService.getPdfInfo(sessionKey);

        if (pdfData == null || info == null) {
            return ResponseEntity.notFound().build();
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentLength(pdfData.length);
        // attachment → tarayıcı dosyayı indirir
        headers.add(HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=\"" + encodeFileName(info.getFileName()) + "\"; " +
                "filename*=UTF-8''" + encodeFileNameRfc5987(info.getFileName()));
        headers.add(HttpHeaders.CACHE_CONTROL, "no-cache, no-store, must-revalidate");
        headers.add("X-File-Name", info.getFileName());
        headers.add("X-File-Size", String.valueOf(pdfData.length));

        return new ResponseEntity<>(pdfData, headers, HttpStatus.OK);
    }

    /**
     * PDF meta bilgilerini (dosya adı, boyut, tarih) döner.
     *
     * GET /api/pdf/info/{sessionKey}
     */
    @GetMapping(value = "/api/pdf/info/{sessionKey}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<ApiResponse<PdfInfo>> getPdfInfo(
            @PathVariable("sessionKey") String sessionKey) {

        PdfInfo info = pdfStorageService.getPdfInfo(sessionKey);

        if (info == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("PDF bulunamadı veya süresi doldu.", "NOT_FOUND"));
        }

        return ResponseEntity.ok(ApiResponse.success(info));
    }

    /**
     * PDF'i bellekten siler.
     *
     * DELETE /api/pdf/{sessionKey}
     */
    @DeleteMapping(value = "/api/pdf/{sessionKey}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<ApiResponse<Void>> deletePdf(
            @PathVariable("sessionKey") String sessionKey) {

        if (!pdfStorageService.exists(sessionKey)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("PDF bulunamadı.", "NOT_FOUND"));
        }

        pdfStorageService.remove(sessionKey);
        logger.info("PDF deleted: key={}", sessionKey);

        return ResponseEntity.ok(ApiResponse.success("PDF silindi.", null));
    }

    // =========================================================
    // JSP View Endpoint'leri
    // =========================================================

    /**
     * Ana sayfa
     */
    @GetMapping(value = {"/", "/index"})
    public String index() {
        return "index";
    }

    /**
     * PDF görüntüleme sayfası (JSP).
     * sessionKey ile PDF'i yükler ve viewer sayfasına model ekler.
     *
     * GET /pdf/viewer/{sessionKey}
     */
    @GetMapping("/pdf/viewer/{sessionKey}")
    public String viewerPage(@PathVariable("sessionKey") String sessionKey, Model model) {
        logger.debug("Viewer page request: key={}", sessionKey);

        PdfInfo info = pdfStorageService.getPdfInfo(sessionKey);

        if (info == null) {
            model.addAttribute("errorMessage", "PDF bulunamadı veya süresi doldu.");
            return "error/pdfNotFound";
        }

        model.addAttribute("pdfInfo", info);
        model.addAttribute("sessionKey", sessionKey);
        model.addAttribute("viewUrl", "/api/pdf/view/" + sessionKey);
        model.addAttribute("downloadUrl", "/api/pdf/download/" + sessionKey);

        return "pdf/viewer";
    }

    // =========================================================
    // Yardımcı Metodlar
    // =========================================================

    private String encodeFileName(String fileName) {
        try {
            return URLEncoder.encode(fileName, "UTF-8").replace("+", "%20");
        } catch (UnsupportedEncodingException e) {
            return fileName;
        }
    }

    private String encodeFileNameRfc5987(String fileName) {
        try {
            return URLEncoder.encode(fileName, "UTF-8")
                    .replace("+", "%20")
                    .replace("*", "%2A")
                    .replace("%7E", "~");
        } catch (UnsupportedEncodingException e) {
            return fileName;
        }
    }
}
