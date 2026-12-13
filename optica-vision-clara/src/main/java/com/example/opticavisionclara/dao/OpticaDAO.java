package com.example.opticavisionclara.dao;

import com.example.opticavisionclara.conexion.ConnectionDB;
import com.example.opticavisionclara.modelo.Cliente;
import com.example.opticavisionclara.modelo.LenteOptico;
import com.example.opticavisionclara.modelo.LenteSol;
import com.example.opticavisionclara.modelo.VentaLente;

import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class OpticaDAO implements IVentaDAO {

    private static final DateTimeFormatter FORMATO_UI = DateTimeFormatter.ofPattern("dd/MM/yyyy");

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

    private Date convertirFechaASql(String fechaTexto) {
        if (fechaTexto != null && fechaTexto.contains("/")) {
            return Date.valueOf(LocalDate.parse(fechaTexto, FORMATO_UI));
        }
        return Date.valueOf(fechaTexto);
    }

    private String convertirFechaAUI(Date fechaSql) {
        if (fechaSql == null) return "";
        return fechaSql.toLocalDate().format(FORMATO_UI);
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
        String sqlVenta = """
                INSERT INTO venta_lente (codigo_venta, tipo_lente, marca, fecha_venta, precio_armazon, estado, rut_cliente)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        String sqlOptico = """
                INSERT INTO lente_optico (codigo_venta, graduacion_esferica, tipo_enfoque, tratamientos)
                VALUES (?, ?, ?, ?)
                """;
        String sqlSol = """
                INSERT INTO lente_sol (codigo_venta, tratamientos, con_graduacion_medica, tinte_cristal, graduacion_esferica, tipo_enfoque)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        Connection conn = null;
        try {
            conn = ConnectionDB.obtenerConexion();
            conn.setAutoCommit(false);

            guardarOActualizarCliente(conn, venta.getCliente());

            int filasAfectadas;
            try (PreparedStatement ps = conn.prepareStatement(sqlVenta)) {
                ps.setString(1, venta.getCodigoVenta());
                ps.setString(2, (venta instanceof LenteOptico) ? "OPTICO" : "SOL");
                ps.setString(3, venta.getMarca());
                ps.setDate(4, convertirFechaASql(venta.getFechaVenta()));
                ps.setInt(5, venta.getPrecioArmazon());
                ps.setString(6, venta.getEstado());
                ps.setString(7, venta.getCliente().getRut());
                filasAfectadas = ps.executeUpdate();
            }

            if (venta instanceof LenteOptico optico) {
                try (PreparedStatement ps = conn.prepareStatement(sqlOptico)) {
                    ps.setString(1, optico.getCodigoVenta());
                    ps.setDouble(2, optico.getGraduacionEsferica());
                    ps.setString(3, optico.getTipoEnfoque());
                    ps.setString(4, unirTratamientos(optico.getTratamientosOpticos()));
                    ps.executeUpdate();
                }
            } else if (venta instanceof LenteSol sol) {
                try (PreparedStatement ps = conn.prepareStatement(sqlSol)) {
                    ps.setString(1, sol.getCodigoVenta());
                    ps.setString(2, unirTratamientos(sol.getTratamientos()));
                    ps.setBoolean(3, sol.isConGraduacionMedica());
                    if (sol.isConGraduacionMedica()) {
                        ps.setString(4, sol.getTinteCristal());
                        ps.setDouble(5, sol.getGraduacionEsferica());
                        ps.setString(6, sol.getTipoEnfoque());
                    } else {
                        ps.setNull(4, Types.VARCHAR);
                        ps.setNull(5, Types.DECIMAL);
                        ps.setNull(6, Types.VARCHAR);
                    }
                    ps.executeUpdate();
                }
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
        String sqlVenta = """
                UPDATE venta_lente
                SET tipo_lente = ?, marca = ?, fecha_venta = ?, precio_armazon = ?, estado = ?, rut_cliente = ?
                WHERE codigo_venta = ?
                """;
        String sqlOptico = """
                INSERT INTO lente_optico (codigo_venta, graduacion_esferica, tipo_enfoque, tratamientos)
                VALUES (?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    graduacion_esferica = VALUES(graduacion_esferica),
                    tipo_enfoque = VALUES(tipo_enfoque),
                    tratamientos = VALUES(tratamientos)
                """;
        String sqlSol = """
                INSERT INTO lente_sol (codigo_venta, tratamientos, con_graduacion_medica, tinte_cristal, graduacion_esferica, tipo_enfoque)
                VALUES (?, ?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    tratamientos = VALUES(tratamientos),
                    con_graduacion_medica = VALUES(con_graduacion_medica),
                    tinte_cristal = VALUES(tinte_cristal),
                    graduacion_esferica = VALUES(graduacion_esferica),
                    tipo_enfoque = VALUES(tipo_enfoque)
                """;

        Connection conn = null;
        try {
            conn = ConnectionDB.obtenerConexion();
            conn.setAutoCommit(false);

            guardarOActualizarCliente(conn, venta.getCliente());

            int filasAfectadas;
            try (PreparedStatement ps = conn.prepareStatement(sqlVenta)) {
                ps.setString(1, (venta instanceof LenteOptico) ? "OPTICO" : "SOL");
                ps.setString(2, venta.getMarca());
                ps.setDate(3, convertirFechaASql(venta.getFechaVenta()));
                ps.setInt(4, venta.getPrecioArmazon());
                ps.setString(5, venta.getEstado());
                ps.setString(6, venta.getCliente().getRut());
                ps.setString(7, venta.getCodigoVenta());
                filasAfectadas = ps.executeUpdate();
            }

            if (venta instanceof LenteOptico optico) {
                try (PreparedStatement psDel = conn.prepareStatement("DELETE FROM lente_sol WHERE codigo_venta = ?")) {
                    psDel.setString(1, optico.getCodigoVenta());
                    psDel.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(sqlOptico)) {
                    ps.setString(1, optico.getCodigoVenta());
                    ps.setDouble(2, optico.getGraduacionEsferica());
                    ps.setString(3, optico.getTipoEnfoque());
                    ps.setString(4, unirTratamientos(optico.getTratamientosOpticos()));
                    ps.executeUpdate();
                }
            } else if (venta instanceof LenteSol sol) {
                try (PreparedStatement psDel = conn.prepareStatement("DELETE FROM lente_optico WHERE codigo_venta = ?")) {
                    psDel.setString(1, sol.getCodigoVenta());
                    psDel.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(sqlSol)) {
                    ps.setString(1, sol.getCodigoVenta());
                    ps.setString(2, unirTratamientos(sol.getTratamientos()));
                    ps.setBoolean(3, sol.isConGraduacionMedica());
                    if (sol.isConGraduacionMedica()) {
                        ps.setString(4, sol.getTinteCristal());
                        ps.setDouble(5, sol.getGraduacionEsferica());
                        ps.setString(6, sol.getTipoEnfoque());
                    } else {
                        ps.setNull(4, Types.VARCHAR);
                        ps.setNull(5, Types.DECIMAL);
                        ps.setNull(6, Types.VARCHAR);
                    }
                    ps.executeUpdate();
                }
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
                SELECT v.codigo_venta, v.tipo_lente, v.marca, v.fecha_venta, v.precio_armazon, v.estado, v.rut_cliente,
                       c.nombre, c.apellido_p, c.apellido_m, c.telefono, c.prevision,
                       lo.graduacion_esferica AS opt_grad, lo.tipo_enfoque AS opt_enfoque, lo.tratamientos AS opt_trat,
                       ls.tratamientos AS sol_trat, ls.con_graduacion_medica, ls.tinte_cristal,
                       ls.graduacion_esferica AS sol_grad, ls.tipo_enfoque AS sol_enfoque
                FROM venta_lente v
                INNER JOIN cliente c ON v.rut_cliente = c.rut
                LEFT JOIN lente_optico lo ON v.codigo_venta = lo.codigo_venta
                LEFT JOIN lente_sol ls ON v.codigo_venta = ls.codigo_venta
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
                    String fecha = convertirFechaAUI(rs.getDate("fecha_venta"));
                    int precio = rs.getInt("precio_armazon");
                    String estado = rs.getString("estado");

                    VentaLente venta;
                    if ("OPTICO".equalsIgnoreCase(tipo)) {
                        venta = new LenteOptico(
                                codigo, marca, fecha, precio, cliente,
                                rs.getDouble("opt_grad"),
                                rs.getString("opt_enfoque"),
                                separarTratamientos(rs.getString("opt_trat"))
                        );
                    } else {
                        boolean conGrad = rs.getBoolean("con_graduacion_medica");
                        venta = new LenteSol(
                                codigo, marca, fecha, precio, cliente,
                                separarTratamientos(rs.getString("sol_trat")),
                                conGrad,
                                conGrad ? rs.getDouble("sol_grad") : 0.0,
                                conGrad ? rs.getString("sol_enfoque") : null,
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