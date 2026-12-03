# Ágora UdeA

Red social estudiantil de la Universidad de Antioquia. El repositorio contiene
el frontend React en `frontend/` y el backend Spring Boot en `backend/`.

## Calidad, seguridad y gestión del Release v2

El [informe del punto 7](docs/punto-7.md) reúne los resultados de Maven, JaCoCo y Playwright, la matriz de trazabilidad, el registro de deuda técnica y los pasos para reproducir las pruebas con una base temporal.

## Actualizar una instalación de v1 a v2

Con el backend v1 todavía en servicio, aplica la migración sobre la base existente. El archivo `schema.sql` recrea las tablas y se reserva para instalaciones nuevas.

```powershell
psql -v ON_ERROR_STOP=1 -d agora_udea -f database/release-v2.sql
```

Despliega después el backend y el frontend de la misma revisión. Configura `FILE_STORAGE=postgres` para conservar los archivos tras reinicios. La migración repara los dos PDF de ejemplo identificados por sus bytes originales. Los archivos que solo estuvieron en memoria y ya se perdieron requieren una nueva carga del original.

En v2, Inicio permite buscar en títulos y contenido. Los tableros Anuncios, Proyectos y Ofertas comparten el formulario de publicación con campos propios de cada categoría. Mi perfil reúne las publicaciones y los materiales del estudiante. La vista Administración aparece al iniciar sesión con una cuenta cuyo rol en PostgreSQL es `ADMINISTRADOR`.

## Informe de Fase 1: frontend existente

La capa API está centralizada en
[`frontend/src/services/api/index.ts`](./frontend/src/services/api/index.ts) y
usa `VITE_API_URL` como prefijo. Las rutas que el frontend consume son:

| Método | Ruta | Formato y respuesta esperada |
|---|---|---|
| POST | `/api/auth/registro` | JSON `{nombreCompleto, correo, programaId, contrasena}`; sin cuerpo de respuesta |
| POST | `/api/auth/login` | JSON `{correo, contrasena}`; `{token, usuario:{id,nombre,tipo}}` |
| POST | `/api/auth/logout` | Sin cuerpo |
| GET | `/api/programas` | `[{id,nombre}]` |
| GET | `/api/asignaturas` | `[{id,nombre,programaId}]` |
| GET | `/api/perfil/me` | Perfil con `fotoUrl`, programa, semestre, intereses y descripción |
| PUT | `/api/perfil/me` | Multipart `nombre`, `programaId`, `semestre`, `intereses`, `descripcion`, `foto` opcional |
| GET | `/api/publicaciones` | Query `categoria`, `pagina`, `tamano`; `{items,hayMas}` |
| POST | `/api/publicaciones` | JSON `{titulo,contenido,categoria}`; publicación creada |
| GET | `/api/publicaciones/{id}` | Detalle de publicación |
| DELETE | `/api/publicaciones/{id}` | Sin cuerpo |
| GET | `/api/publicaciones/{id}/comentarios` | Lista cronológica de comentarios |
| POST | `/api/publicaciones/{id}/comentarios` | JSON `{contenido}`; comentario creado |
| GET | `/api/materiales` | Query `asignaturaId`, `programaId`, `pagina`, `tamano`; `{items,hayMas,total}` |
| POST | `/api/materiales` | Multipart `titulo`, `descripcion`, `asignaturaId`, `programaId`, `archivo` |
| GET | `/api/comunidades` | Lista de comunidades |
| POST | `/api/comunidades` | JSON `{nombre,descripcion,tipo}` |
| POST | `/api/comunidades/{id}/miembros` | Sin cuerpo |

El frontend envía `Authorization` en las solicitudes autenticadas, persiste la
sesión en `localStorage` y redirige a `/login` ante un `401`. La paginación es
1-based y solicita 10 elementos.

### Diferencias encontradas frente al contrato

- No existe todavía una llamada ni un botón de descarga para
  `GET /api/materiales/{id}/archivo`; se implementará durante la integración de
  la Fase 5.
- El perfil renderiza `fotoUrl` directamente. El backend debe devolver una
  ruta utilizable por el navegador; se revisará el prefijo de
  `VITE_API_URL` durante la Fase 5.
- La capa API usa el formato de error `{codigo,mensaje,campos}`, que coincide
  con el contrato. No se modificó el diseño ni el frontend en esta fase.

## Fase 1: base local

### Base de datos

Con PostgreSQL instalado, crear la base y ejecutar:

```powershell
psql -U postgres -c "CREATE DATABASE agora_udea;"
psql -U postgres -d agora_udea -f database/schema.sql
psql -U postgres -d agora_udea -f database/seed.sql
```

Los usuarios de prueba tienen la contraseña `password`, por ejemplo
`laura.gomez@udea.edu.co` y `admin@udea.edu.co`.

### Backend

Configurar `DB_URL`, `DB_USER`, `DB_PASSWORD` y, opcionalmente,
`CORS_ORIGINS`, `DOMINIO_CORREO`, `SESION_HORAS` y `PORT`. Desde `backend/`:

```powershell
.\mvnw.cmd spring-boot:run
```

La comprobación de salud es:

```powershell
curl.exe http://localhost:8080/api/salud
```

Debe responder `{"estado":"ok"}`.

## Despliegue local del frontend

Desde `frontend/`, copia `frontend/.env.example` como `.env` y ajusta
`VITE_API_URL` si el backend no está en `http://localhost:8080`:

```powershell
Copy-Item .env.example .env
corepack pnpm install --frozen-lockfile
corepack pnpm build
```

Para abrir el frontend local, usa la URL que imprime Vite. Puedes definir
`FRONTEND_URL` en el backend para que su ruta raíz redirija a esa dirección.

## Fase 2: línea base funcional

Con PostgreSQL iniciado y `schema.sql`/`seed.sql` ejecutados, desde `backend/`:

```powershell
.\mvnw.cmd spring-boot:run
```

Ejemplos de verificación manual:

```powershell
# Registro
curl.exe -i -X POST http://localhost:8080/api/auth/registro `
  -H "Content-Type: application/json" `
  -d '{"nombreCompleto":"Nuevo Estudiante","correo":"nuevo@udea.edu.co","programaId":1,"contrasena":"password"}'

# Login: conserva el token devuelto para las siguientes solicitudes
curl.exe -i -X POST http://localhost:8080/api/auth/login `
  -H "Content-Type: application/json" `
  -d '{"correo":"laura.gomez@udea.edu.co","contrasena":"password"}'

# Publicaciones
curl.exe -i http://localhost:8080/api/publicaciones `
  -H "Authorization: Bearer TOKEN"
curl.exe -i -X POST http://localhost:8080/api/publicaciones `
  -H "Authorization: Bearer TOKEN" -H "Content-Type: application/json" `
  -d '{"titulo":"Pregunta de estudio","contenido":"¿Quién se une?","categoria":"General"}'

# Comentarios y eliminación
curl.exe -i http://localhost:8080/api/publicaciones/1/comentarios `
  -H "Authorization: Bearer TOKEN"
curl.exe -i -X POST http://localhost:8080/api/publicaciones/1/comentarios `
  -H "Authorization: Bearer TOKEN" -H "Content-Type: application/json" `
  -d '{"contenido":"Me interesa participar."}'
curl.exe -i -X DELETE http://localhost:8080/api/publicaciones/1 `
  -H "Authorization: Bearer TOKEN"

# Material multipart y descarga autenticada
curl.exe -i -X POST http://localhost:8080/api/materiales `
  -H "Authorization: Bearer TOKEN" `
  -F "titulo=Guía" -F "descripcion=Apuntes" -F "asignaturaId=1" `
  -F "programaId=1" -F "archivo=@guia.pdf"
curl.exe -i http://localhost:8080/api/materiales/1/archivo `
  -H "Authorization: Bearer TOKEN" -o material-descargado.pdf
```

La implementación de esta fase usa un Adapter (`PasswordHasher` con
`BcryptPasswordHasher`) para encapsular BCrypt, un Builder para
`MaterialAcademico`, un token opaco aleatorio cuyo hash SHA-256 se guarda en la
tabla `sesion` y un interceptor para rutas autenticadas. `FileStorage` se
implementa mediante Strategy: PostgreSQL es la opción predeterminada y puede
activarse `FILE_STORAGE=in-memory` para verificaciones manuales sin persistir
los binarios en la base de datos.

## Fase 4

Se añadieron catálogos públicos, perfil con foto JPG/PNG validada por firma
real, comunidades con creador como primer miembro y unión idempotente, además
de validaciones server-side y consultas con JOIN para listados. Estas rutas
quedan listas para conectarse al frontend durante la Fase 5.

## Fase 5

El frontend quedó conectado a la API real mediante `VITE_API_URL`. Las
solicitudes autenticadas envían el token como `Bearer`, los errores `401`
limpian la sesión y redirigen a `/login`, y las fotos de perfil se resuelven
contra la URL del backend. Los materiales muestran autor y asignatura reales y
ahora tienen descarga autenticada desde `/api/materiales/{id}/archivo`.

Se verificaron los flujos de registro, login, publicaciones y filtros,
detalle/comentarios/eliminación, materiales, comunidades y perfil a nivel de
servicios y componentes. No quedan datos simulados ni un panel de estados del
prototipo en `frontend/src`.

## Fase 6: despliegue en Render

La base PostgreSQL se crea en Render y no se incluye en el repositorio.

### 1. Crear PostgreSQL

1. En Render, crea un recurso **PostgreSQL**.
2. Ejecuta el contenido de `database/schema.sql` y después
   `database/seed.sql` usando la consola SQL de Render o `psql`.
3. Para el Web Service usa la **Internal Database URL** de Render como
   `DB_URL`. Esa URL normalmente no requiere `?sslmode=require`.
4. Para conectarte desde tu computador usa la **External Database URL** y
   agrega `?sslmode=require` si Render no la incluye.

No guardes ninguna de esas URLs, usuarios o contraseñas en el repositorio.

### 2. Crear el Web Service del backend

1. Crea un **Web Service** conectado al repositorio.
2. Selecciona **Docker** como runtime.
3. Define `backend` como **Root Directory**.
4. Render utilizará [`backend/Dockerfile`](./backend/Dockerfile), que compila
   con Java 21 dentro del contenedor.
5. Configura el health check path como `/api/salud`.
6. Define estas variables:

| Variable | Valor |
|---|---|
| `DB_URL` | Internal Database URL de PostgreSQL |
| `DB_USER` | Usuario de la base de Render |
| `DB_PASSWORD` | Contraseña de la base de Render |
| `CORS_ORIGINS` | URL final del Static Site, sin `/` final |
| `DOMINIO_CORREO` | `udea.edu.co` |
| `SESION_HORAS` | `8` |
| `FILE_STORAGE` | `postgres` |

Render proporciona `PORT`; el backend escucha `server.port=${PORT:8080}`.

### 3. Crear el Static Site del frontend

1. Crea un **Static Site** conectado al mismo repositorio.
2. Define `frontend` como **Root Directory**.
3. Usa `corepack pnpm install --frozen-lockfile && corepack pnpm build` como
   Build Command.
4. Usa `dist` como Publish Directory.
5. Define `VITE_API_URL` con la URL pública del Web Service, por ejemplo
   `https://agora-backend.onrender.com`.

En el Static Site de Render, abre **Redirects/Rewrites** y guarda una regla
con **Source** `/*`, **Destination** `/index.html` y **Action** `Rewrite`.
Esto permite abrir o recargar directamente rutas como `/login` y `/registro`.

### 4. Conectar CORS y verificar

Después de conocer la URL del Static Site, actualiza `CORS_ORIGINS` en el Web
Service con esa URL y reinicia el servicio. Verifica:

```powershell
curl.exe -i https://agora-backend.onrender.com/api/salud
```

Después abre el Static Site y prueba registro, login, publicaciones,
comentarios, materiales, comunidades y perfil.

La base gratuita de Render expira a los 30 días. El Web Service se apaga tras
15 minutos de inactividad y puede tardar cerca de un minuto en despertar.
