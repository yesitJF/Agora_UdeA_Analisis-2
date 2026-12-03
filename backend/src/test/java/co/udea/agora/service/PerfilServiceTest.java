package co.udea.agora.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import co.udea.agora.exception.ValidacionException;
import co.udea.agora.repository.PerfilRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.mock.web.MockMultipartFile;

class PerfilServiceTest {
    private final PerfilRepository perfiles = mock(PerfilRepository.class);
    private final PerfilService servicio = new PerfilService(perfiles);
    private final UUID id = UUID.randomUUID();

    @Test
    @DisplayName("CP-HU03-E guarda intereses y foto png")
    void guardaInteresesYFotoPng() throws Exception {
        byte[] bytes = ArchivosPrueba.pngUnMiB();
        var foto = new MockMultipartFile("foto", "perfil.png", "application/octet-stream", bytes);
        var descripcion = "x".repeat(120);
        var intereses = List.of("IA", "datos");
        var perfil = new PerfilRepository.Perfil(id, "QA", 1L, "Programa", 5, descripcion, intereses, bytes, "image/png");
        when(perfiles.buscar(id)).thenReturn(Optional.of(perfil));

        var actualizado = servicio.actualizar(id, "QA", 1L, 5, "IA, datos", descripcion, foto);

        assertEquals(perfil, actualizado);
        verify(perfiles).actualizar(id, "QA", 1L, 5, descripcion, intereses, bytes, "image/png");
    }

    @Test
    @DisplayName("CP-HU03-X rechaza descripcion de301 caracteres")
    void rechazaDescripcionDe301Caracteres() throws Exception {
        var descripcion = "x".repeat(301);

        var error = assertThrows(ValidacionException.class,
                () -> servicio.actualizar(id, "QA", 1L, 5, "IA", descripcion, null));

        assertTrue(error.getCampos().containsKey("descripcion"));
        verifyNoInteractions(perfiles);
    }
}
