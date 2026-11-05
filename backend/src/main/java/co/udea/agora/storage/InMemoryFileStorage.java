package co.udea.agora.storage;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.file-storage", havingValue = "in-memory")
public class InMemoryFileStorage implements FileStorage {

    private final Map<Long, byte[]> archivos = new ConcurrentHashMap<>();

    @Override
    public void guardar(Long materialId, byte[] contenido) {
        archivos.put(materialId, contenido.clone());
    }

    @Override
    public byte[] obtener(Long materialId) {
        byte[] contenido = archivos.get(materialId);
        return contenido == null ? null : contenido.clone();
    }
}
