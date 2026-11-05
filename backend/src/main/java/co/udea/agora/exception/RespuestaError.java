package co.udea.agora.exception;

import java.util.Map;

public record RespuestaError(String codigo, String mensaje, Map<String, String> campos) {
}
