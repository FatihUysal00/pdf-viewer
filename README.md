# 📄 PDF Viewer – Spring MVC Uygulaması

Dış projelerden **byte array** formatında PDF verisi alan, tarayıcıda görüntüleyen ve kullanıcıya indirme imkânı sunan Spring MVC web uygulaması.

---

## 🏗️ Teknoloji Stack

| Katman          | Teknoloji                     |
|----------------|-------------------------------|
| Dil             | Java 8                        |
| Framework       | Spring MVC 5.3.30             |
| Build           | Maven 3.x                     |
| Uygulama Sunucu | Apache Tomcat 9               |
| View            | JSP + JSTL                    |
| JSON            | Jackson 2.15                  |
| Logging         | SLF4J + Logback               |
| Test            | JUnit 4                       |

---

## 📁 Proje Yapısı

```
pdf-viewer/
├── pom.xml
└── src/
    ├── main/
    │   ├── java/com/pdfviewer/
    │   │   ├── controller/
    │   │   │   ├── PdfController.java          ← Ana REST + MVC controller
    │   │   │   └── GlobalExceptionHandler.java ← Hata yönetimi
    │   │   ├── filter/
    │   │   │   └── CorsFilter.java             ← CORS desteği
    │   │   ├── model/
    │   │   │   ├── PdfRequest.java             ← Gelen istek modeli
    │   │   │   ├── PdfInfo.java                ← PDF meta bilgileri
    │   │   │   └── ApiResponse.java            ← Standart API yanıt modeli
    │   │   └── service/
    │   │       ├── PdfStorageService.java      ← In-memory PDF depolama
    │   │       └── PdfValidationService.java   ← PDF doğrulama
    │   ├── resources/
    │   │   └── logback.xml
    │   └── webapp/
    │       ├── index.jsp
    │       └── WEB-INF/
    │           ├── web.xml
    │           ├── spring-mvc.xml
    │           └── views/
    │               ├── index.jsp               ← Ana sayfa
    │               ├── pdf/
    │               │   └── viewer.jsp          ← PDF görüntüleyici
    │               └── error/
    │                   ├── pdfNotFound.jsp
    │                   ├── 404.jsp
    │                   └── 500.jsp
    └── test/
        └── java/com/pdfviewer/
            ├── PdfValidationServiceTest.java
            └── PdfStorageServiceTest.java
```

---

## 🚀 Kurulum ve Çalıştırma

### 1. Gereksinimler
- Java 8 JDK
- Maven 3.6+
- Apache Tomcat 9

### 2. Projeyi Derle
```bash
cd pdf-viewer
mvn clean package
```

### 3. Tomcat'e Deploy Et

**Yöntem A – WAR dosyasını kopyala:**
```bash
cp target/pdf-viewer.war $TOMCAT_HOME/webapps/
$TOMCAT_HOME/bin/startup.sh   # Linux/Mac
$TOMCAT_HOME/bin/startup.bat  # Windows
```

**Yöntem B – Maven Tomcat plugin ile çalıştır:**
```bash
mvn tomcat7:run
```
Uygulama `http://localhost:8080/pdf-viewer` adresinde açılır.

### 4. Testleri Çalıştır
```bash
mvn test
```

---

## 🔌 REST API Referansı

### POST `/api/pdf/upload` — PDF Yükle

Dış projeden byte array olarak PDF alır.  
Jackson, `byte[]` alanını otomatik olarak **Base64** ile encode/decode eder.

**Request:**
```http
POST /pdf-viewer/api/pdf/upload
Content-Type: application/json

{
  "pdfData": "<Base64 string>",
  "fileName": "rapor.pdf",
  "description": "Yıllık faaliyet raporu"
}
```

**Response (200 OK):**
```json
{
  "success": true,
  "message": "PDF başarıyla yüklendi.",
  "data": {
    "sessionKey": "550e8400-e29b-41d4-a716-446655440000",
    "fileName": "rapor.pdf",
    "description": "Yıllık faaliyet raporu",
    "fileSize": 204800,
    "uploadedAt": 1700000000000
  }
}
```

---

### GET `/api/pdf/view/{sessionKey}` — PDF Görüntüle

PDF'i tarayıcıda inline açar.

```http
GET /pdf-viewer/api/pdf/view/550e8400-e29b-41d4-a716-446655440000
```
**Response:** `application/pdf` binary, `Content-Disposition: inline`

---

### GET `/api/pdf/download/{sessionKey}` — PDF İndir

Kullanıcının bilgisayarına indirme başlatır.

```http
GET /pdf-viewer/api/pdf/download/550e8400-e29b-41d4-a716-446655440000
```
**Response:** `application/pdf` binary, `Content-Disposition: attachment`

---

### GET `/api/pdf/info/{sessionKey}` — PDF Bilgileri

```json
{
  "success": true,
  "data": {
    "sessionKey": "...",
    "fileName": "rapor.pdf",
    "fileSize": 204800,
    "uploadedAt": 1700000000000
  }
}
```

---

### DELETE `/api/pdf/{sessionKey}` — PDF Sil

```json
{ "success": true, "message": "PDF silindi." }
```

---

### GET `/pdf/viewer/{sessionKey}` — Görüntüleyici Sayfası

Tam ekran PDF görüntüleyici JSP sayfasını açar.  
`sessionKey` ile PDF verisi getirilir; görüntüleme ve indirme butonları otomatik ayarlanır.

---

## 💻 Dış Projeden PDF Gönderme — Örnek Kodlar

### Java (HttpURLConnection)
```java
import java.io.*;
import java.net.*;
import java.util.Base64;

public class PdfSender {

    public static String sendPdf(byte[] pdfBytes, String fileName) throws Exception {
        String base64 = Base64.getEncoder().encodeToString(pdfBytes);
        String json = String.format(
            "{\"pdfData\":\"%s\",\"fileName\":\"%s\",\"description\":\"Dış projeden gönderildi\"}",
            base64, fileName
        );

        URL url = new URL("http://localhost:8080/pdf-viewer/api/pdf/upload");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
        conn.setDoOutput(true);

        try (OutputStream os = conn.getOutputStream()) {
            os.write(json.getBytes("UTF-8"));
        }

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(conn.getInputStream(), "UTF-8"))) {
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) response.append(line);
            return response.toString(); // JSON yanıt (sessionKey içinde)
        }
    }

    public static void main(String[] args) throws Exception {
        // Örnek: dosyadan oku ve gönder
        byte[] pdfBytes = readFile("/path/to/document.pdf");
        String response = sendPdf(pdfBytes, "document.pdf");
        System.out.println("Yanıt: " + response);
        // sessionKey'i parse et ve viewer URL'ini aç:
        // http://localhost:8080/pdf-viewer/pdf/viewer/{sessionKey}
    }

    private static byte[] readFile(String path) throws IOException {
        File file = new File(path);
        byte[] data = new byte[(int) file.length()];
        try (FileInputStream fis = new FileInputStream(file)) {
            fis.read(data);
        }
        return data;
    }
}
```

### JavaScript / Fetch API
```javascript
async function uploadPdf(file) {
    const arrayBuffer = await file.arrayBuffer();
    const bytes = new Uint8Array(arrayBuffer);

    // Uint8Array → Base64
    let binary = '';
    bytes.forEach(b => binary += String.fromCharCode(b));
    const base64 = btoa(binary);

    const response = await fetch('/pdf-viewer/api/pdf/upload', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
            pdfData: base64,
            fileName: file.name,
            description: 'Web arayüzünden yüklendi'
        })
    });

    const result = await response.json();
    if (result.success) {
        const sessionKey = result.data.sessionKey;
        // Görüntüleyici sayfasını aç
        window.open(`/pdf-viewer/pdf/viewer/${sessionKey}`, '_blank');
    }
}
```

### cURL (Test için)
```bash
# PDF'i Base64'e çevir
BASE64=$(base64 -w 0 /path/to/file.pdf)

# API'ye gönder
curl -X POST http://localhost:8080/pdf-viewer/api/pdf/upload \
  -H "Content-Type: application/json" \
  -d "{\"pdfData\":\"$BASE64\",\"fileName\":\"test.pdf\",\"description\":\"cURL test\"}"
```

---

## ⚙️ Konfigürasyon

### CORS Ayarları
`CorsFilter.java` içinde production için origin kısıtlaması yapın:
```java
// Tüm origin'lere izin ver (development)
httpResponse.setHeader("Access-Control-Allow-Origin", "*");

// Sadece belirli domain'e izin ver (production)
httpResponse.setHeader("Access-Control-Allow-Origin", "https://your-domain.com");
```

### PDF TTL (Saklama Süresi)
`PdfStorageService.java` içinde:
```java
// Varsayılan: 30 dakika
private static final long MAX_AGE_MS = 30 * 60 * 1000L;
```

### Maksimum Dosya Boyutu
`spring-mvc.xml` içinde (multipartResolver) ve `PdfValidationService.java` içinde:
```java
private static final long MAX_FILE_SIZE = 50 * 1024 * 1024L; // 50 MB
```

---

## 🔒 Güvenlik Notları

- PDF magic byte doğrulaması (`%PDF`) yapılmaktadır.
- Dosya adlarında path traversal koruması mevcuttur.
- Production ortamında CORS origin listesini kısıtlayın.
- PDF verileri RAM'de tutulmaktadır; büyük trafik için Redis kullanın.
- HTTPS kullanımı production'da zorunludur.

---

## 📊 Uygulama Akışı

```
Dış Proje                    PDF Viewer App               Kullanıcı Tarayıcısı
    │                              │                              │
    │── POST /api/pdf/upload ──────▶│                              │
    │   (byte[] Base64 JSON)        │  validate + store in RAM     │
    │◀── sessionKey ────────────────│                              │
    │                              │                              │
    │                              │◀── GET /pdf/viewer/{key} ────│
    │                              │── render viewer.jsp ────────▶│
    │                              │                              │
    │                              │◀── GET /api/pdf/view/{key} ──│
    │                              │── PDF bytes (inline) ───────▶│  (görüntüler)
    │                              │                              │
    │                              │◀── GET /api/pdf/download/{key}│
    │                              │── PDF bytes (attachment) ───▶│  (indirir)
```
