package cl.duoc.verdeurbano.repository;

import cl.duoc.verdeurbano.dao.SolicitudDAO;
import cl.duoc.verdeurbano.model.OrdenJardineria;
import cl.duoc.verdeurbano.model.Solicitante;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/** Lógica de negocio; SQL y control R2 atómico viven en el DAO. */
public final class SolicitudRepositoryImpl implements SolicitudRepository {
    public static final int MAX_SOLICITUDES_POR_SOLICITANTE = 5;
    private final SolicitudDAO dao;

    public SolicitudRepositoryImpl(SolicitudDAO dao) {
        this.dao = Objects.requireNonNull(dao);
    }

    @Override
    public void insertar(OrdenJardineria orden, boolean solicitanteNuevo) throws RepositoryException {
        if (!OrdenJardineria.PENDIENTE.equals(orden.getEstado())) {
            throw new ReglaNegocioException("Las solicitudes nuevas comienzan en Pendiente.");
        }
        try { dao.insertar(orden, solicitanteNuevo); }
        catch (SQLException e) { throw error(e); }
    }

    @Override
    public void actualizar(OrdenJardineria orden, boolean solicitanteNuevo) throws RepositoryException {
        try { dao.actualizar(orden, solicitanteNuevo); }
        catch (SQLException e) { throw error(e); }
    }

    @Override
    public void eliminar(String codigo) throws RepositoryException {
        try { dao.eliminar(codigo); }
        catch (SQLException e) { throw error(e); }
    }

    @Override
    public List<OrdenJardineria> listar() throws RepositoryException {
        try { return dao.listar(); }
        catch (SQLException e) { throw error(e); }
    }

    @Override
    public List<Solicitante> listarSolicitantes() throws RepositoryException {
        try { return dao.listarSolicitantes(); }
        catch (SQLException e) { throw error(e); }
    }

    @Override
    public String siguienteCodigo() throws RepositoryException {
        try { return dao.siguienteCodigo(); }
        catch (SQLException e) { throw error(e); }
    }

    // Sobrecarga: dos métodos con el mismo nombre pero distintos parámetros.
    @Override
    public List<OrdenJardineria> buscar(String texto) throws RepositoryException {
        return buscar(texto, null);
    }

    @Override
    public List<OrdenJardineria> buscar(String texto, String estado) throws RepositoryException {
        String q = texto == null ? "" : texto.strip().toLowerCase(Locale.ROOT);
        List<OrdenJardineria> halladas = new ArrayList<>();
        for (OrdenJardineria o : listar()) {
            boolean coincide = o.getCodigo().toLowerCase(Locale.ROOT).contains(q)
                    || o.getSolicitante().getNombre().toLowerCase(Locale.ROOT).contains(q);
            if (coincide && (estado == null || estado.equals(o.getEstado()))) {
                halladas.add(o);
            }
        }
        return halladas;
    }

    private RepositoryException error(SQLException e) {
        if ("45000".equals(e.getSQLState())) {
            return new ReglaNegocioException(e.getMessage());
        }
        if (e.getErrorCode() == 1062) {
            return new ReglaNegocioException("Ese código ya está registrado (solicitud o solicitante).");
        }
        return new RepositoryException("Error de MySQL: " + e.getMessage(), e);
    }
}
