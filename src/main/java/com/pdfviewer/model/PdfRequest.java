package com.pdfviewer.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * REST API'den byte array olarak PDF verisi almak için kullanılan istek modeli.
 * Dış proje bu model ile PDF verisini JSON body içinde gönderir.
 */
public class PdfRequest {

    /**
     * PDF dosyasının byte array verisi (Base64 encoded JSON üzerinden gelir,
     * Jackson otomatik olarak byte[] <-> Base64 dönüşümünü yapar)
     */
    @JsonProperty("pdfData")
    private byte[] pdfData;

    /**
     * PDF dosyasının adı (indirme sırasında kullanılır)
     */
    @JsonProperty("fileName")
    private String fileName;

    /**
     * İsteğe bağlı açıklama
     */
    @JsonProperty("description")
    private String description;

    // ====== Constructors ======

    public PdfRequest() {
    }

    public PdfRequest(byte[] pdfData, String fileName) {
        this.pdfData = pdfData;
        this.fileName = fileName;
    }

    public PdfRequest(byte[] pdfData, String fileName, String description) {
        this.pdfData = pdfData;
        this.fileName = fileName;
        this.description = description;
    }

    // ====== Getters & Setters ======

    public byte[] getPdfData() {
        return pdfData;
    }

    public void setPdfData(byte[] pdfData) {
        this.pdfData = pdfData;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return "PdfRequest{" +
                "fileName='" + fileName + '\'' +
                ", description='" + description + '\'' +
                ", dataSize=" + (pdfData != null ? pdfData.length : 0) + " bytes" +
                '}';
    }
}
