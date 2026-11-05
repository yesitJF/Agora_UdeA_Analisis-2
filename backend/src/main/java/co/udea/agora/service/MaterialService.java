package co.udea.agora.service;

import co.udea.agora.config.Limites;
import co.udea.agora.exception.ApiException;
import co.udea.agora.exception.ValidacionException;
import co.udea.agora.model.MaterialAcademico;
import co.udea.agora.repository.MaterialRepository;
import co.udea.agora.storage.FileStorage;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class MaterialService {
    private final MaterialRepository materiales;
    private final FileStorage almacenamiento;
    public MaterialService(MaterialRepository materiales, FileStorage almacenamiento) {
        this.materiales = materiales;
        this.almacenamiento = almacenamiento;
    }
    @Transactional
    public Long crear(UUID autorId, String titulo, String descripcion, Long asignaturaId,
                      Long programaId, MultipartFile archivo) {
        if (titulo == null || titulo.isBlank() || asignaturaId == null || programaId == null || archivo == null
                || archivo.isEmpty()) throw new ValidacionException(Map.of("material", "Título, asignatura, programa y archivo son obligatorios."));
        if (archivo.getSize() > 20L * 1024 * 1024 || !Limites.TIPOS_ARCHIVO_MATERIAL.contains(archivo.getContentType()))
            throw new ValidacionException(Map.of("archivo", "El archivo debe ser PDF, DOCX, PPTX o XLSX y no superar 20 MB."));
        try {
            MaterialAcademico material = MaterialAcademico.builder()
                    .autorId(autorId)
                    .asignaturaId(asignaturaId)
                    .programaId(programaId)
                    .titulo(titulo.trim())
                    .descripcion(descripcion)
                    .nombreArchivo(archivo.getOriginalFilename())
                    .tipoArchivo(archivo.getContentType())
                    .tamanoBytes(archivo.getSize())
                    .build();
            Long id = materiales.crear(material);
            almacenamiento.guardar(id, archivo.getBytes());
            return id;
        } catch (java.io.IOException excepcion) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "ARCHIVO_INVALIDO", "No fue posible leer el archivo.");
        }
    }
    public java.util.List<co.udea.agora.repository.MaterialRepository.Resumen> listar(Long asignaturaId, Long programaId, int pagina, int tamano) {
        return materiales.listar(asignaturaId, programaId, pagina, tamano + 1);
    }
    public long contar(Long asignaturaId, Long programaId) {
        return materiales.contar(asignaturaId, programaId);
    }
    public MaterialAcademico archivo(Long id) {
        MaterialAcademico material = materiales.buscar(id).orElseThrow(
                () -> new ApiException(HttpStatus.NOT_FOUND, "MATERIAL_NO_EXISTE", "El material no existe."));
        byte[] contenido = almacenamiento.obtener(id);
        if (contenido == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "ARCHIVO_NO_EXISTE", "El archivo del material no existe.");
        }
        return MaterialAcademico.builder()
                .id(material.getId())
                .autorId(material.getAutorId())
                .asignaturaId(material.getAsignaturaId())
                .programaId(material.getProgramaId())
                .titulo(material.getTitulo())
                .descripcion(material.getDescripcion())
                .nombreArchivo(material.getNombreArchivo())
                .tipoArchivo(material.getTipoArchivo())
                .tamanoBytes(material.getTamanoBytes())
                .contenido(contenido)
                .fecha(material.getFecha())
                .build();
    }
}
