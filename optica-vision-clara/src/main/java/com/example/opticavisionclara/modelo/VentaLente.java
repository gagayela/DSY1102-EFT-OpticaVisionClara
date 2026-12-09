package com.example.opticavisionclara.modelo;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public abstract class VentaLente implements IGarantizable {

    private String codigoVenta;
    private String marca;
    private String fechaVenta;
    private int precioArmazon;
    private String estado;
    private Cliente cliente;

    private static final List<String> Marcas_Validadas = List.of("Rayban", "Oakley", "Vogue", "Harper");
    private static final List<String> Estados_Validados = List.of("Ingresado", "En taller", "Listo para retiro", "Entregado");

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter
            .ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    private static final LocalDate FECHA_MINIMA = LocalDate.of(2020, 1, 1);

    public abstract int calcularPrecioTotal();


    public VentaLente() {
    }

    public VentaLente(String codigoVenta, String marca, String fechaVenta, int precioArmazon, String estado) {
        setCodigoVenta(codigoVenta);
        setMarca(marca);
        setFechaVenta(fechaVenta);
        setPrecioArmazon(precioArmazon);
        this.estado = "Ingresado";
    }


    public boolean verificarGarantia() {
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        LocalDate fechaCompra = LocalDate.parse(this.fechaVenta, formato);
        return !LocalDate.now().isAfter(fechaCompra.plusMonths(12));
    }

    public String getCodigoVenta() {
        return codigoVenta;
    }

    public void setCodigoVenta(String codigoVenta) {
        if (codigoVenta == null || codigoVenta.isBlank()) {
            throw new IllegalArgumentException("El código no puede estar vacío.");
        }
        this.codigoVenta = codigoVenta.trim();
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca == null || !Marcas_Validadas.contains(marca.trim())) {
            throw new IllegalArgumentException("Marca inválida. Debe ser: Rayban, Oakley, Vogue o Harper.");
        }
        this.marca = marca.trim();
    }

    public String getFechaVenta() {
        return fechaVenta;
    }

    public void setFechaVenta(String fechaVenta) {

        if (fechaVenta == null || fechaVenta.isBlank()) {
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
            throw new IllegalArgumentException("El precio no puede ser menor o igual a 0.");
        }
        this.precioArmazon = precioArmazon;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || ! Estados_Validados.contains(estado.trim())) {
            throw new IllegalArgumentException(
                    "Estado inválido. Debe ser: Ingresada, En taller, Lista para retiro o Entregada."
            );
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
}
