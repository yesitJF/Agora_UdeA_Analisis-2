# Matriz de trazabilidad del punto 7

Ejecución local del 2 de diciembre de 2026 en la rama `feature/calidad-seguridad-punto7`. Cada fila corresponde a un caso ejecutado. La verificación de SQL, almacenamiento y roles por HTTP figura debajo de los casos unitarios.

## Casos unitarios del documento

| HU | Caso | Escenario y resultado esperado | Método JUnit | Resultado |
|---|---|---|---|---|
| HU1 · Registro | CP-HU01-E | Nombre recortado, hash y UUID al guardar | [registraConHash](../backend/src/test/java/co/udea/agora/service/AutenticacionServiceTest.java) | Aprobada |
| HU1 · Registro | CP-HU01-X | Correo duplicado → 409 CORREO_DUPLICADO | [rechazaCorreoDuplicado](../backend/src/test/java/co/udea/agora/service/AutenticacionServiceTest.java) | Aprobada |
| HU2 · Inicio de sesión | CP-HU02-E | Reinicia dos intentos, devuelve identidad y token y persiste SHA-256 con vencimiento | [iniciaSesionYGuardaSoloElHash](../backend/src/test/java/co/udea/agora/service/AutenticacionServiceTest.java) | Aprobada |
| HU2 · Inicio de sesión | CP-HU02-X | Quinto fallo → 423 CUENTA_BLOQUEADA por 15 minutos | [bloqueaAlQuintoFallo](../backend/src/test/java/co/udea/agora/service/AutenticacionServiceTest.java) | Aprobada |
| HU3 · Edición de perfil | CP-HU03-E | Foto PNG de 1 MiB, descripción de 120 caracteres e intereses separados | [guardaInteresesYFotoPng](../backend/src/test/java/co/udea/agora/service/PerfilServiceTest.java) | Aprobada |
| HU3 · Edición de perfil | CP-HU03-X | Descripción de 301 caracteres → campo descripcion | [rechazaDescripcionDe301Caracteres](../backend/src/test/java/co/udea/agora/service/PerfilServiceTest.java) | Aprobada |
| HU4 · Crear publicación | CP-HU04-E | Académico con título y contenido recortados → ID 21 | [creaPublicacionAcademica](../backend/src/test/java/co/udea/agora/service/PublicacionServiceTest.java) | Aprobada |
| HU4 · Crear publicación | CP-HU04-X | Título de 101 caracteres → campo titulo | [rechazaTituloDe101Caracteres](../backend/src/test/java/co/udea/agora/service/PublicacionServiceTest.java) | Aprobada |
| HU5 · Publicaciones recientes | CP-HU05-E | Primera página de 10 elementos devueltos por el repositorio | [consultaPrimeraPagina](../backend/src/test/java/co/udea/agora/service/PublicacionServiceTest.java) | Aprobada |
| HU5 · Publicaciones recientes | CP-HU05-X | Página 0 → campo pagina | [rechazaPaginaCero](../backend/src/test/java/co/udea/agora/service/PublicacionServiceTest.java) | Aprobada |
| HU6 · Eliminar publicación | CP-HU06-E | El autor elimina la publicación 15 una sola vez | [eliminaPublicacionPropia](../backend/src/test/java/co/udea/agora/service/PublicacionServiceTest.java) | Aprobada |
| HU6 · Eliminar publicación | CP-HU06-X | Otro usuario → 403 NO_AUTORIZADO | [impideEliminarPublicacionAjena](../backend/src/test/java/co/udea/agora/service/PublicacionServiceTest.java) | Aprobada |
| HU7 · Comentar | CP-HU07-E | Comentario de 40 caracteres, recortado → ID 90 | [guardaComentarioRecortado](../backend/src/test/java/co/udea/agora/service/ComentarioServiceTest.java) | Aprobada |
| HU7 · Comentar | CP-HU07-X | 501 caracteres → campo contenido | [rechazaComentarioDe501Caracteres](../backend/src/test/java/co/udea/agora/service/ComentarioServiceTest.java) | Aprobada |
| HU8 · Buscar | CP-HU08-E | Delega ALGEBRA y devuelve el taller de álgebra | [delegaBusquedaPorPalabra](../backend/src/test/java/co/udea/agora/service/PublicacionServiceTest.java) | Aprobada |
| HU8 · Buscar | CP-HU08-X | Dos caracteres → campo q | [rechazaBusquedaDeDosLetras](../backend/src/test/java/co/udea/agora/service/PublicacionServiceTest.java) | Aprobada |
| HU9 · Publicar material | CP-HU09-E | PDF real de 3 MiB → ID 7, nombre, MIME y bytes conservados | [guardaPdfDeTresMiB](../backend/src/test/java/co/udea/agora/service/MaterialServiceTest.java) | Aprobada |
| HU9 · Publicar material | CP-HU09-X | ZIP de 25 MiB → campo archivo, sin persistencia | [rechazaZipDe25MiB](../backend/src/test/java/co/udea/agora/service/MaterialServiceTest.java) | Aprobada |
| HU10 · Consultar material | CP-HU10-E | Asignatura 4 devuelve tres resúmenes | [listaMaterialDeAsignatura](../backend/src/test/java/co/udea/agora/service/MaterialServiceTest.java) | Aprobada |
| HU10 · Consultar material | CP-HU10-X | Tamaño 51 → campo pagina | [rechazaPaginaMayorDe50](../backend/src/test/java/co/udea/agora/service/MaterialServiceTest.java) | Aprobada |
| HU11 · Crear comunidad | CP-HU11-E | Nombre y descripción recortados, tipo Interés → ID 5 | [creaComunidadDeInteres](../backend/src/test/java/co/udea/agora/service/ComunidadServiceTest.java) | Aprobada |
| HU11 · Crear comunidad | CP-HU11-X | Nombre duplicado → 409 COMUNIDAD_DUPLICADA | [informaNombreDuplicado](../backend/src/test/java/co/udea/agora/service/ComunidadServiceTest.java) | Aprobada |
| HU12 · Unirse a comunidad | CP-HU12-E | Registra una membresía en la comunidad 5 | [uneAComunidadExistente](../backend/src/test/java/co/udea/agora/service/ComunidadServiceTest.java) | Aprobada |
| HU12 · Unirse a comunidad | CP-HU12-X | Comunidad 99 inexistente → 404 COMUNIDAD_NO_EXISTE | [rechazaComunidadInexistente](../backend/src/test/java/co/udea/agora/service/ComunidadServiceTest.java) | Aprobada |
| HU13 · Publicar anuncio | CP-HU13-E | Evento con vigencia de hoy + 7 días → ID 31 | [publicaAnuncioVigente](../backend/src/test/java/co/udea/agora/service/PublicacionServiceTest.java) | Aprobada |
| HU13 · Publicar anuncio | CP-HU13-X | Vigencia de ayer → campo vigencia | [rechazaAnuncioVencido](../backend/src/test/java/co/udea/agora/service/PublicacionServiceTest.java) | Aprobada |
| HU14 · Consultar anuncios | CP-HU14-E | Delega categoría Anuncio y vigentes=true, recibe dos filas | [consultaAnunciosVigentes](../backend/src/test/java/co/udea/agora/service/PublicacionServiceTest.java) | Aprobada |
| HU14 · Consultar anuncios | CP-HU14-X | Página 0 del tablero → campo pagina | [rechazaPaginaInvalidaEnAnuncios](../backend/src/test/java/co/udea/agora/service/PublicacionServiceTest.java) | Aprobada |
| HU15 · Publicar proyecto | CP-HU15-E | Área, estado y perfiles se entregan al repositorio → ID 41 | [publicaProyecto](../backend/src/test/java/co/udea/agora/service/PublicacionServiceTest.java) | Aprobada |
| HU15 · Publicar proyecto | CP-HU15-X | Descripción vacía → campo contenido | [rechazaProyectoSinContenido](../backend/src/test/java/co/udea/agora/service/PublicacionServiceTest.java) | Aprobada |
| HU16 · Explorar proyectos | CP-HU16-E | Delega Ingeniería y En desarrollo, devuelve dos proyectos | [delegaAreaYEstado](../backend/src/test/java/co/udea/agora/service/PublicacionServiceTest.java) | Aprobada |
| HU16 · Explorar proyectos | CP-HU16-X | Tamaño 0 → campo pagina | [rechazaTamanoCero](../backend/src/test/java/co/udea/agora/service/PublicacionServiceTest.java) | Aprobada |
| HU17 · Publicar oferta | CP-HU17-E | Producto con PNG de 1 MiB, precio y contacto → ID 51 | [publicaOfertaConImagen](../backend/src/test/java/co/udea/agora/service/PublicacionServiceTest.java) | Aprobada |
| HU17 · Publicar oferta | CP-HU17-X | Precio negativo → campo precio | [rechazaPrecioNegativo](../backend/src/test/java/co/udea/agora/service/PublicacionServiceTest.java) | Aprobada |
| HU18 · Reportar | CP-HU18-E | Registra Spam sobre una publicación activa de otro autor | [registraReporteSpam](../backend/src/test/java/co/udea/agora/service/ModeracionServiceTest.java) | Aprobada |
| HU18 · Reportar | CP-HU18-X | Conflicto de inserción → 409 DUPLICADO | [rechazaReporteDuplicado](../backend/src/test/java/co/udea/agora/service/ModeracionServiceTest.java) | Aprobada |
| HU19 · Moderar | CP-HU19-E | Resuelve el reporte 4 y elimina la publicación 15 | [resuelveReporteYEliminaContenido](../backend/src/test/java/co/udea/agora/service/ModeracionServiceTest.java) | Aprobada |
| HU19 · Moderar | CP-HU19-X | Estudiante consulta pendientes → 403 SIN_PERMISO | [prohibeConsultarColaAlEstudiante](../backend/src/test/java/co/udea/agora/service/ModeracionServiceTest.java) | Aprobada |
| HU20 · Administrar usuarios | CP-HU20-E | Solicita 10 filas y una de anticipación, desde desplazamiento 0 | [listaUsuariosAlAdministrador](../backend/src/test/java/co/udea/agora/service/ModeracionServiceTest.java) | Aprobada |
| HU20 · Administrar usuarios | CP-HU20-X | Estudiante lista usuarios → 403 SIN_PERMISO | [prohibeConsultarUsuariosAlEstudiante](../backend/src/test/java/co/udea/agora/service/ModeracionServiceTest.java) | Aprobada |

## Integración en PostgreSQL 17

| Historias o riesgo | Comprobación en la aplicación y en PostgreSQL | Resultado |
|---|---|---|
| HU1, HU2 · BCrypt, sesiones distintas, vencimiento y revocación | [bcryptTokensDistintosExpiracionYLogout](../backend/src/test/java/co/udea/agora/integracion/ReleaseDosIT.java) | Aprobada |
| HU5, HU8 · orden, normalización y símbolos literales en búsquedas parametrizadas | [buscaEnTituloYContenidoSinTildesEnOrdenReciente](../backend/src/test/java/co/udea/agora/integracion/ReleaseDosIT.java) | Aprobada |
| HU15, HU16 · JSONB y filtros combinados | [conservaJsonbYCombinaAmbosFiltrosDeProyecto](../backend/src/test/java/co/udea/agora/integracion/ReleaseDosIT.java) | Aprobada |
| HU13, HU14 · vigencia según Bogotá | [excluyeAnunciosVencidosEIncluyeHoy](../backend/src/test/java/co/udea/agora/integracion/ReleaseDosIT.java) | Aprobada |
| HU18, HU19 · unicidad y resolución persistida | [impideDuplicadosYResuelveLosReportesDeUnaPublicacion](../backend/src/test/java/co/udea/agora/integracion/ReleaseDosIT.java) | Aprobada |
| HU2, HU19, HU20 · interceptor, HTTP 401 y 403, datos del administrador | [interceptorYRolProtegenUsuariosYReportes](../backend/src/test/java/co/udea/agora/integracion/ReleaseDosIT.java) | Aprobada |
| HU2 · cinco fallos, bloqueo vigente y acceso tras vencer | [persisteBloqueoYPermiteIngresoAlVencer](../backend/src/test/java/co/udea/agora/integracion/ReleaseDosIT.java) | Aprobada |
| HU9, HU10 · BYTEA, filtro y descarga autenticada | [persisteYRecuperaPdfIntegroConFiltroDeAsignatura](../backend/src/test/java/co/udea/agora/integracion/ReleaseDosIT.java) | Aprobada |
| CORS · origen admitido y origen rechazado | [preflightPermiteSoloElOrigenConfigurado](../backend/src/test/java/co/udea/agora/integracion/ReleaseDosIT.java) | Aprobada |

## Casos adicionales de archivos

Las ocho ejecuciones de `FormatoAcademicoTest` cubren tres documentos Office reales (DOCX, PPTX, XLSX), un XLSX declarado DOCX, un MIME incompatible, una extensión incompatible, un PDF sin estructura y un ZIP con manifiesto y relaciones pero con una raíz XML ajena a Word. Las cinco entradas rechazadas se comprueban antes de escribir metadatos o contenido. Las ocho pasaron.

## Escenarios de aceptación del Word

La precondición corresponde a Given. La acción y la observación resumen When y Then. Los identificadores también encabezan los casos del informe de Playwright.

| Escenario | HU | Precondición | Acción y observación | Resultado |
|---|---|---|---|---|
| 1.1 Registro institucional y primer inicio de sesión | HU1 | Registro con datos institucionales | Se crea una cuenta con programa y clave y se ingresa desde la confirmación. | Aprobada |
| 1.2 Edición de perfil con foto e intereses | HU3 | Perfil de estudiante autenticado | Se guardan semestre, intereses y PNG. Tras recargar se leen los datos y la imagen. | Aprobada |
| 2.1 Creación de publicación clasificada | HU4 | Publicación académica | La nueva publicación encabeza el listado con su categoría y aparece al filtrar. | Aprobada |
| 2.2 Búsqueda de ALGEBRA en menos de tres segundos | HU8 | Taller de álgebra y otra publicación | ALGEBRA devuelve el taller y excluye el otro título antes de tres segundos. | Aprobada |
| 2.3 Comentarios en orden y contador de respuestas | HU7 | Publicación ajena activa | Dos comentarios conservan orden, autor y fecha. El listado muestra dos respuestas. | Aprobada |
| 3.1 Carga de PDF asociado a una asignatura | HU9 | PDF, asignatura y programa | El formulario publica el recurso en el catálogo con su asignatura. | Aprobada |
| 3.2 Filtrado y descarga íntegra del archivo original | HU10 | Materiales de dos asignaturas | El filtro excluye la otra asignatura y la descarga conserva nombre y bytes. | Aprobada |
| 4.1 Creación de comunidad y unión de otro estudiante | HU11, HU12 | Comunidad nueva y segundo usuario | El creador queda como primer miembro. Tras Unirme, el contador llega a dos. | Aprobada |
| 5.1 Anuncio futuro visible y anuncio vencido excluido | HU13, HU14 | Vigencia futura y anuncio ya vencido | El tablero presenta el evento futuro y excluye el vencido. | Aprobada |
| 5.2 Metadatos y filtros de proyectos y ofertas | HU15, HU16, HU17 | Proyecto en Idea y oferta de servicio | Se recuperan perfiles y contacto, se filtra el proyecto y se verifica el tablero de ofertas. | Aprobada |
| 6.1 Reporte, resolución y consulta administrativa | HU18, HU19, HU20 | Reporte estudiantil por Spam | El administrador elimina el contenido, vacía la cola y consulta programa, fecha y estado. | Aprobada |

La ejecución de Maven incluye un método JUnit que lanza Playwright y comprueba su código de salida. Se cuentan los 11 escenarios del navegador una sola vez. El informe contiene capturas de cada escenario. [Código de aceptación](../frontend/e2e/punto7.spec.ts) · [Informes y reproducción](punto-7.md)
