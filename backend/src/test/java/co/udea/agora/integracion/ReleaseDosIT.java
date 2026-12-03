package co.udea.agora.integracion;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import co.udea.agora.exception.ApiException;
import co.udea.agora.model.Publicacion;
import co.udea.agora.security.UsuarioAutenticado;
import co.udea.agora.service.ArchivosPrueba;
import co.udea.agora.service.MaterialService;
import co.udea.agora.service.ModeracionService;
import co.udea.agora.service.PublicacionService;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

@AutoConfigureMockMvc
class ReleaseDosIT extends PruebaConPostgres {
    @Autowired PublicacionService publicaciones;
    @Autowired ModeracionService moderacion;
    @Autowired MaterialService materiales;
    @Autowired MockMvc mvc;
    private final String clave = UUID.randomUUID().toString();
    private String correo;
    private String token;
    private UsuarioAutenticado usuario;

    @BeforeEach
    void iniciar() {
        correo = crearCuenta("Estudiante QA", clave);
        var sesion = acceso.login(correo, clave);
        token = sesion.token();
        usuario = sesion.usuario();
    }

    @Test
    void buscaEnTituloYContenidoSinTildesEnOrdenReciente() {
        long primero = publicaciones.crear(usuario.id(), "Taller de álgebra", "Guía", "Académico", Map.of(), null);
        long segundo = publicaciones.crear(usuario.id(), "Guía", "Práctica de álgebra", "Académico", Map.of(), null);
        publicaciones.crear(usuario.id(), "Ciencias", "Material diferente", "Académico", Map.of(), null);

        var filas = publicaciones.listar(null, 1, 10, usuario.id(), "ALGEBRA", true, false, null, null);

        assertThat(filas).extracting(Publicacion::id).containsExactly(segundo, primero);
        assertThat(publicaciones.listar("", 1, 10, usuario.id(), "'%_", true, false, "", "")).isEmpty();
    }

    @Test
    void excluyeAnunciosVencidosEIncluyeHoy() {
        var hoy = LocalDate.now(ZoneId.of("America/Bogota"));
        var datos = Map.of("tipo", "Evento", "vigencia", hoy.toString());
        long vigente = publicaciones.crear(usuario.id(), "Vigente", "QA", "Anuncio", datos, null);
        long vencido = publicaciones.crear(usuario.id(), "Anterior", "QA", "Anuncio", datos, null);
        jdbc.update("UPDATE publicacion SET atributos=jsonb_set(atributos,'{vigencia}',to_jsonb(CAST(? AS text))) WHERE id=?",
                hoy.minusDays(1).toString(), vencido);

        var filas = publicaciones.listar("Anuncio", 1, 10, usuario.id(), "", true, true, "", "");

        assertThat(filas).extracting(Publicacion::id).containsExactly(vigente);
    }

    @Test
    void conservaJsonbYCombinaAmbosFiltrosDeProyecto() {
        var datos = Map.of("area", "Ingeniería", "estado", "Idea", "perfiles", "Diseño");
        long id = publicaciones.crear(usuario.id(), "Proyecto", "QA", "Proyecto", datos, null);
        for (var alterno : java.util.List.of(Map.of("area", "Otra", "estado", "Idea", "perfiles", "QA"),
                Map.of("area", "Ingeniería", "estado", "Finalizado", "perfiles", "QA")))
            publicaciones.crear(usuario.id(), "Otro", "QA", "Proyecto", alterno, null);

        var filas = publicaciones.listar("Proyecto", 1, 10, usuario.id(), "", true, false, "ingeniería", "Idea");

        assertThat(filas).extracting(Publicacion::id).containsExactly(id);
        assertThat(publicaciones.buscar(id, usuario.id()).atributos()).isEqualTo(datos);
        assertThat(jdbc.queryForObject("SELECT pg_typeof(atributos)::text FROM publicacion WHERE id=?", String.class, id))
                .isEqualTo("jsonb");
    }

    @Test
    void impideDuplicadosYResuelveLosReportesDeUnaPublicacion() {
        String otro = crearCuenta("Autor QA", clave);
        var autor = acceso.login(otro, clave).usuario();
        long id = publicaciones.crear(autor.id(), "Reportada", "QA", "General", Map.of(), null);
        moderacion.reportar(id, usuario, "Spam", null);

        var error = catchThrowableOfType(ApiException.class, () -> moderacion.reportar(id, usuario, "Spam", null));

        assertThat(error.getCodigo()).isEqualTo("DUPLICADO");
        assertThat(jdbc.queryForObject("SELECT count(*) FROM reporte WHERE publicacion_id=?", Integer.class, id)).isOne();
        long reporte = jdbc.queryForObject("SELECT id FROM reporte WHERE publicacion_id=?", Long.class, id);
        jdbc.update("UPDATE usuario SET tipo='ADMINISTRADOR' WHERE id=?", autor.id());
        moderacion.resolver(reporte, true, acceso.login(otro, clave).usuario());
        assertThat(jdbc.queryForObject("SELECT estado FROM reporte WHERE id=?", String.class, reporte)).isEqualTo("RESUELTO");
        assertThat(jdbc.queryForObject("SELECT estado FROM publicacion WHERE id=?", String.class, id)).isEqualTo("ELIMINADA");
    }

    @Test
    void interceptorYRolProtegenUsuariosYReportes() throws Exception {
        mvc.perform(get("/api/admin/usuarios")).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value("SESION_REQUERIDA"));
        mvc.perform(get("/api/admin/reportes").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.codigo").value("SIN_PERMISO"));
        mvc.perform(post("/api/admin/reportes/1?eliminar=true").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/usuarios").header("Authorization", "Bearer " + token)).andExpect(status().isForbidden());
        jdbc.update("UPDATE usuario SET tipo='ADMINISTRADOR' WHERE id=?", usuario.id());
        mvc.perform(get("/api/admin/usuarios").header("Authorization", "Bearer " + token)).andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].programa").exists()).andExpect(jsonPath("$.items[*].contrasena_hash").doesNotExist());
    }

    @Test
    void persisteYRecuperaPdfIntegroConFiltroDeAsignatura() throws Exception {
        byte[] bytes = ArchivosPrueba.pdf(0);
        var archivo = new MockMultipartFile("archivo", "guia.pdf", "application/pdf", bytes);
        long id = materiales.crear(usuario.id(), "Guía QA", "Texto", 1L, 1L, archivo);
        materiales.crear(usuario.id(), "Otro", "Texto", 2L, 2L, archivo);

        var filas = materiales.listar(1L, null, usuario.id(), 1, 10);

        assertThat(filas).hasSize(1);
        assertThat(filas.getFirst().id()).isEqualTo(id);
        assertThat(materiales.archivo(id).getContenido()).isEqualTo(bytes);
        mvc.perform(get("/api/materiales/" + id + "/archivo").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andExpect(content().bytes(bytes));
    }

    @Test
    void bcryptTokensDistintosExpiracionYLogout() throws Exception {
        String hash = jdbc.queryForObject("SELECT contrasena_hash FROM usuario WHERE id=?", String.class, usuario.id());
        assertThat(new co.udea.agora.security.BcryptPasswordHasher().matches(clave, hash)).isTrue();
        String nuevo = acceso.login(correo, clave).token();
        assertThat(nuevo).isNotEqualTo(token);
        acceso.logout(nuevo);
        jdbc.update("UPDATE sesion SET expira_en=now()-interval '1 second' WHERE usuario_id=?", usuario.id());
        for (String invalido : java.util.List.of(token, nuevo))
            mvc.perform(get("/api/perfil/me").header("Authorization", "Bearer " + invalido))
                    .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.codigo").value("SESION_INVALIDA"));
    }

    @Test
    void persisteBloqueoYPermiteIngresoAlVencer() {
        for (int i = 0; i < 4; i++) {
            var fallo = catchThrowableOfType(ApiException.class, () -> acceso.login(correo, "incorrecta"));
            assertThat(fallo.getCodigo()).isEqualTo("CREDENCIALES_INVALIDAS");
        }
        var quinto = catchThrowableOfType(ApiException.class, () -> acceso.login(correo, "incorrecta"));
        assertThat(quinto.getCodigo()).isEqualTo("CUENTA_BLOQUEADA");
        var bloqueada = catchThrowableOfType(ApiException.class, () -> acceso.login(correo, clave));
        assertThat(bloqueada.getEstado().value()).isEqualTo(423);
        jdbc.update("UPDATE usuario SET bloqueado_hasta=now()-interval '1 second' WHERE id=?", usuario.id());
        assertThat(acceso.login(correo, clave).usuario()).isEqualTo(usuario);
        assertThat(jdbc.queryForObject("SELECT intentos_fallidos FROM usuario WHERE id=?", Integer.class, usuario.id()))
                .isZero();
    }

    @Test
    void preflightPermiteSoloElOrigenConfigurado() throws Exception {
        mvc.perform(options("/api/perfil/me").header("Origin", "http://127.0.0.1:4177")
                .header("Access-Control-Request-Method", "PUT").header("Access-Control-Request-Headers", "Authorization"))
                .andExpect(status().isOk()).andExpect(header().string("Access-Control-Allow-Origin", "http://127.0.0.1:4177"));
        mvc.perform(options("/api/perfil/me").header("Origin", "https://otro.invalid")
                .header("Access-Control-Request-Method", "PUT"))
                .andExpect(status().isForbidden()).andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }
}
