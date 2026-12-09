package cl.duoc.verdeurbano.repository;

import cl.duoc.verdeurbano.model.OrdenJardineria;
import cl.duoc.verdeurbano.model.Solicitante;
import java.util.List;

/** Contrato de negocio: los controladores solo conocen esta interfaz. */
public interface SolicitudRepository {
    void insertar(OrdenJardineria orden, boolean solicitanteNuevo) throws RepositoryException;
    void actualizar(OrdenJardineria orden, boolean solicitanteNuevo) throws RepositoryException;
    void eliminar(String codigo) throws RepositoryException;
    List<OrdenJardineria> listar() throws RepositoryException;
    List<Solicitante> listarSolicitantes() throws RepositoryException;
    String siguienteCodigo() throws RepositoryException;
    List<OrdenJardineria> buscar(String texto) throws RepositoryException;
    List<OrdenJardineria> buscar(String texto, String estado) throws RepositoryException;
}
