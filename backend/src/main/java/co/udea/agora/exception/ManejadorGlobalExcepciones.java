package co.udea.agora.exception;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ManejadorGlobalExcepciones {

    @ExceptionHandler(Exception.class)
    public ResponseEntity<RespuestaError> manejarExcepcion(Exception excepcion) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new RespuestaError(
                        "ERROR_INTERNO",
                        "Ocurrió un error interno. Intenta de nuevo.",
                        Map.of()));
    }

    @ExceptionHandler(ValidacionException.class)
    public ResponseEntity<RespuestaError> manejarValidacion(ValidacionException excepcion) {
        return ResponseEntity.badRequest().body(new RespuestaError(
                "DATOS_INVALIDOS", excepcion.getMessage(), excepcion.getCampos()));
    }

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<RespuestaError> manejarApi(ApiException excepcion) {
        return ResponseEntity.status(excepcion.getEstado()).body(new RespuestaError(
                excepcion.getCodigo(), excepcion.getMessage(), excepcion.getCampos()));
    }
}
