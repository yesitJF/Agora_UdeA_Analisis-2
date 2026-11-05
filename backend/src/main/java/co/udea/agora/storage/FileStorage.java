package co.udea.agora.storage;

public interface FileStorage {

    void guardar(Long materialId, byte[] contenido);

    byte[] obtener(Long materialId);
}
