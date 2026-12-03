package co.udea.agora.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import co.udea.agora.exception.ValidacionException;
import co.udea.agora.repository.ComentarioRepository;
import co.udea.agora.repository.PublicacionRepository;

class ComentarioServiceTest {
    private final ComentarioRepository comentarios = mock(ComentarioRepository.class);
    private final PublicacionRepository publicaciones = mock(PublicacionRepository.class);
    private final ComentarioService servicio = new ComentarioService(comentarios, publicaciones);
    private final UUID autor = UUID.randomUUID();

    @Test
    @DisplayName("CP-HU07-E guarda comentario recortado")
    void guardaComentarioRecortado() throws Exception {
        var contenido = "x".repeat(40);
        when(publicaciones.existe(15L)).thenReturn(true);
        when(comentarios.crear(15L, autor, contenido)).thenReturn(90L);

        var id = servicio.crear(15L, autor, " " + contenido + " ");

        assertEquals(90L, id);
        verify(comentarios).crear(15L, autor, contenido);
    }

    @Test
    @DisplayName("CP-HU07-X rechaza comentario de501 caracteres")
    void rechazaComentarioDe501Caracteres() throws Exception {
        when(publicaciones.existe(15L)).thenReturn(true);

        var error = assertThrows(ValidacionException.class, () -> servicio.crear(15L, autor, "x".repeat(501)));

        assertTrue(error.getCampos().containsKey("contenido"));
        verifyNoInteractions(comentarios);
    }
}
