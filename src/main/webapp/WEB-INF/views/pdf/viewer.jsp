<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="tr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>PDF Görüntüleyici - ${pdfInfo.fileName}</title>
    <style>
        * { box-sizing: border-box; margin: 0; padding: 0; }

        body {
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            background: #1a1a2e;
            color: #e0e0ff;
            display: flex;
            flex-direction: column;
            height: 100vh;
            overflow: hidden;
        }

        /* ── Toolbar ── */
        .toolbar {
            display: flex;
            align-items: center;
            justify-content: space-between;
            padding: 0 20px;
            height: 60px;
            background: #16213e;
            border-bottom: 1px solid rgba(255,255,255,0.1);
            flex-shrink: 0;
            gap: 12px;
            flex-wrap: wrap;
        }

        .toolbar-left {
            display: flex;
            align-items: center;
            gap: 12px;
            overflow: hidden;
        }

        .file-icon { font-size: 24px; flex-shrink: 0; }

        .file-info { overflow: hidden; }
        .file-name {
            font-weight: 600;
            font-size: 0.95rem;
            white-space: nowrap;
            overflow: hidden;
            text-overflow: ellipsis;
            max-width: 300px;
        }
        .file-meta {
            font-size: 0.75rem;
            color: #7070a0;
        }

        .toolbar-right {
            display: flex;
            align-items: center;
            gap: 10px;
            flex-shrink: 0;
        }

        .btn {
            display: inline-flex;
            align-items: center;
            gap: 6px;
            padding: 8px 18px;
            border: none;
            border-radius: 8px;
            font-size: 0.9rem;
            font-weight: 600;
            cursor: pointer;
            text-decoration: none;
            transition: all 0.2s;
        }
        .btn-download {
            background: linear-gradient(135deg, #e94560, #c23152);
            color: white;
        }
        .btn-download:hover { opacity: 0.85; transform: translateY(-1px); }

        .btn-print {
            background: rgba(255,255,255,0.1);
            color: #e0e0ff;
            border: 1px solid rgba(255,255,255,0.15);
        }
        .btn-print:hover { background: rgba(255,255,255,0.18); }

        .btn-fullscreen {
            background: rgba(255,255,255,0.1);
            color: #e0e0ff;
            border: 1px solid rgba(255,255,255,0.15);
        }
        .btn-fullscreen:hover { background: rgba(255,255,255,0.18); }

        .badge {
            padding: 3px 10px;
            border-radius: 20px;
            font-size: 0.75rem;
            font-weight: 600;
            background: rgba(13, 110, 253, 0.2);
            color: #6ea8fe;
            border: 1px solid rgba(13, 110, 253, 0.3);
        }

        /* ── PDF Viewer Area ── */
        .viewer-container {
            flex: 1;
            display: flex;
            flex-direction: column;
            overflow: hidden;
            position: relative;
        }

        /* Tab bar */
        .tab-bar {
            display: flex;
            background: #111827;
            border-bottom: 1px solid rgba(255,255,255,0.08);
            padding: 0 20px;
            flex-shrink: 0;
        }
        .tab {
            padding: 10px 20px;
            font-size: 0.85rem;
            cursor: pointer;
            border-bottom: 2px solid transparent;
            color: #7070a0;
            transition: color 0.2s, border-color 0.2s;
        }
        .tab.active {
            color: #e0e0ff;
            border-bottom-color: #e94560;
        }
        .tab:hover { color: #c0c0e0; }

        /* PDF embed */
        .pdf-frame {
            flex: 1;
            display: none;
            flex-direction: column;
        }
        .pdf-frame.active { display: flex; }

        #pdfEmbed {
            flex: 1;
            width: 100%;
            border: none;
            background: #2a2a3e;
        }

        /* Info panel */
        .info-panel {
            flex: 1;
            padding: 32px;
            overflow-y: auto;
            display: none;
        }
        .info-panel.active { display: block; }

        .info-grid {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
            gap: 16px;
            max-width: 800px;
        }
        .info-card {
            background: rgba(255,255,255,0.05);
            border: 1px solid rgba(255,255,255,0.1);
            border-radius: 12px;
            padding: 20px;
        }
        .info-card-label {
            font-size: 0.75rem;
            color: #7070a0;
            text-transform: uppercase;
            letter-spacing: 0.08em;
            margin-bottom: 8px;
        }
        .info-card-value {
            font-size: 1.1rem;
            font-weight: 600;
            color: #e0e0ff;
            word-break: break-all;
        }

        /* Status bar */
        .status-bar {
            background: #111827;
            border-top: 1px solid rgba(255,255,255,0.08);
            padding: 6px 20px;
            font-size: 0.75rem;
            color: #5050a0;
            display: flex;
            align-items: center;
            justify-content: space-between;
            flex-shrink: 0;
        }

        /* Loading overlay */
        .loading-overlay {
            position: absolute;
            inset: 0;
            background: #1a1a2e;
            display: flex;
            align-items: center;
            justify-content: center;
            flex-direction: column;
            gap: 16px;
            z-index: 10;
        }
        .loading-overlay.hidden { display: none; }
        .spinner {
            width: 40px; height: 40px;
            border: 4px solid rgba(255,255,255,0.1);
            border-top-color: #e94560;
            border-radius: 50%;
            animation: spin 0.8s linear infinite;
        }
        @keyframes spin { to { transform: rotate(360deg); } }

        /* Responsive */
        @media (max-width: 600px) {
            .file-name { max-width: 160px; }
            .btn span { display: none; }
        }
    </style>
</head>
<body>

<!-- ── Toolbar ── -->
<div class="toolbar">
    <div class="toolbar-left">
        <div class="file-icon">📄</div>
        <div class="file-info">
            <div class="file-name" title="${pdfInfo.fileName}">${pdfInfo.fileName}</div>
            <div class="file-meta">
                ${pdfInfo.fileSizeFormatted}
                <c:if test="${not empty pdfInfo.description}">
                    · ${pdfInfo.description}
                </c:if>
            </div>
        </div>
        <span class="badge">PDF</span>
    </div>

    <div class="toolbar-right">
        <button class="btn btn-print" onclick="printPdf()" title="Yazdır">
            🖨️ <span>Yazdır</span>
        </button>
        <button class="btn btn-fullscreen" onclick="toggleFullscreen()" title="Tam ekran">
            ⛶ <span>Tam Ekran</span>
        </button>
        <a href="${pageContext.request.contextPath}${downloadUrl}"
           class="btn btn-download"
           title="Bilgisayara indir"
           download="${pdfInfo.fileName}">
            ⬇️ <span>İndir</span>
        </a>
    </div>
</div>

<!-- ── Tab Bar ── -->
<div class="viewer-container" id="viewerContainer">

    <div class="tab-bar">
        <div class="tab active" onclick="switchTab('viewer', this)">👁 Görüntüle</div>
        <div class="tab" onclick="switchTab('info', this)">ℹ️ Bilgiler</div>
    </div>

    <!-- Loading overlay -->
    <div class="loading-overlay" id="loadingOverlay">
        <div class="spinner"></div>
        <div style="color:#7070a0; font-size:0.9rem;">PDF yükleniyor...</div>
    </div>

    <!-- PDF Frame -->
    <div class="pdf-frame active" id="tabViewer">
        <iframe id="pdfEmbed"
                src="${pageContext.request.contextPath}${viewUrl}"
                type="application/pdf"
                onload="onPdfLoaded()"
                onerror="onPdfError()">
            <p style="padding:20px; color:#e0e0ff;">
                Tarayıcınız PDF görüntülemeyi desteklemiyor.
                <a href="${pageContext.request.contextPath}${downloadUrl}"
                   style="color:#e94560;">PDF'i indirmek için tıklayın.</a>
            </p>
        </iframe>
    </div>

    <!-- Info Panel -->
    <div class="info-panel" id="tabInfo">
        <div class="info-grid">
            <div class="info-card">
                <div class="info-card-label">Dosya Adı</div>
                <div class="info-card-value">${pdfInfo.fileName}</div>
            </div>
            <div class="info-card">
                <div class="info-card-label">Dosya Boyutu</div>
                <div class="info-card-value">${pdfInfo.fileSizeFormatted}</div>
            </div>
            <c:if test="${not empty pdfInfo.description}">
            <div class="info-card">
                <div class="info-card-label">Açıklama</div>
                <div class="info-card-value">${pdfInfo.description}</div>
            </div>
            </c:if>
            <div class="info-card">
                <div class="info-card-label">Oturum Anahtarı</div>
                <div class="info-card-value" style="font-size:0.75rem; font-family:monospace;">
                    ${sessionKey}
                </div>
            </div>
            <div class="info-card">
                <div class="info-card-label">Görüntüleme URL</div>
                <div class="info-card-value" style="font-size:0.75rem;">
                    ${pageContext.request.contextPath}${viewUrl}
                </div>
            </div>
            <div class="info-card">
                <div class="info-card-label">İndirme URL</div>
                <div class="info-card-value" style="font-size:0.75rem;">
                    ${pageContext.request.contextPath}${downloadUrl}
                </div>
            </div>
        </div>
    </div>

</div>

<!-- ── Status Bar ── -->
<div class="status-bar">
    <span id="statusText">PDF yükleniyor...</span>
    <span>${pdfInfo.fileName} · ${pdfInfo.fileSizeFormatted}</span>
</div>

<script>
    function onPdfLoaded() {
        document.getElementById('loadingOverlay').classList.add('hidden');
        document.getElementById('statusText').textContent = 'PDF başarıyla yüklendi.';
    }

    function onPdfError() {
        document.getElementById('loadingOverlay').classList.add('hidden');
        document.getElementById('statusText').textContent = 'PDF yüklenirken hata oluştu.';
    }

    function switchTab(tabName, clickedTab) {
        // Tab buttons
        document.querySelectorAll('.tab').forEach(t => t.classList.remove('active'));
        clickedTab.classList.add('active');

        // Panels
        document.getElementById('tabViewer').classList.remove('active');
        document.getElementById('tabInfo').classList.remove('active');

        if (tabName === 'viewer') {
            document.getElementById('tabViewer').classList.add('active');
            document.getElementById('loadingOverlay').classList.add('hidden');
        } else {
            document.getElementById('tabInfo').classList.add('active');
        }
    }

    function printPdf() {
        var iframe = document.getElementById('pdfEmbed');
        try {
            iframe.contentWindow.focus();
            iframe.contentWindow.print();
        } catch (e) {
            // Fallback: open in new tab
            window.open('${pageContext.request.contextPath}${viewUrl}', '_blank');
        }
    }

    function toggleFullscreen() {
        var container = document.getElementById('viewerContainer');
        if (!document.fullscreenElement) {
            container.requestFullscreen && container.requestFullscreen();
        } else {
            document.exitFullscreen && document.exitFullscreen();
        }
    }

    // Timeout: 10 sn sonra hala yüklenmediyse mesaj göster
    setTimeout(function() {
        var overlay = document.getElementById('loadingOverlay');
        if (!overlay.classList.contains('hidden')) {
            document.getElementById('statusText').textContent =
                'PDF yüklemesi uzun sürüyor. Lütfen bekleyin veya indirip açın.';
        }
    }, 10000);
</script>

</body>
</html>
