package co.udea.agora.service;

import co.udea.agora.repository.CatalogoRepository;
import org.springframework.stereotype.Service;

@Service
public class CatalogoService {
    private final CatalogoRepository catalogos;
    public CatalogoService(CatalogoRepository catalogos) { this.catalogos = catalogos; }
    public java.util.List<CatalogoRepository.Programa> programas() { return catalogos.listarProgramas(); }
    public java.util.List<CatalogoRepository.Asignatura> asignaturas() { return catalogos.listarAsignaturas(); }
}
