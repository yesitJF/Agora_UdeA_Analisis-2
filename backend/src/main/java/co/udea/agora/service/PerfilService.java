package co.udea.agora.service;

import co.udea.agora.config.Limites;
import co.udea.agora.exception.ApiException;
import co.udea.agora.exception.ValidacionException;
import co.udea.agora.repository.PerfilRepository;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class PerfilService {
    private final PerfilRepository perfiles;
    public PerfilService(PerfilRepository perfiles) { this.perfiles = perfiles; }
    public PerfilRepository.Perfil buscar(UUID id) {
        return perfiles.buscar(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PERFIL_NO_EXISTE", "El perfil no existe."));
    }
    @Transactional
    public PerfilRepository.Perfil actualizar(UUID id, String nombre, Long programaId, Integer semestre,
                                               String intereses, String descripcion, MultipartFile foto) {
        var campos = new java.util.HashMap<String, String>();
        if (nombre == null || nombre.isBlank()) campos.put("nombre", "El nombre es obligatorio.");
        if (programaId == null) campos.put("programaId", "El programa es obligatorio.");
        if (semestre == null || semestre < 1) campos.put("semestre", "El semestre debe ser positivo.");
        if (descripcion != null && descripcion.length() > Limites.PERFIL_DESCRIPCION_MAX) campos.put("descripcion", "La descripción no puede superar 300 caracteres.");
        if (!campos.isEmpty()) throw new ValidacionException(campos);
        byte[] bytes = null; String tipo = null;
        if (foto != null && !foto.isEmpty()) {
            if (foto.getSize() > Limites.FOTO_BYTES_MAX) throw new ValidacionException(Map.of("foto", "La foto no puede superar 2 MB."));
            try {
                bytes = foto.getBytes(); tipo = detectarTipo(bytes);
                if (tipo == null) throw new ValidacionException(Map.of("foto", "La foto debe ser JPG o PNG."));
            } catch (java.io.IOException excepcion) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "FOTO_INVALIDA", "No fue posible leer la foto.");
            }
        }
        List<String> listaIntereses = intereses == null ? List.of() :
                Arrays.stream(intereses.split(",")).map(String::trim).filter(s -> !s.isBlank()).distinct().toList();
        perfiles.actualizar(id, nombre.trim(), programaId, semestre, descripcion == null ? "" : descripcion,
                listaIntereses, bytes, tipo);
        return buscar(id);
    }
    private String detectarTipo(byte[] bytes) {
        if (bytes.length >= 3 && (bytes[0] & 255) == 255 && (bytes[1] & 255) == 216 && (bytes[2] & 255) == 255) return "image/jpeg";
        if (bytes.length >= 8 && (bytes[0] & 255) == 137 && bytes[1] == 80 && bytes[2] == 78 && bytes[3] == 71) return "image/png";
        return null;
    }
}
