package co.udea.agora.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import co.udea.agora.exception.ApiException;
import co.udea.agora.exception.ValidacionException;
import co.udea.agora.model.Publicacion;
import co.udea.agora.repository.PublicacionRepository;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Base64;
import java.util.Map;
import org.springframework.http.HttpStatus;

class PublicacionServiceTest {
    private final PublicacionRepository repo = mock(PublicacionRepository.class);
    private final PublicacionService servicio = new PublicacionService(repo);
    private final UUID autor = UUID.randomUUID();

    private java.util.List<Publicacion> publicacionesDeEjemplo(int cantidad, String categoria, String titulo,
                                                                Map<String, String> atributos) {
        return java.util.stream.LongStream.rangeClosed(1, cantidad)
                .mapToObj(id -> new Publicacion(id, autor, "QA", categoria, titulo, "Contenido",
                        "2026-01-01", false, 0, atributos, null)).toList();
    }

    @Test
    @DisplayName("CP-HU04-E crea publicacion academica")
    void creaPublicacionAcademica() throws Exception {
        when(repo.crear(autor, "Taller de cálculo", "Contenido del taller", "Académico", Map.of(), null)).thenReturn(21L);

        var resultado = servicio.crear(autor, " Taller de cálculo ", " Contenido del taller ", "Académico", Map.of(), null);

        assertEquals(21L, resultado);
        verify(repo).crear(autor, "Taller de cálculo", "Contenido del taller", "Académico", Map.of(), null);
    }

    @Test
    @DisplayName("CP-HU04-X rechaza titulo de101 caracteres")
    void rechazaTituloDe101Caracteres() throws Exception {
        var error = assertThrows(ValidacionException.class,
                () -> servicio.crear(autor, "x".repeat(101), "Contenido", "General", Map.of(), null));

        assertTrue(error.getCampos().containsKey("titulo"));
        verifyNoInteractions(repo);
    }

    @Test
    @DisplayName("CP-HU05-E consulta primera pagina")
    void consultaPrimeraPagina() throws Exception {
        var filas = publicacionesDeEjemplo(10, "Académico", "Taller de álgebra para estudiantes",
                Map.of());
        when(repo.listar(null, 1, 10, autor, "", false, false, null, null)).thenReturn(filas);

        var resultado = servicio.listar(null, 1, 10, autor, "", false, false, null, null);

        assertEquals(filas, resultado);
        verify(repo).listar(null, 1, 10, autor, "", false, false, null, null);
    }

    @Test
    @DisplayName("CP-HU05-X rechaza pagina cero")
    void rechazaPaginaCero() throws Exception {
        var error = assertThrows(ValidacionException.class,
                () -> servicio.listar(null, 0, 10, autor, "", false, false, null, null));

        assertTrue(error.getCampos().containsKey("pagina"));
        verifyNoInteractions(repo);
    }

    @Test
    @DisplayName("CP-HU06-E elimina publicacion propia")
    void eliminaPublicacionPropia() throws Exception {
        when(repo.existe(15L)).thenReturn(true);
        when(repo.esAutor(15L, autor)).thenReturn(true);

        servicio.eliminar(15L, autor);

        verify(repo).eliminar(15L);
    }

    @Test
    @DisplayName("CP-HU06-X impide eliminar publicacion ajena")
    void impideEliminarPublicacionAjena() throws Exception {
        when(repo.existe(15L)).thenReturn(true);

        var error = assertThrows(ApiException.class, () -> servicio.eliminar(15L, autor));

        assertEquals(HttpStatus.FORBIDDEN, error.getEstado());
        assertEquals("NO_AUTORIZADO", error.getCodigo());
        verify(repo, never()).eliminar(anyLong());
    }

    @Test
    @DisplayName("CP-HU08-E delega busqueda por palabra")
    void delegaBusquedaPorPalabra() throws Exception {
        var filas = publicacionesDeEjemplo(1, "Académico", "Taller de álgebra para estudiantes",
                Map.of());
        when(repo.listar(null, 1, 10, autor, "ALGEBRA", false, false, null, null)).thenReturn(filas);

        var resultado = servicio.listar(null, 1, 10, autor, "ALGEBRA", false, false, null, null);

        assertEquals(filas, resultado);
        verify(repo).listar(null, 1, 10, autor, "ALGEBRA", false, false, null, null);
    }

    @Test
    @DisplayName("CP-HU08-X rechaza busqueda de dos letras")
    void rechazaBusquedaDeDosLetras() throws Exception {
        var error = assertThrows(ValidacionException.class,
                () -> servicio.listar(null, 1, 10, autor, "ab", false, false, null, null));

        assertTrue(error.getCampos().containsKey("q"));
        verifyNoInteractions(repo);
    }

    @Test
    @DisplayName("CP-HU13-E publica anuncio vigente")
    void publicaAnuncioVigente() throws Exception {
        var hoy = LocalDate.now(ZoneId.of("America/Bogota"));
        var datos = Map.of("tipo", "Evento", "vigencia", hoy.plusDays(7).toString());
        when(repo.crear(autor, "Charla de semilleros", "Descripción", "Anuncio", datos, null)).thenReturn(31L);

        var resultado = servicio.crear(autor, "Charla de semilleros", "Descripción", "Anuncio", datos, null);

        assertEquals(31L, resultado);
        verify(repo).crear(autor, "Charla de semilleros", "Descripción", "Anuncio", datos, null);
    }

    @Test
    @DisplayName("CP-HU13-X rechaza anuncio vencido")
    void rechazaAnuncioVencido() throws Exception {
        var hoy = LocalDate.now(ZoneId.of("America/Bogota"));
        var datos = Map.of("tipo", "Evento", "vigencia", hoy.minusDays(1).toString());

        var error = assertThrows(ValidacionException.class,
                () -> servicio.crear(autor, "Charla de semilleros", "Descripción", "Anuncio", datos, null));

        assertTrue(error.getCampos().containsKey("vigencia"));
        verifyNoInteractions(repo);
    }

    @Test
    @DisplayName("CP-HU14-E consulta anuncios vigentes")
    void consultaAnunciosVigentes() throws Exception {
        var filas = publicacionesDeEjemplo(2, "Anuncio", "Evento",
                Map.of("tipo", "Evento", "vigencia", "2099-01-01"));
        when(repo.listar("Anuncio", 1, 10, autor, "", false, true, null, null)).thenReturn(filas);

        var resultado = servicio.listar("Anuncio", 1, 10, autor, "", false, true, null, null);

        assertEquals(filas, resultado);
        verify(repo).listar("Anuncio", 1, 10, autor, "", false, true, null, null);
    }

    @Test
    @DisplayName("CP-HU14-X rechaza pagina invalida en anuncios")
    void rechazaPaginaInvalidaEnAnuncios() throws Exception {
        var error = assertThrows(ValidacionException.class,
                () -> servicio.listar("Anuncio", 0, 10, autor, "", false, true, null, null));

        assertTrue(error.getCampos().containsKey("pagina"));
        verifyNoInteractions(repo);
    }

    @Test
    @DisplayName("CP-HU15-E publica proyecto")
    void publicaProyecto() throws Exception {
        var datos = Map.of("area", "Ingeniería", "estado", "En desarrollo", "perfiles", "Desarrollador móvil");
        when(repo.crear(autor, "App de reciclaje", "Descripción", "Proyecto", datos, null)).thenReturn(41L);

        var resultado = servicio.crear(autor, "App de reciclaje", "Descripción", "Proyecto", datos, null);

        assertEquals(41L, resultado);
        verify(repo).crear(autor, "App de reciclaje", "Descripción", "Proyecto", datos, null);
    }

    @Test
    @DisplayName("CP-HU15-X rechaza proyecto sin contenido")
    void rechazaProyectoSinContenido() throws Exception {
        var datos = Map.of("area", "Ingeniería", "estado", "En desarrollo", "perfiles", "Desarrollador móvil");

        var error = assertThrows(ValidacionException.class,
                () -> servicio.crear(autor, "App de reciclaje", "", "Proyecto", datos, null));

        assertTrue(error.getCampos().containsKey("contenido"));
        verifyNoInteractions(repo);
    }

    @Test
    @DisplayName("CP-HU16-E delega area y estado")
    void delegaAreaYEstado() throws Exception {
        var filas = publicacionesDeEjemplo(2, "Proyecto", "App de reciclaje",
                Map.of("area", "Ingeniería", "estado", "En desarrollo"));
        when(repo.listar("Proyecto", 1, 10, autor, "", false, false, "Ingeniería", "En desarrollo")).thenReturn(filas);

        var resultado = servicio.listar("Proyecto", 1, 10, autor, "", false, false, "Ingeniería", "En desarrollo");

        assertEquals(filas, resultado);
        verify(repo).listar("Proyecto", 1, 10, autor, "", false, false, "Ingeniería", "En desarrollo");
    }

    @Test
    @DisplayName("CP-HU16-X rechaza tamano cero")
    void rechazaTamanoCero() throws Exception {
        var error = assertThrows(ValidacionException.class,
                () -> servicio.listar("Proyecto", 1, 0, autor, "", false, false, "Ingeniería", "En desarrollo"));

        assertTrue(error.getCampos().containsKey("pagina"));
        verifyNoInteractions(repo);
    }

    @Test
    @DisplayName("CP-HU17-E publica oferta con imagen")
    void publicaOfertaConImagen() throws Exception {
        var datos = Map.of("tipo", "Producto", "precio", "25000", "contacto", "qa@udea.edu.co");
        var imagen = "data:image/png;base64," + Base64.getEncoder().encodeToString(ArchivosPrueba.pngUnMiB());
        when(repo.crear(autor, "Calculadora científica", "Descripción", "Producto o servicio", datos, imagen)).thenReturn(51L);

        var resultado = servicio.crear(autor, "Calculadora científica", "Descripción", "Producto o servicio", datos, imagen);

        assertEquals(51L, resultado);
        verify(repo).crear(autor, "Calculadora científica", "Descripción", "Producto o servicio", datos, imagen);
    }

    @Test
    @DisplayName("CP-HU17-X rechaza precio negativo")
    void rechazaPrecioNegativo() throws Exception {
        var datos = Map.of("tipo", "Producto", "precio", "-500", "contacto", "qa@udea.edu.co");

        var error = assertThrows(ValidacionException.class,
                () -> servicio.crear(autor, "Calculadora científica", "Descripción", "Producto o servicio", datos, null));

        assertTrue(error.getCampos().containsKey("precio"));
        verifyNoInteractions(repo);
    }
}
