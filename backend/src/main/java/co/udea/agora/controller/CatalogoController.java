package co.udea.agora.controller;

import co.udea.agora.repository.CatalogoRepository;
import co.udea.agora.service.CatalogoService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class CatalogoController {
    private final CatalogoService catalogos;
    public CatalogoController(CatalogoService catalogos) { this.catalogos = catalogos; }
    @GetMapping("/programas")
    public List<CatalogoRepository.Programa> programas() { return catalogos.programas(); }
    @GetMapping("/asignaturas")
    public List<CatalogoRepository.Asignatura> asignaturas() { return catalogos.asignaturas(); }
}
