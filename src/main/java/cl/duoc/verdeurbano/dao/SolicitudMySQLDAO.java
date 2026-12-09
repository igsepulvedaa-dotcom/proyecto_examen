package cl.duoc.verdeurbano.dao;

import cl.duoc.verdeurbano.database.MyConnection;
import cl.duoc.verdeurbano.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Implementación JDBC. Toda operación usa PreparedStatement y cierra sus recursos. */
public final class SolicitudMySQLDAO implements SolicitudDAO {

    private static final String SELECT_BASE =
            "SELECT o.codigo, o.tipo, o.solicitante_codigo, o.descripcion, o.visitas, "
          + "e.nombre AS estado, sol.nombre AS sol_nombre, sol.correo AS sol_correo, "
          + "po.plantas, po.altura, ri.sistema, ri.sector "
          + "FROM solicitud o "
          + "JOIN solicitante sol ON sol.codigo=o.solicitante_codigo "
          + "JOIN estado e ON e.id=o.estado_id "
          + "LEFT JOIN poda po ON po.solicitud_codigo=o.codigo "
          + "LEFT JOIN riego ri ON ri.solicitud_codigo=o.codigo ";

    @Override
    public List<OrdenJardineria> listar() throws SQLException {
        List<OrdenJardineria> lista = new ArrayList<>();
        try (Connection c = MyConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT_BASE + "ORDER BY o.codigo");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    @Override
    public List<Solicitante> listarSolicitantes() throws SQLException {
        List<Solicitante> lista = new ArrayList<>();
        try (Connection c = MyConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT codigo,nombre,correo FROM solicitante ORDER BY nombre,codigo");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(new Solicitante(
                    rs.getString("codigo"), rs.getString("nombre"), rs.getString("correo")));
        }
        return lista;
    }

    @Override
    public String siguienteCodigo() throws SQLException {
        String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(codigo,5) AS UNSIGNED)),0) "
                   + "FROM solicitud";
        try (Connection c = MyConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            int siguiente = rs.getInt(1) + 1;
            if (siguiente > 9999) {
                throw new SQLException("Se agotaron los códigos JAR-0001 a JAR-9999.", "45000");
            }
            return String.format("JAR-%04d", siguiente);
        }
    }

    @Override
    public void insertar(OrdenJardineria orden, boolean solicitanteNuevo) throws SQLException {
        String sql = "INSERT INTO solicitud (codigo,tipo,solicitante_codigo,descripcion,visitas,estado_id) "
                   + "VALUES (?,?,?,?,?,(SELECT id FROM estado WHERE nombre=?))";
        try (Connection c = MyConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                verificarSolicitante(c, orden.getSolicitante(), solicitanteNuevo);
                validarMaximoCinco(c, orden.getSolicitante().getCodigo(), null);
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setString(1, orden.getCodigo());
                    ps.setString(2, orden.getTipo());
                    ps.setString(3, orden.getSolicitante().getCodigo());
                    ps.setString(4, orden.getDescripcion());
                    ps.setInt(5, orden.getVisitas());
                    ps.setString(6, orden.getEstado());
                    if (ps.executeUpdate() != 1) {
                        throw new SQLException("La solicitud no se insertó.");
                    }
                }
                insertarDetalle(c, orden);
                c.commit();
            } catch (SQLException | RuntimeException ex) {
                c.rollback();
                throw ex;
            }
        }
    }

    @Override
    public void actualizar(OrdenJardineria orden, boolean solicitanteNuevo) throws SQLException {
        String sql = "UPDATE solicitud SET solicitante_codigo=?, descripcion=?, visitas=?, "
                   + "estado_id=(SELECT id FROM estado WHERE nombre=?) WHERE codigo=?";
        try (Connection c = MyConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                // Se bloquea la orden para que no cambie ni se elimine mientras se edita.
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT tipo FROM solicitud WHERE codigo=? FOR UPDATE")) {
                    ps.setString(1, orden.getCodigo());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("La solicitud ya no existe.", "45000");
                        }
                        if (!orden.getTipo().equals(rs.getString("tipo"))) {
                            throw new SQLException("No se puede cambiar el tipo de una solicitud.", "45000");
                        }
                    }
                }
                verificarSolicitante(c, orden.getSolicitante(), solicitanteNuevo);
                // Excluye la solicitud que ya existe cuando se cambia de solicitante.
                validarMaximoCinco(c, orden.getSolicitante().getCodigo(), orden.getCodigo());
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setString(1, orden.getSolicitante().getCodigo());
                    ps.setString(2, orden.getDescripcion());
                    ps.setInt(3, orden.getVisitas());
                    ps.setString(4, orden.getEstado());
                    ps.setString(5, orden.getCodigo());
                    ps.executeUpdate(); // 0 cambios también es válido si el contenido no varió.
                }
                actualizarDetalle(c, orden);
                c.commit();
            } catch (SQLException | RuntimeException ex) {
                c.rollback();
                throw ex;
            }
        }
    }

    @Override
    public void eliminar(String codigo) throws SQLException {
        try (Connection c = MyConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM solicitud WHERE codigo=?")) {
            ps.setString(1, codigo);
            if (ps.executeUpdate() != 1) {
                throw new SQLException("La solicitud ya no existe: " + codigo, "45000");
            }
        }
    }

    private void insertarDetalle(Connection c, OrdenJardineria orden) throws SQLException {
        if (orden instanceof Poda p) {
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO poda (solicitud_codigo,plantas,altura) VALUES (?,?,?)")) {
                ps.setString(1, p.getCodigo());
                ps.setInt(2, p.getPlantas());
                ps.setString(3, p.getAltura());
                ps.executeUpdate();
            }
        } else if (orden instanceof Riego r) {
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO riego (solicitud_codigo,sistema,sector) VALUES (?,?,?)")) {
                ps.setString(1, r.getCodigo());
                ps.setString(2, r.getSistema());
                ps.setString(3, r.getSector());
                ps.executeUpdate();
            }
        } else {
            throw new SQLException("Tipo de solicitud no reconocido.");
        }
    }

    private void actualizarDetalle(Connection c, OrdenJardineria orden) throws SQLException {
        if (orden instanceof Poda p) {
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE poda SET plantas=?, altura=? WHERE solicitud_codigo=?")) {
                ps.setInt(1, p.getPlantas());
                ps.setString(2, p.getAltura());
                ps.setString(3, p.getCodigo());
                ps.executeUpdate();
            }
        } else if (orden instanceof Riego r) {
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE riego SET sistema=?, sector=? WHERE solicitud_codigo=?")) {
                ps.setString(1, r.getSistema());
                ps.setString(2, r.getSector());
                ps.setString(3, r.getCodigo());
                ps.executeUpdate();
            }
        } else {
            throw new SQLException("Tipo de solicitud no reconocido.");
        }
    }

    private void verificarSolicitante(Connection c, Solicitante sol, boolean nuevo) throws SQLException {
        if (nuevo) {
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO solicitante(codigo,nombre,correo) VALUES (?,?,?)")) {
                ps.setString(1, sol.getCodigo());
                ps.setString(2, sol.getNombre());
                ps.setString(3, sol.getCorreo());
                ps.executeUpdate();
            }
        }
        // Bloquear la fila del solicitante serializa los registros concurrentes (R2).
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT codigo FROM solicitante WHERE codigo=? FOR UPDATE")) {
            ps.setString(1, sol.getCodigo());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException(
                            "Elige un solicitante existente o registra uno nuevo.", "45000");
                }
            }
        }
    }

    private void validarMaximoCinco(Connection c, String codigoSol, String excluirCodigo)
            throws SQLException {
        String sql = "SELECT COUNT(*) FROM solicitud WHERE solicitante_codigo=?";
        if (excluirCodigo != null) sql += " AND codigo<>?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, codigoSol);
            if (excluirCodigo != null) ps.setString(2, excluirCodigo);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                if (rs.getInt(1) >= 5) {
                    throw new SQLException(
                            "R2: el solicitante ya tiene 5 solicitudes; no puede tener una sexta.", "45000");
                }
            }
        }
    }

    private OrdenJardineria mapear(ResultSet rs) throws SQLException {
        try {
            Solicitante sol = new Solicitante(rs.getString("solicitante_codigo"),
                    rs.getString("sol_nombre"), rs.getString("sol_correo"));
            String codigo = rs.getString("codigo");
            String descripcion = rs.getString("descripcion");
            int visitas = rs.getInt("visitas");
            OrdenJardineria orden;
            if ("PODA".equals(rs.getString("tipo"))) {
                orden = new Poda(codigo, sol, descripcion, visitas,
                        rs.getInt("plantas"), rs.getString("altura"));
            } else if ("RIEGO".equals(rs.getString("tipo"))) {
                orden = new Riego(codigo, sol, descripcion, visitas,
                        rs.getString("sistema"), rs.getString("sector"));
            } else {
                throw new SQLException("Tipo inválido en la solicitud " + codigo);
            }
            orden.setEstado(rs.getString("estado"));
            return orden;
        } catch (IllegalArgumentException e) {
            throw new SQLException("Hay datos incompatibles con el Caso 19 en MySQL: "
                    + e.getMessage() + ". Revisa sql/README_INSTALACION.md", e);
        }
    }
}
