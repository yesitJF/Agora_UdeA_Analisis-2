package co.udea.agora.integracion;

import static org.junit.jupiter.api.Assertions.assertEquals;

import co.udea.agora.service.ArchivosPrueba;
import co.udea.agora.service.MaterialService;
import co.udea.agora.service.PublicacionService;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.mock.web.MockMultipartFile;

class AceptacionNavegador extends PruebaConPostgres {
    @LocalServerPort int puerto;
    @Autowired PublicacionService publicaciones;
    @Autowired MaterialService materiales;

    @Test
    void ejecutaPlaywrightSobreElReleaseLocal() throws Exception {
        String clave = UUID.randomUUID().toString();
        String alumno = crearCuenta("Estudiante de prueba", clave);
        String admin = crearCuenta("Administrador de prueba", clave);
        jdbc.update("UPDATE usuario SET tipo='ADMINISTRADOR' WHERE correo=?", admin);
        var autor = acceso.login(admin, clave).usuario().id();
        long conversacion = publicaciones.crear(autor, "Taller de álgebra para estudiantes", "Conversación QA", "Académico", Map.of(), null);
        long reportable = publicaciones.crear(autor, "Contenido para moderación", "Publicación QA", "General", Map.of(), null);
        long anterior = publicaciones.crear(autor, "Evento anterior QA", "Expirado", "Anuncio",
                Map.of("tipo", "Evento", "vigencia", "2099-01-01"), null);
        jdbc.update("UPDATE publicacion SET atributos=jsonb_set(atributos,'{vigencia}',to_jsonb('2001-01-01'::text)) WHERE id=?", anterior);
        byte[] bytes = ArchivosPrueba.pdf(0);
        var archivo = new MockMultipartFile("archivo", "guia.pdf", "application/pdf", bytes);
        materiales.crear(autor, "Guía original QA", "Álgebra", 1L, 1L, archivo);
        materiales.crear(autor, "Historia alternativa QA", "Otra asignatura", 2L, 2L, archivo);
        Path carpeta = Files.createDirectories(Path.of("target", "aceptacion")).toAbsolutePath();
        Files.write(carpeta.resolve("guia.pdf"), bytes);
        Files.write(carpeta.resolve("perfil.png"), ArchivosPrueba.pngUnMiB());

        var proceso = new ProcessBuilder("node", "node_modules/@playwright/test/cli.js", "test")
                .directory(Path.of("../frontend").toFile()).redirectErrorStream(true)
                .redirectOutput(carpeta.resolve("ejecucion.log").toFile());
        var env = proceso.environment();
        env.put("VITE_API_URL", "http://127.0.0.1:" + puerto);
        env.put("QA_ALUMNO", alumno);
        env.put("QA_ADMIN", admin);
        env.put("QA_CLAVE", clave);
        env.put("QA_ARCHIVOS", carpeta.toString());
        env.put("QA_CONVERSACION", Long.toString(conversacion));
        env.put("QA_REPORTABLE", Long.toString(reportable));

        assertEquals(0, proceso.start().waitFor(), "Consultar el informe de Playwright");
    }
}
