package co.udea.agora.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import co.udea.agora.exception.ApiException;
import co.udea.agora.model.Usuario;
import co.udea.agora.repository.SesionRepository;
import co.udea.agora.repository.UsuarioRepository;
import co.udea.agora.security.PasswordHasher;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.HexFormat;
import java.util.Optional;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;

class AutenticacionServiceTest {
    private final UsuarioRepository usuarios = mock(UsuarioRepository.class);
    private final SesionRepository sesiones = mock(SesionRepository.class);
    private final PasswordHasher hasher = mock(PasswordHasher.class);
    private final AutenticacionService servicio = new AutenticacionService(usuarios, sesiones, hasher, "udea.edu.co", 8);
    private final UUID id = UUID.randomUUID();
    private final String correo = "qa.registro@udea.edu.co";
    private final String clave = UUID.randomUUID().toString();

    private void cuentaConIntentos(int intentos) {
        when(usuarios.buscarPorCorreo(correo)).thenReturn(Optional.of(
                new Usuario(id, "Estudiante QA", correo, "hash", 1L, "ESTUDIANTE", "ACTIVO", intentos, null)));
    }

    @Test
    @DisplayName("CP-HU01-E registra con hash")
    void registraConHash() throws Exception {
        when(hasher.hash(clave)).thenReturn("hash");

        servicio.registrar(" Estudiante QA ", correo, 1L, clave);

        verify(usuarios).registrar(eq("Estudiante QA"), eq(correo), eq("hash"), eq(1L), any(UUID.class));
    }

    @Test
    @DisplayName("CP-HU01-X rechaza correo duplicado")
    void rechazaCorreoDuplicado() throws Exception {
        cuentaConIntentos(0);

        var error = assertThrows(ApiException.class, () -> servicio.registrar("QA", correo, 1L, clave));

        assertEquals(HttpStatus.CONFLICT, error.getEstado());
        assertEquals("CORREO_DUPLICADO", error.getCodigo());
        verify(usuarios, never()).registrar(anyString(), anyString(), anyString(), anyLong(), any());
        verifyNoInteractions(hasher);
    }

    @Test
    @DisplayName("CP-HU02-E inicia sesion y guarda solo el hash")
    void iniciaSesionYGuardaSoloElHash() throws Exception {
        cuentaConIntentos(2);
        when(hasher.matches(clave, "hash")).thenReturn(true);
        var inicio = OffsetDateTime.now();

        var sesion = servicio.login(correo, clave);

        assertEquals(id, sesion.usuario().id());
        assertEquals("ESTUDIANTE", sesion.usuario().tipo());
        var hash = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                .digest(sesion.token().getBytes(StandardCharsets.UTF_8)));
        assertNotEquals(sesion.token(), hash);
        verify(usuarios).reiniciarIntentos(id);
        var vence = ArgumentCaptor.forClass(OffsetDateTime.class);
        verify(sesiones).crear(eq(hash), eq(id), vence.capture());
        assertFalse(vence.getValue().isBefore(inicio.plusHours(8)));
        assertFalse(vence.getValue().isAfter(OffsetDateTime.now().plusHours(8)));
    }

    @Test
    @DisplayName("CP-HU02-X bloquea al quinto fallo")
    void bloqueaAlQuintoFallo() throws Exception {
        cuentaConIntentos(4);
        var inicio = OffsetDateTime.now();

        var error = assertThrows(ApiException.class, () -> servicio.login(correo, clave));

        assertEquals(HttpStatus.LOCKED, error.getEstado());
        assertEquals("CUENTA_BLOQUEADA", error.getCodigo());
        var hasta = ArgumentCaptor.forClass(OffsetDateTime.class);
        verify(usuarios).registrarFallo(eq(id), eq(5), hasta.capture());
        assertFalse(hasta.getValue().isBefore(inicio.plusMinutes(15)));
        assertFalse(hasta.getValue().isAfter(OffsetDateTime.now().plusMinutes(15)));
        verifyNoInteractions(sesiones);
    }
}
