package co.udea.agora.dto;

import java.util.UUID;

public final class MaterialDtos {
    private MaterialDtos() {}
    public record Autor(UUID id, String nombre) {}
    public record Resumen(Long id, String titulo, String tipoArchivo, String asignatura, String programa, String descripcion, String nombreArchivo, long tamanoBytes,
                          Autor autor, String fecha) {}
    public record Pagina(java.util.List<Resumen> items, boolean hayMas, long total) {}
}
