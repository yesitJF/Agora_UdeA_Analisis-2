# 7. Calidad, seguridad y gestión de Ágora UdeA

El 2 de diciembre de 2026 se verificó el Release v2 con Java 21, PostgreSQL 17.12 y Chromium. Pasaron **68 casos**, incluidos los 40 casos unitarios del documento final. La ejecución de referencia se realizó en un clúster local temporal creado por las pruebas.

## 7.1 Calidad del código

`ModeracionService` concentra las reglas de autorización, reporte y resolución. `ModeracionRepository` define las operaciones de persistencia y `ModeracionRepositoryJdbc` ejecuta el SQL parametrizado. Al resolver un reporte con eliminación, el servicio reutiliza la operación existente de `PublicacionRepository` que retira la publicación y cierra sus reportes pendientes. Las operaciones de reporte y resolución conservan sus transacciones y los bloqueos de fila.

Los límites de paginación, búsquedas, fotos, imágenes de ofertas y materiales quedaron en las constantes del backend y del frontend según la capa que los usa. Se conservaron las rutas, formatos de respuesta y componentes visuales del Release v2. Los servicios siguen dependiendo de interfaces de repositorio y `MaterialService` conserva `FileStorage` como punto de extensión.

GitHub Actions instala con el lockfile, comprueba TypeScript, compila Vite y ejecuta Maven con Java 21, Testcontainers y Playwright. El workflow queda preparado para revisión en la rama local. [Workflow](../.github/workflows/calidad.yml)

## 7.2 Gestión de deuda

Las ocho deudas conservan los identificadores, impacto y prioridades del documento original. DT04 recoge la comprobación de rol ya presente en el Release v2. DT02, DT03 y DT07 incluyen mejoras verificables en esta rama. [Registro DT01–DT08](deuda-tecnica.md)

## 7.3 Pruebas unitarias

JUnit 5 y Mockito aíslan los servicios del almacenamiento y de la red. Cada HU tiene un caso exitoso y uno de error. `@DisplayName` vincula cada método con su CP del documento. Se comprueban resultados, errores de campo, códigos HTTP y operaciones de repositorio según cada caso. Los tests de moderación verifican la interfaz extraída. Las consultas reales se ejecutan en integración. [Matriz con los 40 métodos](matriz-trazabilidad.md)

## 7.4 Integración y aceptación

| Suite | Ejecutadas | Exitosas | Fallidas | Omitidas |
|---|---:|---:|---:|---:|
| Casos unitarios del documento | 40 | 40 | 0 | 0 |
| Casos adicionales de formato y rechazo de archivos | 8 | 8 | 0 | 0 |
| Integraciones con Spring y PostgreSQL 17 | 9 | 9 | 0 | 0 |
| Escenarios Playwright de los seis módulos | 11 | 11 | 0 | 0 |
| **Total de casos** | **68** | **68** | **0** | **0** |

Surefire informa 48 pruebas. Failsafe informa 10 métodos JUnit, nueve de integración y uno que ejecuta los once escenarios Playwright. El total de casos cuenta cada escenario del navegador una vez. Maven terminó con `BUILD SUCCESS`. También pasaron `tsc --noEmit` y `vite build`. La rama local aún no tiene una ejecución de GitHub Actions. Testcontainers es el modo predeterminado del workflow. El equipo de referencia usó los binarios locales de PostgreSQL 17 por ausencia de Docker.

### Cobertura de Java

| Alcance de JaCoCo | Líneas | Ramas | Instrucciones |
|---|---:|---:|---:|
| Pruebas unitarias | 323/719 · 44,92 % | 220/434 · 50,69 % | 1.979/5.380 · 36,78 % |
| Unitarias, integración y backend ejercitado por Playwright | **672/719 · 93,46 %** | **287/434 · 66,13 %** | **4.781/5.380 · 88,87 %** |

Se midieron las clases de producción del backend, sin exclusiones específicas del proyecto. Quedan 47 líneas y 147 ramas sin cubrir en el informe conjunto. El porcentaje corresponde a Java. La validación del frontend se acredita con TypeScript, Vite y los escenarios de navegador.

El ZIP contiene los informes HTML, XML y CSV de JaCoCo, los resúmenes originales de Surefire y Failsafe, un extracto de la salida Maven, la ejecución de Playwright y sus capturas. [Descargar evidencias](evidencias-punto7.zip)

## 7.5 Seguridad y riesgos

Las pruebas verifican BCrypt, emisión de tokens distintos, persistencia del hash SHA-256 del token, vencimiento configurable, cierre de sesión, bloqueo al quinto fallo y acceso después de vencer el bloqueo. El interceptor exige sesión y la moderación exige rol administrativo. Se comprobaron preflight CORS permitido y rechazado, control de autoría y búsqueda parametrizada con caracteres literales. La integridad y unicidad de los reportes se comprobaron en PostgreSQL.

La carga de material comprueba el límite de 20 MiB, extensión, MIME y contenido antes de persistirlo. Para PDF, PDFBox abre el documento y comprueba que tiene páginas. Los PDF cifrados que requieren contraseña no se pueden verificar. Para DOCX, PPTX y XLSX se comprueban directorio ZIP, manifiesto de tipos, relación con la parte principal y raíz XML del tipo correspondiente. Se acota el tamaño expandido a 128 MiB y a 10.000 entradas por paquete. El lector XML desactiva DTD y entidades externas. Estas validaciones de estructura no sustituyen un análisis antimalware.

El monitoreo actual expone `/api/salud`. La evaluación de Actuator, las contraseñas de demostración, la eventual migración a cookies y los riesgos operativos están en el registro de deuda. Antes de incorporar usuarios reales deben retirarse o renovarse las credenciales del seed y revocarse sus sesiones.

## Reproducir y tomar capturas

Se requieren JDK 21, Node 24, pnpm 11.25 y el wrapper Maven incluido. Para integración, usar Docker con capacidad para ejecutar contenedores Linux o una instalación de PostgreSQL 17 que incluya `initdb` y `pg_ctl`. La suite ignora las credenciales de Render, crea una base nueva e inicializa únicamente ese entorno con el esquema del proyecto y catálogos sintéticos. El perfil de aceptación crea cuentas y contraseñas efímeras.

Desde la raíz del repositorio en PowerShell, preparar el frontend y Chromium.

```powershell
Set-Location frontend
pnpm install --frozen-lockfile
pnpm exec tsc --noEmit
pnpm build
pnpm exec playwright install chromium
Set-Location ../backend
```

Para ejecutar solo las unitarias, usar `.\mvnw.cmd test`. Para añadir integración con PostgreSQL, usar `.\mvnw.cmd verify`. Para ejecutar también los once escenarios de aceptación y guardar el log completo, usar el perfil siguiente. El puerto local 4177 debe estar libre. La API y PostgreSQL reciben puertos efímeros.

```powershell
New-Item -ItemType Directory -Force target | Out-Null
.\mvnw.cmd -B -ntp -Paceptacion verify -l target/punto7-maven.log
Get-Content target/punto7-maven.log -Tail 15
```

Con Docker, dejar `AGORA_PG17_BIN` sin definir. Para repetir el modo de la ejecución de referencia, definir `$env:AGORA_PG17_BIN` con la ruta a la carpeta `bin` de PostgreSQL 17 antes de invocar Maven. Esta opción inicia y detiene un clúster nuevo en loopback. No acepta una URL de base existente. En Linux usar `bash ./mvnw` en lugar de `.\mvnw.cmd` y preparar Chromium con `pnpm exec playwright install --with-deps chromium`.

1. Para la captura de Maven, mostrar las líneas `Tests run` de Surefire y Failsafe y el `BUILD SUCCESS` de la misma ejecución.
2. Abrir `backend/target/site/jacoco/index.html` para la cobertura unitaria y `backend/target/site/jacoco-total/index.html` para la conjunta. Capturar la fila Total con las cabeceras visibles.
3. Desde `frontend`, ejecutar `pnpm exec playwright show-report ../backend/target/aceptacion/html --host 127.0.0.1`. Abrir un escenario de cada módulo y su adjunto **Resultado visible**. El informe local conserva las once capturas y el XML está en `backend/target/aceptacion/playwright.xml`.
4. Para una captura de CI, usar una ejecución real posterior a la revisión y publicación de la rama. El resultado local y el de GitHub Actions tienen evidencias separadas.
