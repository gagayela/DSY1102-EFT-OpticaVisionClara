package com.example.opticavisionclara.dao;
import com.example.opticavisionclara.modelo.VentaLente;
import java.sql.SQLException;
import java.util.List;


public interface IVentaDAO {

        boolean insertar(VentaLente venta) throws SQLException;
        boolean actualizar(VentaLente venta) throws SQLException;
        boolean eliminar(String codigoVenta) throws SQLException;
        List<VentaLente> obtenerTodos() throws SQLException;
        int contarOrdenesPorCliente(String rut) throws SQLException;
}

