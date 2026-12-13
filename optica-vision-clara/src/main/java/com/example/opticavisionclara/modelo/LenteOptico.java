package com.example.opticavisionclara.modelo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class LenteOptico extends VentaLente {

    private double graduacionEsferica;
    private String tipoEnfoque;
    private List<String> tratamientosOpticos;

    private static final List<String> ENFOQUES_VALIDOS = Arrays.asList("Monofocal", "Bifocal", "Multifocal");
    private static final List<String> TRATAMIENTOS_VALIDOS = Arrays.asList("Antirreflejo", "Filtro Luz Azul");

    public LenteOptico() {
        super();
        this.tratamientosOpticos = new ArrayList<>();
    }

    public LenteOptico(String codigoVenta, String marca, String fechaVenta, int precioArmazon, Cliente cliente,
                       double graduacionEsferica, String tipoEnfoque, List<String> tratamientosOpticos) {
        super(codigoVenta, marca, fechaVenta, precioArmazon, cliente);
        setGraduacionEsferica(graduacionEsferica);
        setTipoEnfoque(tipoEnfoque);
        setTratamientosOpticos(tratamientosOpticos);
    }

    @Override
    public void setCodigoVenta(String codigoVenta) {
        if (codigoVenta == null || !esCodigoOpticoValido(codigoVenta.trim().toUpperCase())) {
            throw new IllegalArgumentException("El código de Lente Óptico debe tener el formato E-0000.");
        }
        super.setCodigoVenta(codigoVenta);
    }

    private boolean esCodigoOpticoValido(String codigo) {
        if (codigo.length() != 6 || !codigo.startsWith("E-")) {
            return false;
        }
        String numeros = codigo.substring(2);
        for (int i = 0; i < numeros.length(); i++) {
            if (!Character.isDigit(numeros.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public int calcularPrecioTotal() {
        int totalCristal = 45000;

        if ("Multifocal".equals(tipoEnfoque)) {
            totalCristal += 35000;
        } else if ("Bifocal".equals(tipoEnfoque)) {
            totalCristal += 15000;
        }

        if (tratamientosOpticos != null && !tratamientosOpticos.isEmpty()) {
            totalCristal += 12000;
        }

        return getPrecioArmazon() + totalCristal;
    }

    public double getGraduacionEsferica() {
        return graduacionEsferica;
    }

    public void setGraduacionEsferica(double graduacionEsferica) {
        if (graduacionEsferica < -20.00 || graduacionEsferica > 20.00) {
            throw new IllegalArgumentException("La graduación esférica debe estar entre -20.00 y +20.00.");
        }
        this.graduacionEsferica = graduacionEsferica;
    }

    public String getTipoEnfoque() {
        return tipoEnfoque;
    }

    public void setTipoEnfoque(String tipoEnfoque) {
        if (tipoEnfoque == null || !ENFOQUES_VALIDOS.contains(tipoEnfoque.trim())) {
            throw new IllegalArgumentException("Tipo de enfoque inválido. Debe ser: Monofocal, Bifocal o Multifocal.");
        }
        this.tipoEnfoque = tipoEnfoque.trim();
    }

    public List<String> getTratamientosOpticos() {
        return tratamientosOpticos;
    }

    public void setTratamientosOpticos(List<String> tratamientosOpticos) {
        if (tratamientosOpticos == null) {
            this.tratamientosOpticos = new ArrayList<>();
            return;
        }

        List<String> validados = new ArrayList<>();
        for (String t : tratamientosOpticos) {
            if (t == null || !TRATAMIENTOS_VALIDOS.contains(t.trim())) {
                throw new IllegalArgumentException("Tratamiento inválido. Debe ser: Antirreflejo o Filtro Luz Azul.");
            }
            if (!validados.contains(t.trim())) {
                validados.add(t.trim());
            }
        }
        this.tratamientosOpticos = validados;
    }
}