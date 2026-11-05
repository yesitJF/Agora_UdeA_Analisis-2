package co.udea.agora.controller;

import co.udea.agora.dto.MaterialDtos;
import co.udea.agora.model.MaterialAcademico;
import co.udea.agora.security.ContextoSeguridad;
import co.udea.agora.service.MaterialService;
import java.util.List;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/materiales")
public class MaterialController {
    private final MaterialService materiales;
    public MaterialController(MaterialService materiales) { this.materiales = materiales; }
    @GetMapping
    public MaterialDtos.Pagina listar(@RequestParam(required = false) Long asignaturaId,
                                      @RequestParam(required = false) Long programaId,
                                      @RequestParam(defaultValue = "1") int pagina,
                                      @RequestParam(defaultValue = "10") int tamano) {
        var datos = materiales.listar(asignaturaId, programaId, pagina, tamano);
        boolean hayMas = datos.size() > tamano;
        return new MaterialDtos.Pagina(datos.stream().limit(tamano).map(this::resumen).toList(), hayMas,
                materiales.contar(asignaturaId, programaId));
    }
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Void> crear(@RequestParam String titulo, @RequestParam(required = false) String descripcion,
                                      @RequestParam Long asignaturaId, @RequestParam Long programaId,
                                      @RequestPart MultipartFile archivo) {
        materiales.crear(ContextoSeguridad.obtener().id(), titulo, descripcion, asignaturaId, programaId, archivo);
        return ResponseEntity.status(201).build();
    }
    @GetMapping("/{id}/archivo")
    public ResponseEntity<ByteArrayResource> descargar(@PathVariable Long id) {
        MaterialAcademico material = materiales.archivo(id);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(material.getTipoArchivo()))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + material.getNombreArchivo() + "\"")
                .contentLength(material.getTamanoBytes()).body(new ByteArrayResource(material.getContenido()));
    }
    private MaterialDtos.Resumen resumen(co.udea.agora.repository.MaterialRepository.Resumen material) {
        return new MaterialDtos.Resumen(material.id(), material.titulo(), material.tipoArchivo(),
                material.asignatura(), new MaterialDtos.Autor(material.autorId(), material.autorNombre()),
                material.fecha());
    }
}
