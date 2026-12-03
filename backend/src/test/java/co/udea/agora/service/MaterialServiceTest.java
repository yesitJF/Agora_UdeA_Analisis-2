package co.udea.agora.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import co.udea.agora.exception.ValidacionException;
import co.udea.agora.repository.MaterialRepository;
import co.udea.agora.model.MaterialAcademico;
import co.udea.agora.storage.FileStorage;
import java.util.List;
import org.mockito.ArgumentCaptor;
import org.springframework.mock.web.MockMultipartFile;

class MaterialServiceTest {
    private final MaterialRepository materiales = mock(MaterialRepository.class);
    private final FileStorage archivos = mock(FileStorage.class);
    private final MaterialService servicio = new MaterialService(materiales, archivos);
    private final UUID autor = UUID.randomUUID();

    @Test
    @DisplayName("CP-HU09-E guarda pdf de tres mi b")
    void guardaPdfDeTresMiB() throws Exception {
        var bytes = ArchivosPrueba.pdf(3 * 1024 * 1024);
        var archivo = new MockMultipartFile("archivo", "guia.pdf", "application/pdf", bytes);
        when(materiales.crear(any())).thenReturn(7L);

        var id = servicio.crear(autor, "Guía de álgebra lineal", "Descripción", 4L, 1L, archivo);

        assertEquals(7L, id);
        var capturado = ArgumentCaptor.forClass(MaterialAcademico.class);
        verify(materiales).crear(capturado.capture());
        assertEquals("guia.pdf", capturado.getValue().getNombreArchivo());
        assertEquals("application/pdf", capturado.getValue().getTipoArchivo());
        verify(archivos).guardar(7L, bytes);
    }

    @Test
    @DisplayName("CP-HU09-X rechaza zip de25 mi b")
    void rechazaZipDe25MiB() throws Exception {
        var archivo = new MockMultipartFile("archivo", "guia.zip", "application/zip", new byte[25 * 1024 * 1024]);

        var error = assertThrows(ValidacionException.class,
                () -> servicio.crear(autor, "Guía", "Descripción", 4L, 1L, archivo));

        assertTrue(error.getCampos().containsKey("archivo"));
        verifyNoInteractions(materiales, archivos);
    }

    @Test
    @DisplayName("CP-HU10-E lista material de asignatura")
    void listaMaterialDeAsignatura() throws Exception {
        var filas = List.of(mock(MaterialRepository.Resumen.class), mock(MaterialRepository.Resumen.class),
                mock(MaterialRepository.Resumen.class));
        when(materiales.listar(4L, null, null, 1, 10)).thenReturn(filas);

        var resultado = servicio.listar(4L, null, null, 1, 10);

        assertEquals(filas, resultado);
        verify(materiales).listar(4L, null, null, 1, 10);
    }

    @Test
    @DisplayName("CP-HU10-X rechaza pagina mayor de50")
    void rechazaPaginaMayorDe50() throws Exception {
        var error = assertThrows(ValidacionException.class, () -> servicio.listar(4L, null, null, 1, 51));

        assertTrue(error.getCampos().containsKey("pagina"));
        verifyNoInteractions(materiales);
    }
}
