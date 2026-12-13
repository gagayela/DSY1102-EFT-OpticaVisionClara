package com.example.opticavisionclara.modelo;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

public abstract class VentaLente implements IGarantizable {

    private String codigoVenta;
    private String marca;
    private String fechaVenta;
    private int precioArmazon;
    private String estado;
    private Cliente cliente;

    private static final List<String> MARCAS_VALIDAS = Arrays.asList("Ray-Ban", "Oakley", "Vogue", "Harper");
    private static final List<String> ESTADOS_VALIDOS = Arrays.asList(
            "Ingresada",
            "En taller",
            "Lista para retiro",
            "Entregada"
    );

    public VentaLente() {
        this.estado = "Ingresada";
    }

    public VentaLente(String codigoVenta, String marca, String fechaVenta, int precioArmazon, Cliente cliente) {
        setCodigoVenta(codigoVenta);
        setMarca(marca);
        setFechaVenta(fechaVenta);
        setPrecioArmazon(precioArmazon);
        setCliente(cliente);
        this.estado = "Ingresada";
    }

    public abstract int calcularPrecioTotal();

    public int calcularPrecioTotal(int descuentoPorcentaje) {
        if (descuentoPorcentaje < 0 || descuentoPorcentaje > 100) {
            throw new IllegalArgumentException("El descuento debe estar entre 0% y 100%.");
        }
        int total = calcularPrecioTotal();
        return total - (total * descuentoPorcentaje / 100);
    }

    @Override
    public boolean verificarGarantia() {
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        LocalDate fechaCompra = LocalDate.parse(this.fechaVenta, formato);
        LocalDate fechaVencimiento = fechaCompra.plusMonths(12);
        return !LocalDate.now().isAfter(fechaVencimiento);
    }

    public String getCodigoVenta() {
        return codigoVenta;
    }

    public void setCodigoVenta(String codigoVenta) {
        // Evita modificar el código una vez asignado (inmutable)
        if (this.codigoVenta != null) {
            throw new IllegalArgumentException("El código de venta no se puede modificar una vez registrado.");
        }
        if (codigoVenta == null || codigoVenta.trim().isEmpty()) {
            throw new IllegalArgumentException("El código de venta no puede estar vacío.");
        }
        this.codigoVenta = codigoVenta.trim().toUpperCase();
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca == null || !MARCAS_VALIDAS.contains(marca.trim())) {
            throw new IllegalArgumentException("Marca inválida. Debe ser: Rayban, Oakley, Vogue o Harper.");
        }
        this.marca = marca.trim();
    }

    public String getFechaVenta() {
        return fechaVenta;
    }

    public void setFechaVenta(String fechaVenta) {
        if (fechaVenta == null || fechaVenta.trim().isEmpty()) {
            throw new IllegalArgumentException("La fecha no puede estar vacía.");
        }

        try {
            DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            LocalDate fecha = LocalDate.parse(fechaVenta.trim(), formato);
            LocalDate minima = LocalDate.of(2020, 1, 1);

            if (fecha.isBefore(minima) || fecha.isAfter(LocalDate.now())) {
                throw new IllegalArgumentException("La fecha debe estar entre 01/01/2020 y hoy.");
            }

            this.fechaVenta = fechaVenta.trim();
        } catch (Exception e) {
            throw new IllegalArgumentException("Fecha inválida. Use el formato dd/MM/yyyy entre 01/01/2020 y hoy.");
        }
    }

    public int getPrecioArmazon() {
        return precioArmazon;
    }

    public void setPrecioArmazon(int precioArmazon) {
        if (precioArmazon <= 0) {
            throw new IllegalArgumentException("El precio del armazón debe ser mayor a 0.");
        }
        this.precioArmazon = precioArmazon;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || !ESTADOS_VALIDOS.contains(estado.trim())) {
            throw new IllegalArgumentException("Estado inválido. Debe ser: Ingresada, En taller, Lista para retiro o Entregada.");
        }
        if ("Entregada".equals(this.estado) && !estado.trim().equals("Entregada")) {
            throw new IllegalArgumentException("Una orden entregada no puede cambiar de estado.");
        }
        this.estado = estado.trim();
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("La venta debe estar asociada a un cliente.");
        }
        this.cliente = cliente;
    }

    @Override
    public String toString() {
        return codigoVenta + " - " + marca + " (" + estado + ") - Total: $" + calcularPrecioTotal();
    }
}