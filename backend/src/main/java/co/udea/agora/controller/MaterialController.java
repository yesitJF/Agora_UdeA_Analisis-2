package co.udea.agora.controller;

import co.udea.agora.config.Limites;
import co.udea.agora.dto.MaterialDtos;
import co.udea.agora.model.MaterialAcademico;
import co.udea.agora.security.ContextoSeguridad;
import co.udea.agora.service.MaterialService;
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
                                      @RequestParam(defaultValue = "false") boolean propias,
                                      @RequestParam(defaultValue = "1") int pagina,
                                      @RequestParam(defaultValue = "" + Limites.PAGINA_PREDETERMINADA_TAMANO) int tamano) {
        var autor = propias ? ContextoSeguridad.obtener().id() : null;
        var datos = materiales.listar(asignaturaId, programaId, autor, pagina, tamano);
        boolean hayMas = datos.size() > tamano;
        return new MaterialDtos.Pagina(datos.stream().limit(tamano).map(this::resumen).toList(), hayMas,
                materiales.contar(asignaturaId, programaId, autor));
    }
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Void> crear(@RequestParam String titulo, @RequestParam(required = false) String descripcion,
                                      @RequestParam Long asignaturaId, @RequestParam Long programaId,
                                      @RequestPart MultipartFile archivo) {
        materiales.crear(ContextoSeguridad.obtener().id(), titulo, descripcion, asignaturaId, programaId, archivo);
        return ResponseEntity.status(201).build();
    }
    @GetMapping("/{id}")
    public MaterialDtos.Resumen detalle(@PathVariable Long id) { return resumen(materiales.detalle(id)); }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        materiales.eliminar(id,ContextoSeguridad.obtener().id());
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/{id}/archivo")
    public ResponseEntity<ByteArrayResource> descargar(@PathVariable Long id) {
        MaterialAcademico material = materiales.archivo(id);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(material.getTipoArchivo()))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(material.getNombreArchivo(), java.nio.charset.StandardCharsets.UTF_8).build().toString())
                .contentLength(material.getContenido().length).body(new ByteArrayResource(material.getContenido()));
    }
    private MaterialDtos.Resumen resumen(co.udea.agora.repository.MaterialRepository.Resumen material) {
        return new MaterialDtos.Resumen(material.id(), material.titulo(), material.tipoArchivo(),
                material.asignatura(), material.programa(), material.descripcion(), material.nombreArchivo(), material.tamanoBytes(), new MaterialDtos.Autor(material.autorId(), material.autorNombre()),
                material.fecha());
    }
}
