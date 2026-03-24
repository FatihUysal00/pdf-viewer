<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="tr">
<head>
    <meta charset="UTF-8">
    <title>PDF Bulunamadı</title>
    <style>
        * { box-sizing: border-box; margin: 0; padding: 0; }
        body {
            font-family: 'Segoe UI', sans-serif;
            background: #1a1a2e;
            color: #e0e0ff;
            display: flex; align-items: center; justify-content: center;
            min-height: 100vh;
        }
        .box {
            text-align: center;
            padding: 48px;
            background: rgba(255,255,255,0.05);
            border-radius: 20px;
            border: 1px solid rgba(255,255,255,0.1);
            max-width: 440px;
        }
        .icon { font-size: 64px; margin-bottom: 24px; }
        h1 { font-size: 1.8rem; margin-bottom: 12px; color: #e94560; }
        p { color: #7070a0; line-height: 1.6; margin-bottom: 28px; }
        a {
            display: inline-block;
            padding: 12px 28px;
            background: linear-gradient(135deg, #e94560, #c23152);
            color: white;
            text-decoration: none;
            border-radius: 8px;
            font-weight: 600;
        }
    </style>
</head>
<body>
<div class="box">
    <div class="icon">📄</div>
    <h1>PDF Bulunamadı</h1>
    <p>
        <c:choose>
            <c:when test="${not empty errorMessage}">${errorMessage}</c:when>
            <c:otherwise>
                Aradığınız PDF belgesi bulunamadı veya süresi dolmuş olabilir.
                PDF'ler 30 dakika boyunca saklanır.
            </c:otherwise>
        </c:choose>
    </p>
    <a href="${pageContext.request.contextPath}/">Ana Sayfaya Dön</a>
</div>
</body>
</html>
