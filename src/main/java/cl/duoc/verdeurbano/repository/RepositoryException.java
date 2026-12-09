package cl.duoc.verdeurbano.repository;

/** Error de acceso a datos, sin exponer SQLException a los controladores. */
public class RepositoryException extends Exception {
    public RepositoryException(String mensaje, Throwable causa) { super(mensaje, causa); }
    public RepositoryException(String mensaje) { super(mensaje); }
}
