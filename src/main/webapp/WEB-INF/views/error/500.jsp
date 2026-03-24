<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="tr">
<head>
    <meta charset="UTF-8"><title>Sunucu Hatası - 500</title>
    <style>
        body { font-family:'Segoe UI',sans-serif; background:#1a1a2e; color:#e0e0ff;
               display:flex; align-items:center; justify-content:center; min-height:100vh; }
        .box { text-align:center; padding:48px; background:rgba(255,255,255,.05);
               border-radius:20px; border:1px solid rgba(255,255,255,.1); max-width:400px; }
        h1 { font-size:5rem; color:#e94560; }
        p { color:#7070a0; margin:16px 0 28px; }
        a { padding:12px 28px; background:linear-gradient(135deg,#e94560,#c23152);
            color:#fff; text-decoration:none; border-radius:8px; font-weight:600; }
    </style>
</head>
<body>
<div class="box">
    <h1>500</h1>
    <p>Sunucu hatası oluştu. Lütfen daha sonra tekrar deneyin.</p>
    <a href="${pageContext.request.contextPath}/">Ana Sayfa</a>
</div>
</body>
</html>
