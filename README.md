# ✂ shortenpik

**Acortador de URLs construido con Spec-Driven Development**

Acorta URLs largas al instante. Un proyecto demo que demuestra el flujo de trabajo **spec-first**: la API se define en un archivo OpenAPI y el código Java se genera automáticamente a partir de esa especificación.

---

## Stack

| Capa | Tecnología |
|---|---|
| **Backend** | Java 17 + Spring Boot 3.2 |
| **Frontend** | React 18 + TypeScript + Vite |
| **Especificación** | OpenAPI 3.1 (YAML) |
| **Generación** | openapi-generator-maven-plugin |
| **BD** | H2 (memoria) + Flyway |
| **Documentación** | SpringDoc / Swagger UI |

---

## Cómo funciona

```
Especificación OpenAPI (spec/openapi.yaml)
         │
         ▼
  openapi-generator-maven-plugin
         │
         ▼
  Interfaces @RestController + DTOs (generados)
         │
         ▼
  Tu implementación (UrlController)
         │
         ▼
  API lista + Swagger UI
```

### El flujo Spec-Driven

1. **Primero escribes el spec** — defines endpoints, schemas, validaciones
2. **Generas código** — el plugin crea interfaces y DTOs automáticamente
3. **Implementas** — solo escribes la lógica de negocio
4. **Documentación viva** — Swagger UI se genera del spec
5. **Contract tests** — verifican que el código cumple el spec

---

## Endpoints de la API

| Método | Ruta | Descripción |
|--------|------|-------------|
| `POST` | `/shorten` | Crear URL acortada |
| `GET` | `/{shortCode}` | Redirigir al destino original |
| `GET` | `/api/urls` | Listar URLs (paginado) |
| `GET` | `/api/urls/{shortCode}` | Info de una URL |
| `PUT` | `/api/urls/{shortCode}` | Actualizar destino |
| `DELETE` | `/api/urls/{shortCode}` | Eliminar URL |
| `GET` | `/api/urls/{shortCode}/stats` | Estadísticas de clics |

---

## Cómo ejecutar

### Requisitos

- Java 17+
- Maven 3.8+
- Node.js 18+

### 1. Backend (Spring Boot)

```bash
# En una terminal:
cd url-shortener
mvn spring-boot:run
```

La API queda en `http://localhost:8080`

Swagger UI: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

### 2. Frontend (shortenpik)

```bash
# En otra terminal:
cd url-shortener/frontend
npm install
npm run dev
```

La UI queda en `http://localhost:5173`

El frontend usa un proxy de Vite que reenvía las peticiones a la API en Spring Boot.

### 3. Verificación

```bash
curl -X POST http://localhost:8080/shorten \
  -H "Content-Type: application/json" \
  -d '{"url":"https://ejemplo.com/muy-larga"}'

# Respuesta:
# {"shortCode":"aB3xK9m","shortUrl":"http://localhost:8080/aB3xK9m",...}
```

---

## Tests

```bash
cd url-shortener
mvn test
```

Incluye:
- **Contract tests**: verifican que la API implementada coincide con el spec
- **E2E test**: prueba el ciclo de vida completo (crear, redirigir, stats, actualizar, eliminar)

---

## Estructura del proyecto

```
url-shortener/
├── spec/
│   └── openapi.yaml          ← Fuente de verdad de la API
├── frontend/
│   ├── src/
│   │   ├── App.tsx           ← Componente principal
│   │   └── App.css           ← Estilo minimalista B/N
│   ├── package.json
│   └── vite.config.ts
├── src/
│   ├── main/java/.../
│   │   ├── controller/       ← Implementación de las APIs generadas
│   │   ├── service/          ← Lógica de negocio
│   │   ├── repository/       ← Acceso a BD
│   │   └── entity/           ← Entidad JPA
│   └── resources/
│       ├── application.yml
│       └── db/migration/     ← Migraciones Flyway
└── pom.xml
```

---

## Spec-Driven: el corazón del proyecto

### ¿Por qué OpenAPI primero?

| Sin spec-driven | Con spec-driven |
|---|---|
| Escribes el código a mano | Escribes la especificación primero |
| Documentas aparte (se desactualiza) | El spec ES la documentación |
| Cambios en API → buscas manualmente | Cambias spec → regeneras → compilador marca errores |
| Validación manual | Contract testing automático |

### Cómo regenerar el código

```bash
cd url-shortener
mvn generate-sources
```

Esto actualiza las interfaces y DTOs a partir de `spec/openapi.yaml`.

### Ejemplo: agregar un nuevo endpoint

1. Editas `spec/openapi.yaml` y agregas el path
2. Ejecutas `mvn generate-sources`
3. La interfaz aparece automáticamente
4. El compilador te dice qué métodos faltan implementar
5. Implementas solo la lógica

---

## Licencia

MIT
