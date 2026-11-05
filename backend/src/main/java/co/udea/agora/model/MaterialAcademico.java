package co.udea.agora.model;

import co.udea.agora.exception.ValidacionException;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.UUID;

public class MaterialAcademico {

    private final Long id;
    private final UUID autorId;
    private final Long asignaturaId;
    private final Long programaId;
    private final String titulo;
    private final String descripcion;
    private final String nombreArchivo;
    private final String tipoArchivo;
    private final long tamanoBytes;
    private final byte[] contenido;
    private final OffsetDateTime fecha;

    private MaterialAcademico(Constructor constructor) {
        this.id = constructor.id;
        this.autorId = constructor.autorId;
        this.asignaturaId = constructor.asignaturaId;
        this.programaId = constructor.programaId;
        this.titulo = constructor.titulo;
        this.descripcion = constructor.descripcion;
        this.nombreArchivo = constructor.nombreArchivo;
        this.tipoArchivo = constructor.tipoArchivo;
        this.tamanoBytes = constructor.tamanoBytes;
        this.contenido = constructor.contenido;
        this.fecha = constructor.fecha;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private Long id;
        private UUID autorId;
        private Long asignaturaId;
        private Long programaId;
        private String titulo;
        private String descripcion = "";
        private String nombreArchivo;
        private String tipoArchivo;
        private long tamanoBytes;
        private byte[] contenido;
        private OffsetDateTime fecha;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder autorId(UUID autorId) { this.autorId = autorId; return this; }
        public Builder asignaturaId(Long asignaturaId) { this.asignaturaId = asignaturaId; return this; }
        public Builder programaId(Long programaId) { this.programaId = programaId; return this; }
        public Builder titulo(String titulo) { this.titulo = titulo; return this; }
        public Builder descripcion(String descripcion) { this.descripcion = descripcion; return this; }
        public Builder nombreArchivo(String nombreArchivo) { this.nombreArchivo = nombreArchivo; return this; }
        public Builder tipoArchivo(String tipoArchivo) { this.tipoArchivo = tipoArchivo; return this; }
        public Builder tamanoBytes(long tamanoBytes) { this.tamanoBytes = tamanoBytes; return this; }
        public Builder contenido(byte[] contenido) { this.contenido = contenido; return this; }
        public Builder fecha(OffsetDateTime fecha) { this.fecha = fecha; return this; }

        public MaterialAcademico build() {
            var campos = new HashMap<String, String>();
            if (autorId == null) campos.put("autorId", "El autor es obligatorio.");
            if (asignaturaId == null) campos.put("asignaturaId", "La asignatura es obligatoria.");
            if (programaId == null) campos.put("programaId", "El programa es obligatorio.");
            if (titulo == null || titulo.isBlank()) campos.put("titulo", "El título es obligatorio.");
            if (nombreArchivo == null || nombreArchivo.isBlank()) campos.put("nombreArchivo", "El archivo es obligatorio.");
            if (tipoArchivo == null || tipoArchivo.isBlank()) campos.put("tipoArchivo", "El tipo de archivo es obligatorio.");
            if (tamanoBytes <= 0) campos.put("tamanoBytes", "El tamaño del archivo debe ser positivo.");
            if (!campos.isEmpty()) throw new ValidacionException(campos);
            return new MaterialAcademico(new Constructor(id, autorId, asignaturaId, programaId,
                    titulo, descripcion == null ? "" : descripcion, nombreArchivo, tipoArchivo,
                    tamanoBytes, contenido, fecha));
        }
    }

    private record Constructor(Long id, UUID autorId, Long asignaturaId, Long programaId,
                               String titulo, String descripcion, String nombreArchivo,
                               String tipoArchivo, long tamanoBytes, byte[] contenido,
                               OffsetDateTime fecha) {
    }

    public Long getId() { return id; }
    public UUID getAutorId() { return autorId; }
    public Long getAsignaturaId() { return asignaturaId; }
    public Long getProgramaId() { return programaId; }
    public String getTitulo() { return titulo; }
    public String getDescripcion() { return descripcion; }
    public String getNombreArchivo() { return nombreArchivo; }
    public String getTipoArchivo() { return tipoArchivo; }
    public long getTamanoBytes() { return tamanoBytes; }
    public byte[] getContenido() { return contenido; }
    public OffsetDateTime getFecha() { return fecha; }
}
