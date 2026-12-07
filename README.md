# Desarrollo por Capas — Sistema de Gestión Académica

Aplicación web implementada bajo una **arquitectura por capas** que migra un ejercicio basado en `json-server` hacia un backend real en **Java + Spring Boot** conectado a **PostgreSQL en Docker**, integrado con un **cliente web** en HTML, CSS y JavaScript.

---

## 1. Arquitectura por Capas

El proyecto separa de forma independiente las tres capas principales:

1. **Capa de Presentación (`front-end/`):**
   - Interfaz web en HTML, CSS y JavaScript puro (`fetch`).
   - Consume únicamente la API REST de Spring Boot, sin acceso directo a la base de datos.
   - Permite verificar el estado del servidor (`/health`), listar, buscar, crear, editar y eliminar **aprendices** y **programas**.
2. **Capa de Lógica y API REST (`backend/` - Spring Boot 3 / Java 17):**
   - `controller/`: Expone los endpoints REST (`/health`, `/api/aprendices`, `/api/programas`) y gestiona las respuestas JSON.
   - `repository/`: Interfaces Spring Data JPA (`AprendizRepository`, `ProgramaRepository`) con consultas personalizadas mediante `@Query` (JPQL).
   - `model/`: Entidades JPA (`Aprendiz`, `Programa`) mapeadas a las tablas `aprendices` y `programas`.
   - `config/`: Configuración global de CORS (`CorsConfig`).
   - `exception/`: Manejador global de errores (`GlobalExceptionHandler`) con códigos HTTP estándar (`200`, `201`, `400`, `404`, `500`).
3. **Capa de Datos (`docker-compose.yml` - PostgreSQL 16):**
   - Contenedor Docker de PostgreSQL con volumen persistente (`postgres_data`) y credenciales gestionadas mediante `.env`.

---

## 2. Estructura del Repositorio

```text
Desarrollo_por_capas/
├── .env.example
├── .gitignore
├── docker-compose.yml
├── README.md
├── backend/
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/com/sena/gestionacademica/
│       │   │   ├── GestionAcademicaApplication.java
│       │   │   ├── config/CorsConfig.java
│       │   │   ├── controller/
│       │   │   │   ├── AprendizController.java
│       │   │   │   ├── HealthController.java
│       │   │   │   └── ProgramaController.java
│       │   │   ├── exception/GlobalExceptionHandler.java
│       │   │   ├── model/
│       │   │   │   ├── Aprendiz.java
│       │   │   │   └── Programa.java
│       │   │   └── repository/
│       │   │       ├── AprendizRepository.java
│       │   │       └── ProgramaRepository.java
│       │   └── resources/application.properties
│       └── test/
└── front-end/
    ├── index.html
    ├── css/styles.css
    └── js/
        ├── api.js
        └── app.js
```

---

## 3. Modelo de Datos

### Tabla `programas`
| Campo | Tipo | Restricciones |
| :--- | :--- | :--- |
| `id` | `BIGSERIAL` | PK, autogenerado |
| `nombre` | `VARCHAR(150)` | Obligatorio |
| `codigo` | `VARCHAR(50)` | Obligatorio, único |
| `nivel` | `VARCHAR(50)` | Obligatorio (`Tecnico` / `Tecnologo`) |
| `duracion` | `INTEGER` | Obligatorio, en meses (`>= 1`) |
| `estado` | `VARCHAR(20)` | Obligatorio (`activo` / `inactivo`) |

### Tabla `aprendices`
| Campo | Tipo | Restricciones |
| :--- | :--- | :--- |
| `id` | `BIGSERIAL` | PK, autogenerado |
| `documento` | `VARCHAR(30)` | Obligatorio, único |
| `nombres` | `VARCHAR(100)` | Obligatorio |
| `apellidos` | `VARCHAR(100)` | Obligatorio |
| `correo` | `VARCHAR(150)` | Obligatorio, único, formato email |
| `telefono` | `VARCHAR(30)` | Opcional |
| `fecha_nacimiento` | `DATE` | Opcional (`fechaNacimiento` en JSON) |
| `ciudad` | `VARCHAR(100)` | Opcional |
| `estado` | `VARCHAR(20)` | Obligatorio (`activo` / `inactivo`) |

---

## 4. Endpoints de la API REST

| Método | Endpoint | Descripción | Códigos HTTP |
| :--- | :--- | :--- | :--- |
| `GET` | `/health` | Verifica que el backend esté activo | `200` |
| `GET` | `/api/aprendices` | Lista todos los aprendices | `200` |
| `GET` | `/api/aprendices/{id}` | Obtiene un aprendiz por ID | `200`, `404` |
| `GET` | `/api/aprendices/buscar?texto=...` | Búsqueda personalizada (`@Query`) por nombres, apellidos o documento | `200` |
| `POST` | `/api/aprendices` | Crea un nuevo aprendiz | `201`, `400` |
| `PUT` | `/api/aprendices/{id}` | Actualiza un aprendiz existente | `200`, `400`, `404` |
| `DELETE` | `/api/aprendices/{id}` | Elimina un aprendiz | `200`, `404` |
| `GET` | `/api/programas` | Lista todos los programas | `200` |
| `GET` | `/api/programas/{id}` | Obtiene un programa por ID | `200`, `404` |
| `GET` | `/api/programas/buscar?texto=...` | Búsqueda personalizada (`@Query`) por nombre, código o nivel | `200` |
| `POST` | `/api/programas` | Crea un nuevo programa | `201`, `400` |
| `PUT` | `/api/programas/{id}` | Actualiza un programa existente | `200`, `400`, `404` |
| `DELETE` | `/api/programas/{id}` | Elimina un programa | `200`, `404` |

---

## 5. Requisitos Previos

- **Docker** y **Docker Compose**
- **Java 17** (JDK 17 o superior)
- **Apache Maven 3.9+**
- Navegador web moderno (Chrome, Edge, Firefox)

---

## 6. Guía de Ejecución

### Paso 1: Configurar el archivo `.env`

Crea tu archivo `.env` en la raíz del proyecto a partir de `.env.example` (el archivo `.env` está excluido en `.gitignore`).

**En Windows (PowerShell):**
```powershell
Copy-Item .env.example .env
```

**En Linux / macOS:**
```bash
cp .env.example .env
```

Puedes ajustar los valores de `.env` si lo deseas:
```env
DB_HOST=localhost
DB_PORT=5432
DB_NAME=gestion_academica
DB_USER=postgres
DB_PASSWORD=postgres_seguro
SERVER_PORT=8080
```

### Paso 2: Levantar PostgreSQL con Docker

Desde la raíz del repositorio:

```bash
docker compose up -d
```

Verifica que el contenedor esté activo y saludable:

```bash
docker ps
```

### Paso 3: Ejecutar el Backend (Spring Boot)

El archivo `application.properties` importa automáticamente `../.env` y también acepta variables de entorno del sistema.

**En Windows (PowerShell):**
```powershell
cd backend
mvn spring-boot:run
```

**En Linux / macOS:**
```bash
cd backend
mvn spring-boot:run
```

Una vez iniciado el servidor, prueba el endpoint de salud:
- Navegador o `curl`: `http://localhost:8080/health`

```bash
curl http://localhost:8080/health
```

### Paso 4: Abrir el Cliente Web (`front-end`)

Puedes abrir el cliente web de cualquiera de estas formas:

1. **Con Live Server (VS Code):** clic derecho en `front-end/index.html` → *Open with Live Server*.
2. **Con servidor HTTP local (Python):**
   ```bash
   cd front-end
   python -m http.server 5500
   ```
   Luego abre `http://localhost:5500` en tu navegador.
3. **Directamente:** abriendo `front-end/index.html` en el navegador (el backend tiene CORS habilitado para orígenes locales).

---

## 7. Verificación en PostgreSQL

Para comprobar directamente en la base de datos los registros creados desde el cliente web:

```bash
docker exec -it gestion_academica_db psql -U postgres -d gestion_academica -c "SELECT * FROM aprendices;"
docker exec -it gestion_academica_db psql -U postgres -d gestion_academica -c "SELECT * FROM programas;"
```

Para detener los contenedores sin perder los datos (gracias al volumen `postgres_data`):

```bash
docker compose down
```

---

## 8. Evidencias de Funcionamiento

Las capturas de verificación se encuentran en la carpeta `evidencias/`:

1. **Contenedor de PostgreSQL en ejecución (`docker ps`):**
   ![Contenedor PostgreSQL corriendo](evidencias/01_docker_postgresql_corriendo.png)
2. **Respuesta del endpoint `GET /health`:**
   ![Endpoint Health](evidencias/02_endpoint_health.png)
3. **Creación y listado de aprendices desde el cliente web:**
   ![Creación de aprendices](evidencias/03_cliente_web_creacion_aprendices.png)
4. **Edición de aprendiz y búsqueda personalizada (`@Query`):**
   ![Edición y búsqueda](evidencias/04_edicion_y_busqueda_aprendiz.png)
5. **Persistencia verificada directamente en PostgreSQL:**
   ![Verificación en PostgreSQL](evidencias/05_verificacion_postgresql.png)

