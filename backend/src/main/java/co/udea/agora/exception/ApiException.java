package co.udea.agora.exception;

import java.util.Map;
import org.springframework.http.HttpStatus;

public class ApiException extends RuntimeException {

    private final HttpStatus estado;
    private final String codigo;
    private final Map<String, String> campos;

    public ApiException(HttpStatus estado, String codigo, String mensaje) {
        this(estado, codigo, mensaje, Map.of());
    }

    public ApiException(HttpStatus estado, String codigo, String mensaje, Map<String, String> campos) {
        super(mensaje);
        this.estado = estado;
        this.codigo = codigo;
        this.campos = campos;
    }

    public HttpStatus getEstado() {
        return estado;
    }

    public String getCodigo() {
        return codigo;
    }

    public Map<String, String> getCampos() {
        return campos;
    }
}
