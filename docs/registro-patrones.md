# Registro de patrones

Este archivo se actualizará al finalizar cada fase.

| Patrón | Clase(s) | Archivo(s) | Fase | Motivo |
|---|---|---|---|---|
| GRASP Controller | `SaludController` | `backend/src/main/java/co/udea/agora/controller/SaludController.java` | 1 | Recibe la petición HTTP y devuelve la respuesta sin contener acceso a datos ni reglas de negocio. |
| GRASP Pure Fabrication | `ManejadorGlobalExcepciones` | `backend/src/main/java/co/udea/agora/exception/ManejadorGlobalExcepciones.java` | 1 | Centraliza la traducción de excepciones a respuestas HTTP uniformes. |
| GRASP Information Expert | `Publicacion`, `Usuario` | `backend/src/main/java/co/udea/agora/model/Publicacion.java`, `backend/src/main/java/co/udea/agora/model/Usuario.java` | 2 | Los modelos conocen validaciones y decisiones propias de sus datos, como categorías, título y bloqueo. |
| GRASP Controller | `AuthController`, `PublicacionController`, `MaterialController` | `backend/src/main/java/co/udea/agora/controller/` | 2 | Reciben solicitudes, delegan al servicio y transforman la respuesta sin ejecutar SQL. |
| GRASP Low Coupling | Servicios y repositorios | `backend/src/main/java/co/udea/agora/service/`, `backend/src/main/java/co/udea/agora/repository/` | 2 | Los servicios dependen de interfaces de repositorio y no de las implementaciones JDBC. |
| Adapter | `PasswordHasher`, `BcryptPasswordHasher` | `backend/src/main/java/co/udea/agora/security/PasswordHasher.java`, `backend/src/main/java/co/udea/agora/security/BcryptPasswordHasher.java` | 3.1 | Aísla la API de BCrypt detrás de una interfaz para que `AutenticacionService` no dependa de la librería concreta. |
| Builder | `MaterialAcademico.Builder` | `backend/src/main/java/co/udea/agora/model/MaterialAcademico.java` | 3.2 | Construye materiales paso a paso y centraliza en `build()` la validación de sus campos obligatorios. |
| Strategy | `FileStorage`, `PostgresFileStorage`, `InMemoryFileStorage` | `backend/src/main/java/co/udea/agora/storage/` | 3.3 | Permite cambiar el almacenamiento de binarios por propiedad sin acoplar `MaterialService` a PostgreSQL. |
| GRASP Information Expert | `PerfilService`, `ComunidadService` | `backend/src/main/java/co/udea/agora/service/PerfilService.java`, `backend/src/main/java/co/udea/agora/service/ComunidadService.java` | 4 | Cada servicio concentra las reglas de validación y operaciones de su concepto. |
| GRASP Controller | `CatalogoController`, `PerfilController`, `ComunidadController` | `backend/src/main/java/co/udea/agora/controller/` | 4 | Expone HTTP y delega las decisiones a servicios, sin SQL ni reglas de negocio. |
