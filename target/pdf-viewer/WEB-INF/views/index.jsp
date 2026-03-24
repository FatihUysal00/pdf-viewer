<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="tr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>PDF Viewer - Ana Sayfa</title>
    <style>
        * { box-sizing: border-box; margin: 0; padding: 0; }
        body {
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            background: linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%);
            min-height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
            color: #fff;
        }
        .container {
            max-width: 800px;
            width: 90%;
            text-align: center;
        }
        .logo {
            font-size: 64px;
            margin-bottom: 24px;
        }
        h1 {
            font-size: 2.5rem;
            margin-bottom: 12px;
            background: linear-gradient(90deg, #e94560, #0f3460);
            -webkit-background-clip: text;
            -webkit-text-fill-color: transparent;
        }
        .subtitle {
            font-size: 1.1rem;
            color: #a0a0c0;
            margin-bottom: 48px;
        }
        .cards {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
            gap: 24px;
            margin-bottom: 48px;
        }
        .card {
            background: rgba(255,255,255,0.05);
            border: 1px solid rgba(255,255,255,0.1);
            border-radius: 16px;
            padding: 32px 24px;
            transition: transform 0.2s, background 0.2s;
        }
        .card:hover {
            transform: translateY(-4px);
            background: rgba(255,255,255,0.1);
        }
        .card-icon { font-size: 40px; margin-bottom: 16px; }
        .card h3 { font-size: 1.1rem; margin-bottom: 8px; color: #e0e0ff; }
        .card p { font-size: 0.9rem; color: #8080a0; line-height: 1.5; }
        .test-section {
            background: rgba(255,255,255,0.05);
            border: 1px solid rgba(255,255,255,0.1);
            border-radius: 16px;
            padding: 32px;
            text-align: left;
        }
        .test-section h2 { margin-bottom: 20px; color: #e0e0ff; }
        .api-list { list-style: none; }
        .api-list li {
            padding: 12px 16px;
            margin-bottom: 8px;
            background: rgba(0,0,0,0.3);
            border-radius: 8px;
            border-left: 3px solid #e94560;
            font-family: monospace;
            font-size: 0.9rem;
            color: #c0c0e0;
        }
        .method {
            display: inline-block;
            padding: 2px 8px;
            border-radius: 4px;
            font-size: 0.75rem;
            font-weight: bold;
            margin-right: 8px;
        }
        .method.post { background: #e94560; color: white; }
        .method.get { background: #0d6efd; color: white; }
        .method.delete { background: #dc3545; color: white; }
        .btn {
            display: inline-block;
            padding: 12px 28px;
            background: linear-gradient(135deg, #e94560, #c23152);
            color: white;
            text-decoration: none;
            border-radius: 8px;
            margin-top: 24px;
            font-weight: 600;
            border: none;
            cursor: pointer;
            font-size: 1rem;
            transition: opacity 0.2s;
        }
        .btn:hover { opacity: 0.85; }
    </style>
</head>
<body>
<div class="container">
    <div class="logo">📄</div>
    <h1>PDF Viewer</h1>
    <p class="subtitle">Dış projelerden byte array olarak PDF alın, görüntüleyin ve indirin.</p>

    <div class="cards">
        <div class="card">
            <div class="card-icon">📤</div>
            <h3>PDF Yükle</h3>
            <p>REST API ile byte array formatında PDF gönderin.</p>
        </div>
        <div class="card">
            <div class="card-icon">👁️</div>
            <h3>Görüntüle</h3>
            <p>PDF'i tarayıcıda inline olarak görüntüleyin.</p>
        </div>
        <div class="card">
            <div class="card-icon">💾</div>
            <h3>İndir</h3>
            <p>PDF'i bilgisayarınıza kolayca indirin.</p>
        </div>
    </div>

    <div class="test-section">
        <h2>🔗 REST API Endpoint'leri</h2>
        <ul class="api-list">
            <li>
                <span class="method post">POST</span>
                /api/pdf/upload — PDF byte array yükle (JSON body)
            </li>
            <li>
                <span class="method get">GET</span>
                /api/pdf/view/{sessionKey} — PDF'i inline görüntüle
            </li>
            <li>
                <span class="method get">GET</span>
                /api/pdf/download/{sessionKey} — PDF'i indir
            </li>
            <li>
                <span class="method get">GET</span>
                /api/pdf/info/{sessionKey} — PDF bilgilerini al
            </li>
            <li>
                <span class="method delete">DELETE</span>
                /api/pdf/{sessionKey} — PDF'i sil
            </li>
            <li>
                <span class="method get">GET</span>
                /pdf/viewer/{sessionKey} — Görüntüleme sayfasını aç
            </li>
        </ul>
    </div>
</div>
</body>
</html>
