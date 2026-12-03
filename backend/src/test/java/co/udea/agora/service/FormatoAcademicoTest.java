package co.udea.agora.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import co.udea.agora.exception.ValidacionException;
import co.udea.agora.repository.MaterialRepository;
import co.udea.agora.storage.FileStorage;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.mock.web.MockMultipartFile;

class FormatoAcademicoTest {
    private static final String DOCX = "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
    private byte[] recurso(String extension) throws Exception {
        try (var archivo = getClass().getResourceAsStream("/archivos/guia." + extension)) {
            assertNotNull(archivo);
            return archivo.readAllBytes();
        }
    }

    private void rechaza(String nombre, String mime, byte[] bytes) {
        var materiales = mock(MaterialRepository.class);
        var archivos = mock(FileStorage.class);
        var servicio = new MaterialService(materiales, archivos);
        var entrada = new MockMultipartFile("archivo", nombre, mime, bytes);

        var error = assertThrows(ValidacionException.class,
                () -> servicio.crear(UUID.randomUUID(), "Guía", "Texto", 1L, 1L, entrada));

        assertTrue(error.getCampos().containsKey("archivo"));
        verifyNoInteractions(materiales, archivos);
    }

    @ParameterizedTest
    @CsvSource({
            "docx, application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "pptx, application/vnd.openxmlformats-officedocument.presentationml.presentation",
            "xlsx, application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
    })
    void reconoceDocumentosOfficeReales(String extension, String mime) throws Exception {
        byte[] archivo = recurso(extension);
        assertDoesNotThrow(() -> FormatoAcademico.validar("GUIA." + extension.toUpperCase(), mime, archivo));
    }

    @Test
    void rechazaHojaDeCalculoDeclaradaComoDocumento() throws Exception {
        rechaza("guia.docx", DOCX, recurso("xlsx"));
    }

    @Test
    void rechazaMimeIncompatible() throws Exception {
        rechaza("guia.docx", "application/pdf", recurso("docx"));
    }

    @Test
    void rechazaExtensionIncompatible() throws Exception {
        rechaza("guia.zip", DOCX, recurso("docx"));
    }

    @Test
    void rechazaPdfConFirmaPeroSinDocumento() {
        rechaza("guia.pdf", "application/pdf", "%PDF-1.4\nTexto\n%%EOF".getBytes(StandardCharsets.US_ASCII));
    }

    @Test
    void rechazaZipConPartePrincipalSinEstructuraWord() throws Exception {
        Map<String, String> partes = Map.of(
                "[Content_Types].xml", "<Types xmlns='http://schemas.openxmlformats.org/package/2006/content-types'>"
                        + "<Override PartName='/word/document.xml' ContentType='" + DOCX + ".main+xml'/></Types>",
                "_rels/.rels", "<Relationships xmlns='http://schemas.openxmlformats.org/package/2006/relationships'>"
                        + "<Relationship Id='rId1' Target='word/document.xml' Type='http://schemas.openxmlformats.org/"
                        + "officeDocument/2006/relationships/officeDocument'/></Relationships>",
                "word/document.xml", "<otro/>");
        var salida = new ByteArrayOutputStream();
        try (var zip = new ZipOutputStream(salida)) {
            for (var parte : partes.entrySet()) {
                zip.putNextEntry(new ZipEntry(parte.getKey()));
                zip.write(parte.getValue().getBytes(StandardCharsets.UTF_8));
                zip.closeEntry();
            }
        }
        rechaza("guia.docx", DOCX, salida.toByteArray());
    }
}
