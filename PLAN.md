# Plan de Trabajo: URL Shortener Spec-Driven

## Stack

| Herramienta | Versión | Propósito |
|---|---|---|
| Java 17 | LTS | Lenguaje |
| Spring Boot | 3.2.x | Framework |
| Maven | - | Build |
| openapi-generator-maven-plugin | 7.x | Generar código del spec |
| H2 (memoria) | - | BD embebida (sin instalación) |
| Flyway | - | Migraciones |
| SpringDoc | 2.x | Swagger UI |
| openapi4j | 1.x | Contract testing |

---

## Fase 1: Proyecto base

### 1.1. Estructura de directorios

```
url-shortener/
├── spec/
│   └── openapi.yaml
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/com/urlshortener/
│   │   │   ├── UrlShortenerApplication.java
│   │   │   ├── controller/
│   │   │   ├── service/
│   │   │   ├── repository/
│   │   │   └── entity/
│   │   └── resources/
│   │       ├── application.yml
│   │       └── db/migration/
│   └── test/
│       └── java/com/urlshortener/
│           └── contract/
└── README.md
```

### 1.2. Archivos a crear

| Archivo | Contenido |
|---|---|
| `pom.xml` | Spring Boot parent, dependencias, plugin openapi-generator, plugin flyway |
| `application.yml` | Puerto 8080, datasource H2, JPA ddl-auto: validate, springdoc |
| `UrlShortenerApplication.java` | Clase `@SpringBootApplication` minimal |

---

## Fase 2: El Spec (fuente de verdad)

### 2.1. `spec/openapi.yaml` — Definición completa

Endpoints:

| Método | Ruta | Descripción |
|--------|------|-------------|
| `POST` | `/shorten` | Crear URL acortada |
| `GET` | `/{shortCode}` | Redirigir al destino |
| `GET` | `/api/urls` | Listar URLs (paginado) |
| `GET` | `/api/urls/{shortCode}` | Info de una URL |
| `DELETE` | `/api/urls/{shortCode}` | Eliminar URL |
| `PUT` | `/api/urls/{shortCode}` | Actualizar destino |
| `GET` | `/api/urls/{shortCode}/stats` | Estadísticas de clics |

Schemas:
- `CreateShortUrlRequest` — body con `url` (formato uri, obligatorio)
- `UpdateUrlRequest` — body con `url`
- `ShortUrlResponse` — `shortCode`, `originalUrl`, `shortUrl`, `createdAt`, `clicks`
- `UrlStatsResponse` — `shortCode`, `originalUrl`, `totalClicks`, `createdAt`, `lastClickedAt`
- `ErrorResponse` — `error`, `message`, `status`

---

## Fase 3: Generación de código

### 3.1. Configuración del plugin Maven

```xml
<plugin>
    <groupId>org.openapitools</groupId>
    <artifactId>openapi-generator-maven-plugin</artifactId>
    <version>7.6.0</version>
    <configuration>
        <inputSpec>${project.basedir}/spec/openapi.yaml</inputSpec>
        <generatorName>spring</generatorName>
        <packageName>com.urlshortener</packageName>
        <apiPackage>com.urlshortener.api</apiPackage>
        <modelPackage>com.urlshortener.model</modelPackage>
        <configOptions>
            <interfaceOnly>true</interfaceOnly>
            <useSpringBoot3>true</useSpringBoot3>
            <useJakartaEe>true</useJakartaEe>
            <skipDefaultInterface>true</skipDefaultInterface>
            <unhandledException>true</unhandledException>
            <useTags>true</useTags>
            <generateBuilders>true</generateBuilders>
        </configOptions>
    </configuration>
</plugin>
```

### 3.2. Lo que genera el plugin

| Archivo generado | Descripción |
|---|---|
| `api/ShortenApi.java` | Interfaz con `@PostMapping("/shorten")`, método `createShortUrl(...)` |
| `api/UrlsApi.java` | Interfaz con GET/PUT/DELETE para `/api/urls/{shortCode}` |
| `api/StatsApi.java` | Interfaz con GET `/api/urls/{shortCode}/stats` |
| `api/RedirectApi.java` | Interfaz con GET `/{shortCode}` |
| `model/CreateShortUrlRequest.java` | DTO con `url` + validaciones |
| `model/ShortUrlResponse.java` | DTO con `shortCode`, `originalUrl`, etc. |
| `model/UrlStatsResponse.java` | DTO con estadísticas |
| `model/ErrorResponse.java` | DTO de error |

---

## Fase 4: Implementación

### 4.1. Entidad JPA

```java
@Entity
@Table(name = "urls")
public class UrlEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 10)
    private String shortCode;

    @Column(nullable = false, length = 2048)
    private String originalUrl;

    @Column(nullable = false)
    private Integer clicks = 0;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    private LocalDateTime lastClickedAt;
}
```

### 4.2. Migración Flyway

```sql
CREATE TABLE urls (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    short_code VARCHAR(10) NOT NULL UNIQUE,
    original_url VARCHAR(2048) NOT NULL,
    clicks INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_clicked_at TIMESTAMP NULL
);
```

### 4.3. Repository

```java
public interface UrlRepository extends JpaRepository<UrlEntity, Long> {
    Optional<UrlEntity> findByShortCode(String shortCode);
    boolean existsByShortCode(String shortCode);
}
```

### 4.4. Service

```java
@Service
public class UrlService {
    // Generar código corto aleatorio (Base62, 7 caracteres)
    // Crear URL, redirigir, listar, actualizar, eliminar
    // Incrementar contador de clics
}
```

### 4.5. Controller (implementa la interfaz generada)

```java
@RestController
public class UrlController implements ShortenApi, UrlsApi, StatsApi, RedirectApi {

    private final UrlService urlService;

    @Override
    public ResponseEntity<ShortUrlResponse> createShortUrl(
            CreateShortUrlRequest request) { ... }

    @Override
    public ResponseEntity<Void> redirectToUrl(String shortCode,
            HttpServletResponse response) { ... }

    // etc.
}
```

---

## Fase 5: Contract Testing

### 5.1. Test que valida contra el spec

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class UrlShortenerContractTest {

    @Autowired
    private MockMvc mockMvc;

    // Lee spec/openapi.yaml
    // Para cada path/operation definido en el spec:
    //   - Verifica que el endpoint responde con el código esperado
    //   - Verifica que la respuesta cumple el schema definido
}
```

### 5.2. Test de integración

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class UrlShortenerE2eTest {

    @Autowired
    private TestRestTemplate rest;

    @Test
    void createAndRedirect() {
        // POST /shorten → obtiene shortCode
        // GET /{shortCode} → recibe 302 con Location correcta
        // GET /api/urls/{shortCode}/stats → clicks = 1
    }
}
```

---

## Fase 6: Verificación final

```bash
# 1. Compilar y generar
mvn clean generate-sources compile

# 2. Ejecutar tests (unitarios + contrato)
mvn test

# 3. Arrancar app
mvn spring-boot:run

# 4. Probar en Swagger UI
# http://localhost:8080/swagger-ui.html
```

---

## Lo que demuestra este proyecto

| Concepto | Cómo se ve en el proyecto |
|---|---|
| **Spec como fuente de verdad** | `spec/openapi.yaml` — todo se genera de ahí |
| **Code generation** | El plugin Maven genera interfaces y DTOs |
| **Contract testing** | Tests que validan que el código cumple el spec |
| **Documentación automática** | SpringDoc sirve Swagger UI en `/swagger-ui.html` |
| **Round-trip** | Cambias spec → regeneras → compilador marca errores |
