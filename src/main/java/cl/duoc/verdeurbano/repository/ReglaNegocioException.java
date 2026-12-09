package cl.duoc.verdeurbano.repository;

/** Mensaje entendible para el usuario cuando se incumple una regla de negocio. */
public class ReglaNegocioException extends RepositoryException {
    public ReglaNegocioException(String mensaje) { super(mensaje); }
}
