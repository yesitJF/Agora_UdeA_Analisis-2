package co.udea.agora.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import co.udea.agora.exception.ApiException;
import co.udea.agora.repository.ModeracionRepository;
import co.udea.agora.repository.PublicacionRepository;
import co.udea.agora.security.UsuarioAutenticado;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.http.HttpStatus;

class ModeracionServiceTest {
    private final ModeracionRepository repo = mock(ModeracionRepository.class);
    private final PublicacionRepository publicaciones = mock(PublicacionRepository.class);
    private final ModeracionService servicio = new ModeracionService(repo, publicaciones);
    private final UUID otroAutor = UUID.randomUUID();
    private final UsuarioAutenticado estudiante = new UsuarioAutenticado(UUID.randomUUID(), "QA", "ESTUDIANTE");
    private final UsuarioAutenticado admin = new UsuarioAutenticado(UUID.randomUUID(), "QA Admin", "ADMINISTRADOR");

    @Test
    @DisplayName("CP-HU18-E registra reporte spam")
    void registraReporteSpam() throws Exception {
        when(repo.bloquearAutorActivo(15)).thenReturn(Optional.of(otroAutor));
        when(repo.crearReporte(15, estudiante.id(), "Spam", null)).thenReturn(true);

        servicio.reportar(15, estudiante, "Spam", null);

        verify(repo).crearReporte(15, estudiante.id(), "Spam", null);
    }

    @Test
    @DisplayName("CP-HU18-X rechaza reporte duplicado")
    void rechazaReporteDuplicado() throws Exception {
        when(repo.bloquearAutorActivo(15)).thenReturn(Optional.of(otroAutor));
        when(repo.crearReporte(15, estudiante.id(), "Spam", null)).thenReturn(false);

        var error = assertThrows(ApiException.class, () -> servicio.reportar(15, estudiante, "Spam", null));

        assertEquals(HttpStatus.CONFLICT, error.getEstado());
        assertEquals("DUPLICADO", error.getCodigo());
    }

    @Test
    @DisplayName("CP-HU19-E resuelve reporte y elimina contenido")
    void resuelveReporteYEliminaContenido() throws Exception {
        when(repo.bloquearPublicacionReportada(4)).thenReturn(Optional.of(15L));
        when(repo.atenderReporte(4, "RESUELTO")).thenReturn(true);

        servicio.resolver(4, true, admin);

        var orden = inOrder(repo, publicaciones);
        orden.verify(repo).atenderReporte(4, "RESUELTO");
        orden.verify(publicaciones).eliminar(15L);
    }

    @Test
    @DisplayName("CP-HU19-X prohibe consultar cola al estudiante")
    void prohibeConsultarColaAlEstudiante() throws Exception {
        var error = assertThrows(ApiException.class, () -> servicio.pendientes(estudiante));

        assertEquals(HttpStatus.FORBIDDEN, error.getEstado());
        assertEquals("SIN_PERMISO", error.getCodigo());
        verifyNoInteractions(repo);
    }

    @Test
    @DisplayName("CP-HU20-E lista usuarios al administrador")
    void listaUsuariosAlAdministrador() throws Exception {
        Map<String, Object> fila = Map.of("nombre", "QA", "correo", "qa@udea.edu.co", "programa", "Pruebas",
                "fecha_registro", "2026-01-01", "estado", "ACTIVO");
        when(repo.usuarios(0, 11)).thenReturn(List.of(fila));

        var resultado = servicio.usuarios(admin, 1);

        assertEquals(List.of(fila), resultado);
        assertFalse(resultado.getFirst().containsKey("contrasena_hash"));
        verify(repo).usuarios(0, 11);
    }

    @Test
    @DisplayName("CP-HU20-X prohibe consultar usuarios al estudiante")
    void prohibeConsultarUsuariosAlEstudiante() throws Exception {
        var error = assertThrows(ApiException.class, () -> servicio.usuarios(estudiante, 1));

        assertEquals(HttpStatus.FORBIDDEN, error.getEstado());
        assertEquals("SIN_PERMISO", error.getCodigo());
        verifyNoInteractions(repo);
    }
}
