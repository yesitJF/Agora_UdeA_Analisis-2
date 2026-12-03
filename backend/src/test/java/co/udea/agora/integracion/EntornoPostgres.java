package co.udea.agora.integracion;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.io.IOException;
import java.net.ServerSocket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.util.FileSystemUtils;
import org.testcontainers.containers.PostgreSQLContainer;

@TestConfiguration(proxyBeanMethods = false)
public class EntornoPostgres {
    record Instancia(String url, String usuario, String clave, AutoCloseable cierre) implements AutoCloseable {
        public void close() throws Exception { cierre.close(); }
    }

    @Bean(destroyMethod = "close")
    Instancia instancia() throws Exception {
        String bin = System.getenv("AGORA_PG17_BIN");
        if (bin != null && !bin.isBlank()) return iniciarLocal(Path.of(bin));
        var pg = new PostgreSQLContainer<>("postgres:17-alpine");
        pg.start();
        return new Instancia(pg.getJdbcUrl(), pg.getUsername(), pg.getPassword(), pg::stop);
    }

    @Bean(destroyMethod = "close")
    HikariDataSource dataSource(Instancia instancia) {
        var config = new HikariConfig();
        config.setJdbcUrl(instancia.url());
        config.setUsername(instancia.usuario());
        config.setPassword(instancia.clave());
        config.setMaximumPoolSize(3);
        return new HikariDataSource(config);
    }

    private Instancia iniciarLocal(Path bin) throws Exception {
        String sufijo = System.getProperty("os.name").startsWith("Windows") ? ".exe" : "";
        Path initdb = bin.resolve("initdb" + sufijo);
        Path ctl = bin.resolve("pg_ctl" + sufijo);
        Path temporal = Files.createTempDirectory("agora-pg17-");
        Path datos = temporal.resolve("datos");
        Path claveArchivo = temporal.resolve("clave");
        String clave = UUID.randomUUID().toString();
        int puerto;
        try (var socket = new ServerSocket(0)) { puerto = socket.getLocalPort(); }
        boolean activo = false;
        try {
            Files.writeString(claveArchivo, clave);
            ejecutar(initdb, "-D", datos.toString(), "-U", "qa", "-A", "scram-sha-256", "--pwfile",
                    claveArchivo.toString(), "--encoding=UTF8", "--locale=C");
            if (!Files.readString(datos.resolve("PG_VERSION")).trim().equals("17"))
                throw new IOException("Las pruebas requieren PostgreSQL 17.");
            Files.delete(claveArchivo);
            ejecutar(ctl, "-D", datos.toString(), "-l", temporal.resolve("postgres.log").toString(),
                    "-o", "-h 127.0.0.1 -p " + puerto, "-w", "start");
            activo = true;
            return new Instancia("jdbc:postgresql://127.0.0.1:" + puerto + "/postgres", "qa", clave, () -> {
                ejecutar(ctl, "-D", datos.toString(), "-m", "fast", "-w", "stop");
                FileSystemUtils.deleteRecursively(temporal);
            });
        } finally {
            if (!activo && !Files.exists(datos.resolve("postmaster.pid"))) FileSystemUtils.deleteRecursively(temporal);
        }
    }

    private void ejecutar(Path binario, String... argumentos) throws Exception {
        var comando = new ArrayList<>(List.of(binario.toString()));
        comando.addAll(List.of(argumentos));
        var proceso = new ProcessBuilder(comando).redirectOutput(ProcessBuilder.Redirect.DISCARD)
                .redirectError(ProcessBuilder.Redirect.INHERIT).start();
        if (proceso.waitFor() != 0) throw new IOException("Falló " + binario.getFileName());
    }
}
