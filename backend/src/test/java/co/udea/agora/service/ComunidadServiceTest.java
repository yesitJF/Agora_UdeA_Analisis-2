package co.udea.agora.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import co.udea.agora.exception.ApiException;
import co.udea.agora.repository.ComunidadRepository;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;

class ComunidadServiceTest {
    private final ComunidadRepository repo = mock(ComunidadRepository.class);
    private final ComunidadService servicio = new ComunidadService(repo);
    private final UUID usuario = UUID.randomUUID();

    @Test
    @DisplayName("CP-HU11-E crea comunidad de interes")
    void creaComunidadDeInteres() throws Exception {
        String descripcion = "x".repeat(100);
        when(repo.crear("Semillero de IA", descripcion, "Interés", usuario)).thenReturn(5L);

        var id = servicio.crear(" Semillero de IA ", " " + descripcion + " ", "Interés", usuario);

        assertEquals(5L, id);
        verify(repo).crear("Semillero de IA", descripcion, "Interés", usuario);
    }

    @Test
    @DisplayName("CP-HU11-X informa nombre duplicado")
    void informaNombreDuplicado() throws Exception {
        when(repo.crear("Semillero", "Descripción", "Interés", usuario)).thenThrow(new DuplicateKeyException("nombre"));

        var error = assertThrows(ApiException.class, () -> servicio.crear("Semillero", "Descripción", "Interés", usuario));

        assertEquals(HttpStatus.CONFLICT, error.getEstado());
        assertEquals("COMUNIDAD_DUPLICADA", error.getCodigo());
    }

    @Test
    @DisplayName("CP-HU12-E une a comunidad existente")
    void uneAComunidadExistente() throws Exception {
        when(repo.existe(5L)).thenReturn(true);

        servicio.unirse(5L, usuario);

        verify(repo).unirse(5L, usuario);
    }

    @Test
    @DisplayName("CP-HU12-X rechaza comunidad inexistente")
    void rechazaComunidadInexistente() throws Exception {
        var error = assertThrows(ApiException.class, () -> servicio.unirse(99L, usuario));

        assertEquals(HttpStatus.NOT_FOUND, error.getEstado());
        assertEquals("COMUNIDAD_NO_EXISTE", error.getCodigo());
        verify(repo, never()).unirse(anyLong(), any());
    }
}
