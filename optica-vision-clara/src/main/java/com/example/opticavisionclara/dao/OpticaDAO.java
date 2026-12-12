package com.example.opticavisionclara.dao;

import com.example.opticavisionclara.ConnectionDB.ConnectionDB;
import com.example.opticavisionclara.modelo.Cliente;
import com.example.opticavisionclara.modelo.LenteOptico;
import com.example.opticavisionclara.modelo.LenteSol;
import com.example.opticavisionclara.modelo.VentaLente;

import java.sql.*;
import java.util.ArrayList;             `
import java.util.Arrays;
import java.util.List;

public class OpticaDAO implements IVentaDAO {

    private void guardarOActualizarCliente(Connection conn, Cliente c) throws SQLException {
        String sql = """
                INSERT INTO cliente (rut, nombre, apellido_p, apellido_m, telefono, prevision)
                VALUES (?, ?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    nombre = VALUES(nombre),
                    apellido_p = VALUES(apellido_p),
                    apellido_m = VALUES(apellido_m),
                    telefono = VALUES(telefono),
                    prevision = VALUES(prevision)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getRut());
            ps.setString(2, c.getNombre());
            ps.setString(3, c.getApellidoP());
            ps.setString(4, c.getApellidoM());
            ps.setString(5, c.getTelefono());
            ps.setString(6, c.getPrevision());
            ps.executeUpdate();
        }
    }

    @Override
    public int contarOrdenesPorCliente(String rut) throws SQLException {
        String sql = "SELECT COUNT(*) FROM venta_lente WHERE rut_cliente = ?";
        Connection conn = null;
        try {
            conn = ConnectionDB.obtenerConexion();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, rut);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }
            return 0;
        } finally {
            ConnectionDB.cerrarConexion(conn);
        }
    }

    @Override
    public boolean insertar(VentaLente venta) throws SQLException {
        String sql = """
                INSERT INTO venta_lente (
                    codigo_venta, tipo_lente, marca, fecha_venta, precio_armazon, estado,
                    rut_cliente, tratamientos, graduacion_esferica, tipo_enfoque,
                    con_graduacion_medica, tinte_cristal
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        Connection conn = null;
        try {
            conn = ConnectionDB.obtenerConexion();
            conn.setAutoCommit(false);

            guardarOActualizarCliente(conn, venta.getCliente());

            int filasAfectadas;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, venta.getCodigoVenta());
                ps.setString(3, venta.getMarca());
                ps.setString(4, venta.getFechaVenta());
                ps.setInt(5, venta.getPrecioArmazon());
                ps.setString(6, venta.getEstado());
                ps.setString(7, venta.getCliente().getRut());

                if (venta instanceof LenteOptico optico) {
                    ps.setString(2, "OPTICO");
                    ps.setString(8, unirTratamientos(optico.getTratamientosOpticos()));
                    ps.setDouble(9, optico.getGraduacionEsferica());
                    ps.setString(10, optico.getTipoEnfoque());
                    ps.setNull(11, Types.BOOLEAN);
                    ps.setNull(12, Types.VARCHAR);
                } else if (venta instanceof LenteSol sol) {
                    ps.setString(2, "SOL");
                    ps.setString(8, unirTratamientos(sol.getTratamientos()));
                    ps.setBoolean(11, sol.isConGraduacionMedica());
                    if (sol.isConGraduacionMedica()) {
                        ps.setDouble(9, sol.getGraduacionEsferica());
                        ps.setString(10, sol.getTipoEnfoque());
                        ps.setString(12, sol.getTinteCristal());
                    } else {
                        ps.setNull(9, Types.DOUBLE);
                        ps.setNull(10, Types.VARCHAR);
                        ps.setNull(12, Types.VARCHAR);
                    }
                }
                filasAfectadas = ps.executeUpdate();
            }

            conn.commit();
            return filasAfectadas > 0;
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            ConnectionDB.cerrarConexion(conn);
        }
    }

    @Override
    public boolean actualizar(VentaLente venta) throws SQLException {
        String sql = """
                UPDATE venta_lente SET
                    tipo_lente = ?, marca = ?, fecha_venta = ?, precio_armazon = ?, estado = ?,
                    rut_cliente = ?, tratamientos = ?, graduacion_esferica = ?, tipo_enfoque = ?,
                    con_graduacion_medica = ?, tinte_cristal = ?
                WHERE codigo_venta = ?
                """;
        Connection conn = null;
        try {
            conn = ConnectionDB.obtenerConexion();
            conn.setAutoCommit(false);

            guardarOActualizarCliente(conn, venta.getCliente());

            int filasAfectadas;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(2, venta.getMarca());
                ps.setString(3, venta.getFechaVenta());
                ps.setInt(4, venta.getPrecioArmazon());
                ps.setString(5, venta.getEstado());
                ps.setString(6, venta.getCliente().getRut());

                if (venta instanceof LenteOptico optico) {
                    ps.setString(1, "OPTICO");
                    ps.setString(7, unirTratamientos(optico.getTratamientosOpticos()));
                    ps.setDouble(8, optico.getGraduacionEsferica());
                    ps.setString(9, optico.getTipoEnfoque());
                    ps.setNull(10, Types.BOOLEAN);
                    ps.setNull(11, Types.VARCHAR);
                } else if (venta instanceof LenteSol sol) {
                    ps.setString(1, "SOL");
                    ps.setString(7, unirTratamientos(sol.getTratamientos()));
                    ps.setBoolean(10, sol.isConGraduacionMedica());
                    if (sol.isConGraduacionMedica()) {
                        ps.setDouble(8, sol.getGraduacionEsferica());
                        ps.setString(9, sol.getTipoEnfoque());
                        ps.setString(11, sol.getTinteCristal());
                    } else {
                        ps.setNull(8, Types.DOUBLE);
                        ps.setNull(9, Types.VARCHAR);
                        ps.setNull(11, Types.VARCHAR);
                    }
                }
                ps.setString(12, venta.getCodigoVenta());
                filasAfectadas = ps.executeUpdate();
            }

            conn.commit();
            return filasAfectadas > 0;
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            ConnectionDB.cerrarConexion(conn);
        }
    }

    @Override
    public boolean eliminar(String codigoVenta) throws SQLException {
        String sql = "DELETE FROM venta_lente WHERE codigo_venta = ?";
        Connection conn = null;
        try {
            conn = ConnectionDB.obtenerConexion();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, codigoVenta);
                int filasAfectadas = ps.executeUpdate();
                return filasAfectadas > 0;
            }
        } finally {
            ConnectionDB.cerrarConexion(conn);
        }
    }

    @Override
    public List<VentaLente> obtenerTodos() throws SQLException {
        List<VentaLente> lista = new ArrayList<>();
        String sql = """
                SELECT v.*, c.nombre, c.apellido_p, c.apellido_m, c.telefono, c.prevision
                FROM venta_lente v
                INNER JOIN cliente c ON v.rut_cliente = c.rut
                """;
        Connection conn = null;
        try {
            conn = ConnectionDB.obtenerConexion();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    Cliente cliente = new Cliente(
                            rs.getString("rut_cliente"),
                            rs.getString("nombre"),
                            rs.getString("apellido_p"),
                            rs.getString("apellido_m"),
                            rs.getString("telefono"),
                            rs.getString("prevision")
                    );

                    String codigo = rs.getString("codigo_venta");
                    String tipo = rs.getString("tipo_lente");
                    String marca = rs.getString("marca");
                    String fecha = rs.getString("fecha_venta");
                    int precio = rs.getInt("precio_armazon");
                    String estado = rs.getString("estado");
                    List<String> tratamientos = separarTratamientos(rs.getString("tratamientos"));

                    VentaLente venta;
                    if ("OPTICO".equalsIgnoreCase(tipo)) {
                        venta = new LenteOptico(
                                codigo, marca, fecha, precio, cliente,
                                rs.getDouble("graduacion_esferica"),
                                rs.getString("tipo_enfoque"),
                                tratamientos
                        );
                    } else {
                        boolean conGrad = rs.getBoolean("con_graduacion_medica");
                        venta = new LenteSol(
                                codigo, marca, fecha, precio, cliente,
                                tratamientos,
                                conGrad,
                                conGrad ? rs.getDouble("graduacion_esferica") : 0.0,
                                conGrad ? rs.getString("tipo_enfoque") : null,
                                rs.getString("tinte_cristal")
                        );
                    }
                    venta.setEstado(estado);
                    lista.add(venta);
                }
            }
            return lista;
        } finally {
            ConnectionDB.cerrarConexion(conn);
        }
    }

    private String unirTratamientos(List<String> tratamientos) {
        if (tratamientos == null || tratamientos.isEmpty()) {
            return "";
        }
        return String.join(",", tratamientos);
    }

    private List<String> separarTratamientos(String texto) {
        if (texto == null || texto.isBlank()) {
            return new ArrayList<>();
        }
        return new ArrayList<>(Arrays.asList(texto.split(",")));
    }
}
