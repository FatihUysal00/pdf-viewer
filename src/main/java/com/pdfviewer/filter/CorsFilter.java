package com.pdfviewer.filter;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * CORS (Cross-Origin Resource Sharing) Filter.
 * Dış projelerden gelen REST API isteklerine izin vermek için kullanılır.
 *
 * web.xml içinde /api/* path'i için kayıtlıdır.
 * Production ortamında allowedOrigins listesini kısıtlamanız önerilir.
 */
@WebFilter(urlPatterns = "/api/*")
public class CorsFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // Başlatma işlemi gerekmiyor
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        // İzin verilen origin (production'da sadece belirli domain'lere izin verin)
        String origin = httpRequest.getHeader("Origin");
        if (origin != null) {
            // Production: httpResponse.setHeader("Access-Control-Allow-Origin", "https://your-domain.com");
            httpResponse.setHeader("Access-Control-Allow-Origin", origin);
        } else {
            httpResponse.setHeader("Access-Control-Allow-Origin", "*");
        }

        httpResponse.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        httpResponse.setHeader("Access-Control-Allow-Headers",
                "Origin, X-Requested-With, Content-Type, Accept, Authorization, Cache-Control");
        httpResponse.setHeader("Access-Control-Expose-Headers",
                "X-File-Name, X-File-Size, Content-Disposition");
        httpResponse.setHeader("Access-Control-Allow-Credentials", "true");
        httpResponse.setHeader("Access-Control-Max-Age", "3600");

        // OPTIONS preflight isteğine hızlı cevap ver
        if ("OPTIONS".equalsIgnoreCase(httpRequest.getMethod())) {
            httpResponse.setStatus(HttpServletResponse.SC_OK);
            return;
        }

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // Temizleme işlemi gerekmiyor
    }
}
