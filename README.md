# 🚀 Challenge API — Servicio Backend Fintech

## 📌 Descripción

API REST desarrollada con **Java 21 y Spring Boot 3**, cuyo objetivo es implementar un servicio de cálculo con porcentaje dinámico, incorporando:

- Caché resiliente
- Control de tasa (rate limiting)
- Registro de historial de llamadas
- Manejo robusto de errores

La solución está diseñada siguiendo principios de **Clean Architecture (Hexagonal)**, permitiendo escalabilidad, mantenibilidad y desacoplamiento.

---

## 🧠 Cumplimiento del Challenge

A continuación se detalla cómo la solución implementa cada uno de los requerimientos:

---

### ✅ 1. Cálculo con porcentaje dinámico

**Endpoint:**

`GET /api/v1/calculate?num1=5&num2=5`

**Lógica:**
- Se suman los valores `num1 + num2`
- Se obtiene un porcentaje desde un servicio externo (mock)
- Se aplica el porcentaje al resultado

**Ejemplo:**
```json
{
  "result": 11.00
}
```
---

### ✅ 2. Caché del porcentaje
- Implementado usando Redis
- TTL configurado: 30 minutos

**Comportamiento:**

- Si el servicio externo responde → se actualiza caché
- Si falla:
  - Se usa el último valor en caché
  - Si no existe → se retorna error HTTP 503

---

### ✅ 3. Reintentos ante fallos
- Implementado con Resilience4j (Retry)
- Configuración:
  - Máximo: 3 intentos
  - Backoff configurable
---

### ✅ 4. Historial de llamadas

***Endpoint:***
`GET /api/v1/history?page=0&size=10`

- Persistencia en PostgreSQL

***Datos almacenados:***

- Fecha y hora
- Endpoint invocado
- Parámetros recibidos
- Respuesta o error

***Características:***

- Paginación soportada
- Registro asíncrono
- Fallos en el registro no afectan la respuesta principal
---

### ✅ 5. Rate Limiting
- Implementado con Bucket4j
- Límite: 3 requests por minuto por endpoint

***Ejemplo de una respuesta de bloqueo por exceder los 3 intentos por minuto:***

```json
{
"status": 429,
"error": "Too Many Requests",
"message": "Rate limit exceeded (max 3 requests per minute)", 
"timestamp": "2026-04-23T12:35:30",
"path": "/api/v1/calculate"  
}
```
---

## ✅ 6.Escenarios de fallo

- Si el servicio externo falla:
  - Se reintenta hasta 3 veces
  - Si hay caché → se usa
  - Si no hay caché → HTTP 503

- Si se excede el rate limit:
  - Retorna HTTP 429

- Si envian parámetros inválidos:
  - Retorna HTTP 400



---

### 7. Manejo de errores HTTP
- Implementado mediante @ControllerAdvice
- Manejo para:
  - 4XX (errores de cliente)
  - 5XX (errores del servidor)

***Ejemplo:***

```json
{
"timestamp": "2026-04-23T21:05:13",
"status": 503,
"error": "Service Unavailable",
"message": "No cached value available and external service failed",
"path": "/api/v1/history"
}
```
---

### ⚙️ Requerimientos Técnicos
***🗄️ Base de datos***
- Motor: PostgreSQL 15
- Ejecutado mediante Docker
- Configurado en `docker-compose.yml`
---

### 🐳 Despliegue
***La API está dockerizada***
- Incluye:
    - Dockerfile de la Api
    - docker-compose con:
        - API
        - PostgreSQL
        - Redis
      
***Ejecución:***

`docker compose up --build -d`

---

### 📡 Documentación

- Swagger disponible en:

`http://localhost:8080/api/v1/swagger-ui/index.html`

---

## 📬 Colección de Postman

El proyecto incluye una colección de Postman para facilitar la prueba de los endpoints.

### 📁 Ubicación

/postman/Challenge API.postman_collection.json

---

### 🚀 Cómo usar

1. Abrir Postman
2. Importar la colección desde la carpeta `/postman`
3. Ejecutar los endpoints disponibles

---

### 🌐 Variable utilizada

| Variable | Valor |
|----------|------|
| base_url | http://localhost:8080/api/v1 |

---

### 🔹 Requests incluidos

- GET {{base_url}}/calculate?num1=10&num2=5
- GET {{base_url}}/history?page=0&size=10
- GET {{base_url}}/history/1
---

### ⚠️ Notas

- El endpoint `/calculate` tiene rate limiting (3 RPM)
- El historial puede reflejar las llamadas  con un estado final (SUCCESS , ERROR)
- El enpoint `/history/{id}` busca un historial de llamada especifica donde entrega el detalle completo
---


### 🧪 Testing

- Incluye tests unitarios para:
  - Cálculo correcto
  - Fallo del servicio externo
  - Uso de caché
  - Rate limiting

***Ejecutar:***

`mvn test`

---

### ☁️ Escalabilidad

- La aplicación está diseñada para entornos cloud:
  - Stateless
  - Uso de Redis como caché distribuida
  - Compatible con múltiples réplicas

---

### 🏗️ Arquitectura

Se implementa arquitectura hexagonal, separando:

- domain → lógica de negocio
- application → casos de uso
- infrastructure → adaptadores (DB, APIs, Redis)

***Beneficios:***

- Bajo acoplamiento
- Alta testabilidad
- Fácil evolución

---

### 🔧 Stack Tecnológico
- Java 21
- Spring Boot 3
- PostgreSQL
- Redis
- Resilience4j
- Bucket4j
- Spring AOP
- Spring Actuator
- OpenAPI (Swagger)

---

### 📁 Estructura del Proyecto

```
com.tempo.challenge
├── calculation
├── history
├── shared
```

***Los módulos calculation y history contienen:***

- domain
- application
- infrastructure

***El módulo shared contiene:***

- config
- dto
- exception
- filter



---

### 📌 Decisiones Técnicas
***¿Por qué Redis?***
- Cache distribuida
- Reduce latencia
- Soporte para múltiples instancias

***¿Por qué Resilience4j?***
- Retry y Circuit Breaker
- Manejo de fallos externos

***¿Por qué Bucket4j?***
- Control eficiente de rate limiting
- Fácil integración

***¿Por qué Arquitectura Hexagonal?***
- Aísla la lógica de negocio
- Facilita mantenimiento y escalabilidad
- Permite cambiar infraestructura sin afectar el dominio

---

### 🔮 Mejoras Futuras
- OpenTelemetry (tracing distribuido)
- Centralización de logs (ELK / Grafana)
- Seguridad con JWT / OAuth2

---
























