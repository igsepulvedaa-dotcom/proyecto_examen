package cl.duoc.verdeurbano.dao;

import cl.duoc.verdeurbano.database.MyConnection;
import cl.duoc.verdeurbano.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SolicitudMySQLDAO implements SolicitudDAO {

    @Override
    public void insertar(Solicitud s) throws SQLException {
        String sql = "INSERT INTO solicitud (codigo,tipo,cliente,direccion,fecha,estado,cantidad,factor,valor) "
                   + "VALUES (?,?,?,?,?,?,?,?,?)";
        try (Connection c = MyConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, s.getCodigo());
            ps.setString(2, s.getTipo());
            ps.setString(3, s.getCliente());
            ps.setString(4, s.getDireccion());
            ps.setDate(5, Date.valueOf(s.getFecha()));
            ps.setString(6, s.getEstado());
            ps.setInt(7, s.getCantidad());
            ps.setDouble(8, s.getFactor());
            ps.setDouble(9, s.calcularValor());
            ps.executeUpdate();
        }
    }

    @Override
    public void actualizarEstado(String codigo, String estado) throws SQLException {
        try (Connection c = MyConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE solicitud SET estado=? WHERE codigo=?")) {
            ps.setString(1, estado);
            ps.setString(2, codigo);
            ps.executeUpdate();
        }
    }

    @Override
    public void eliminar(String codigo) throws SQLException {
        try (Connection c = MyConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM solicitud WHERE codigo=?")) {
            ps.setString(1, codigo);
            ps.executeUpdate();
        }
    }

    @Override
    public boolean existe(String codigo) throws SQLException {
        try (Connection c = MyConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT 1 FROM solicitud WHERE codigo=?")) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    @Override
    public Solicitud buscarPorCodigo(String codigo) throws SQLException {
        try (Connection c = MyConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM solicitud WHERE codigo=?")) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? mapear(rs) : null; }
        }
    }

    @Override
    public List<Solicitud> listar() throws SQLException {
        List<Solicitud> lista = new ArrayList<>();
        try (Connection c = MyConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM solicitud ORDER BY fecha DESC, codigo")) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    private Solicitud mapear(ResultSet rs) throws SQLException {
        Solicitud s;
        if ("PODA".equals(rs.getString("tipo"))) {
            s = new Poda(rs.getString("codigo"), rs.getString("cliente"), rs.getString("direccion"),
                         rs.getDate("fecha").toLocalDate(), rs.getInt("cantidad"), rs.getDouble("factor"));
        } else {
            s = new Riego(rs.getString("codigo"), rs.getString("cliente"), rs.getString("direccion"),
                          rs.getDate("fecha").toLocalDate(), rs.getInt("cantidad"), rs.getDouble("factor"));
        }
        s.setEstado(rs.getString("estado"));
        return s;
    }
}
