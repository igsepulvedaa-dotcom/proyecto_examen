package cl.duoc.verdeurbano.dao;

import cl.duoc.verdeurbano.model.Solicitud;
import java.sql.SQLException;
import java.util.List;

public interface SolicitudDAO {
    void insertar(Solicitud s) throws SQLException;
    void actualizarEstado(String codigo, String estado) throws SQLException;
    void eliminar(String codigo) throws SQLException;
    boolean existe(String codigo) throws SQLException;
    Solicitud buscarPorCodigo(String codigo) throws SQLException;
    List<Solicitud> listar() throws SQLException;
}
