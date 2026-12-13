package com.example.opticavisionclara.modelo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class LenteSol extends VentaLente {

    private List<String> tratamientos;
    private boolean conGraduacionMedica;
    private double graduacionEsferica;
    private String tipoEnfoque;
    private String tinteCristal;

    private static final List<String> TRATAMIENTOS_VALIDOS = Arrays.asList(
            "Polarizado", "Espejado", "Filtro Luz Azul", "Antirreflejo"
    );
    private static final List<String> ENFOQUES_VALIDOS = Arrays.asList("Monofocal", "Bifocal", "Multifocal");
    private static final List<String> TINTES_VALIDOS = Arrays.asList("Rosado", "Gris", "Café", "Verde");

    public LenteSol() {
        super();
        this.tratamientos = new ArrayList<>();
    }

    public LenteSol(String codigoVenta, String marca, String fechaVenta, int precioArmazon, Cliente cliente,
                    List<String> tratamientos, boolean conGraduacionMedica,
                    double graduacionEsferica, String tipoEnfoque, String tinteCristal) {
        super(codigoVenta, marca, fechaVenta, precioArmazon, cliente);
        setTratamientos(tratamientos);
        setDatosGraduacionSol(conGraduacionMedica, graduacionEsferica, tipoEnfoque, tinteCristal);
    }

    @Override
    public void setCodigoVenta(String codigoVenta) {
        if (codigoVenta == null || !esCodigoSolValido(codigoVenta.trim().toUpperCase())) {
            throw new IllegalArgumentException("El código de Lente de Sol debe tener el formato F-0000.");
        }
        super.setCodigoVenta(codigoVenta);
    }

    private boolean esCodigoSolValido(String codigo) {
        if (codigo.length() != 6 || !codigo.startsWith("F-")) {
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
        int totalCristal = 40000;

        if (tratamientos != null) {
            if (tratamientos.contains("Polarizado") || tratamientos.contains("Espejado")) {
                totalCristal += 18000;
            }
            if (tratamientos.contains("Antirreflejo") || tratamientos.contains("Filtro Luz Azul")) {
                totalCristal += 12000;
            }
        }

        if (conGraduacionMedica) {
            totalCristal += 20000;
            if ("Multifocal".equals(tipoEnfoque)) {
                totalCristal += 35000;
            } else if ("Bifocal".equals(tipoEnfoque)) {
                totalCristal += 15000;
            }
        }

        return getPrecioArmazon() + totalCristal;
    }

    public void setDatosGraduacionSol(boolean conGraduacionMedica, double graduacionEsferica,
                                      String tipoEnfoque, String tinteCristal) {
        this.conGraduacionMedica = conGraduacionMedica;

        if (conGraduacionMedica) {
            if (graduacionEsferica < -20.00 || graduacionEsferica > 20.00) {
                throw new IllegalArgumentException("La graduación médica de sol debe estar entre -20.00 y +20.00.");
            }
            if (tipoEnfoque == null || !ENFOQUES_VALIDOS.contains(tipoEnfoque.trim())) {
                throw new IllegalArgumentException("Debe elegir un tipo de enfoque válido: Monofocal, Bifocal o Multifocal.");
            }
            if (tinteCristal == null || !TINTES_VALIDOS.contains(tinteCristal.trim())) {
                throw new IllegalArgumentException("Debe elegir un tinte válido: Rosado, Gris, Café o Verde.");
            }
            this.graduacionEsferica = graduacionEsferica;
            this.tipoEnfoque = tipoEnfoque.trim();
            this.tinteCristal = tinteCristal.trim();
        } else {
            if (tinteCristal != null && !tinteCristal.trim().isEmpty()) {
                throw new IllegalArgumentException("El tinte solo aplica si el lente lleva graduación médica.");
            }
            this.graduacionEsferica = 0.0;
            this.tipoEnfoque = null;
            this.tinteCristal = null;
        }
    }

    public List<String> getTratamientos() {
        return tratamientos;
    }

    public void setTratamientos(List<String> tratamientos) {
        if (tratamientos == null) {
            this.tratamientos = new ArrayList<>();
            return;
        }
        List<String> validados = new ArrayList<>();
        for (String t : tratamientos) {
            if (t == null || !TRATAMIENTOS_VALIDOS.contains(t.trim())) {
                throw new IllegalArgumentException("Tratamiento inválido: " + t);
            }
            if (!validados.contains(t.trim())) {
                validados.add(t.trim());
            }
        }
        this.tratamientos = validados;
    }

    public boolean isConGraduacionMedica() {
        return conGraduacionMedica;
    }

    public double getGraduacionEsferica() {
        return graduacionEsferica;
    }

    public String getTipoEnfoque() {
        return tipoEnfoque;
    }

    public String getTinteCristal() {
        return tinteCristal;
    }
}