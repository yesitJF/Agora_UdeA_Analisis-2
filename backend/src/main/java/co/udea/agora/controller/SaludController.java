package co.udea.agora.controller;

import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class SaludController {

    @GetMapping("/salud")
    public ResponseEntity<Map<String, String>> consultarSalud() {
        return ResponseEntity.ok(Map.of("estado", "ok"));
    }
}
