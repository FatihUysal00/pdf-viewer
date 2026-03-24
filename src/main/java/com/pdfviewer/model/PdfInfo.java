package com.pdfviewer.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * PDF dosyası bilgilerini taşıyan model.
 * Session'da saklanan PDF'in meta verilerini içerir.
 */
public class PdfInfo {

    @JsonProperty("sessionKey")
    private String sessionKey;

    @JsonProperty("fileName")
    private String fileName;

    @JsonProperty("description")
    private String description;

    @JsonProperty("fileSize")
    private long fileSize;

    @JsonProperty("uploadedAt")
    private long uploadedAt;

    // ====== Constructors ======

    public PdfInfo() {
    }

    public PdfInfo(String sessionKey, String fileName, String description, long fileSize) {
        this.sessionKey = sessionKey;
        this.fileName = fileName;
        this.description = description;
        this.fileSize = fileSize;
        this.uploadedAt = System.currentTimeMillis();
    }

    // ====== Getters & Setters ======

    public String getSessionKey() {
        return sessionKey;
    }

    public void setSessionKey(String sessionKey) {
        this.sessionKey = sessionKey;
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

    public long getFileSize() {
        return fileSize;
    }

    public void setFileSize(long fileSize) {
        this.fileSize = fileSize;
    }

    public long getUploadedAt() {
        return uploadedAt;
    }

    public void setUploadedAt(long uploadedAt) {
        this.uploadedAt = uploadedAt;
    }

    public String getFileSizeFormatted() {
        if (fileSize < 1024) return fileSize + " B";
        else if (fileSize < 1024 * 1024) return String.format("%.1f KB", fileSize / 1024.0);
        else return String.format("%.1f MB", fileSize / (1024.0 * 1024));
    }
}
