package co.udea.agora.service;

import co.udea.agora.exception.ApiException;
import co.udea.agora.exception.ValidacionException;
import co.udea.agora.repository.ComunidadRepository;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ComunidadService {
    private static final java.util.List<String> TIPOS = java.util.List.of("Carrera", "Interés", "Proyecto", "Actividad");
    private final ComunidadRepository comunidades;
    public ComunidadService(ComunidadRepository comunidades) { this.comunidades = comunidades; }
    public java.util.List<ComunidadRepository.Comunidad> listar(UUID usuarioId) { return comunidades.listar(usuarioId); }
    @Transactional
    public Long crear(String nombre, String descripcion, String tipo, UUID creadorId) {
        var campos = new java.util.HashMap<String, String>();
        if (nombre == null || nombre.isBlank()) campos.put("nombre", "El nombre es obligatorio.");
        if (descripcion == null || descripcion.isBlank() || descripcion.length() > co.udea.agora.config.Limites.COMUNIDAD_DESCRIPCION_MAX)
            campos.put("descripcion", "La descripción es obligatoria y no puede superar 300 caracteres.");
        if (!TIPOS.contains(tipo)) campos.put("tipo", "El tipo no es válido.");
        if (!campos.isEmpty()) throw new ValidacionException(campos);
        try { return comunidades.crear(nombre.trim(), descripcion.trim(), tipo, creadorId); }
        catch (org.springframework.dao.DuplicateKeyException excepcion) {
            throw new ApiException(HttpStatus.CONFLICT, "COMUNIDAD_DUPLICADA", "El nombre de la comunidad ya existe.");
        }
    }
    public void unirse(Long id, UUID usuarioId) {
        if (!comunidades.existe(id)) throw new ApiException(HttpStatus.NOT_FOUND, "COMUNIDAD_NO_EXISTE", "La comunidad no existe.");
        comunidades.unirse(id, usuarioId);
    }
}
