package co.udea.agora.integracion;

import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import co.udea.agora.service.AutenticacionService;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "server.address=127.0.0.1", "app.file-storage=postgres", "app.dominio-correo=udea.edu.co",
        "app.cors-origins=http://127.0.0.1:4177", "app.sesion-horas=8",
        "spring.sql.init.mode=always", "spring.sql.init.encoding=UTF-8",
        "spring.sql.init.schema-locations=file:../database/schema.sql",
        "spring.sql.init.data-locations=classpath:catalogos-prueba.sql"
})
@Import(EntornoPostgres.class)
abstract class PruebaConPostgres {
    @Autowired JdbcTemplate jdbc;
    @Autowired AutenticacionService acceso;

    String crearCuenta(String nombre, String clave) {
        String correo = "qa." + UUID.randomUUID() + "@udea.edu.co";
        acceso.registrar(nombre, correo, 1L, clave);
        return correo;
    }
}
