package com.example.opticavisionclara.repository;
import com.example.opticavisionclara.dao.IVentaDAO;

import com.example.opticavisionclara.modelo.VentaLente;
import java.sql.SQLException;
import java.util.List;
public class VentaRepository {

    private final IVentaDAO ventaDAO;

    public VentaRepository(IVentaDAO ventaDAO) {
        if (ventaDAO == null) {
            throw new IllegalArgumentException("El DAO no puede ser nulo.");
        }
        this.ventaDAO = ventaDAO;
    }

    public void registrarVenta(VentaLente venta) throws SQLException {
        int ordenesActuales = ventaDAO.contarOrdenesPorCliente(venta.getCliente().getRut());
        if (ordenesActuales >= 3) {
            throw new IllegalArgumentException("El cliente ya tiene el máximo de 3 órdenes registradas.");
        }
        if (!ventaDAO.insertar(venta)) {
            throw new SQLException("No se pudo registrar la venta en la base de datos.");
        }
    }

    public void actualizarVenta(VentaLente venta) throws SQLException {
        if (!ventaDAO.actualizar(venta)) {
            throw new SQLException("No se encontró la venta para actualizar.");
        }
    }

    public void eliminarVenta(String codigoVenta) throws SQLException {
        if (!ventaDAO.eliminar(codigoVenta)) {
            throw new SQLException("No se pudo eliminar la venta seleccionada.");
        }
    }

    public List<VentaLente> listarVentas() throws SQLException {
        return ventaDAO.obtenerTodos();
    }
}

