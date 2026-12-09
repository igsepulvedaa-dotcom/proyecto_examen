package cl.duoc.verdeurbano.dao;

import cl.duoc.verdeurbano.model.OrdenJardineria;
import cl.duoc.verdeurbano.model.Solicitante;
import java.sql.SQLException;
import java.util.List;

/** Contrato DAO: las consultas SQL no se escriben en los controladores. */
public interface SolicitudDAO {
    void insertar(OrdenJardineria orden, boolean solicitanteNuevo) throws SQLException;
    void actualizar(OrdenJardineria orden, boolean solicitanteNuevo) throws SQLException;
    void eliminar(String codigo) throws SQLException;
    List<OrdenJardineria> listar() throws SQLException;
    List<Solicitante> listarSolicitantes() throws SQLException;
    String siguienteCodigo() throws SQLException;
}
