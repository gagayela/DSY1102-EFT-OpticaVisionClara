package com.example.opticavisionclara.modelo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Cliente {

    private String rut;
    private String nombreCompleto;
    private String telefono;
    private String prevision;
    private List<VentaLente> ordenes;

    private static final List<String> PREVISIONES_VALIDAS = Arrays.asList("Fonasa", "Isapre", "Particular");

    public Cliente() {
        this.ordenes = new ArrayList<>();
    }

    public Cliente(String rut, String nombreCompleto, String telefono, String prevision) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
        setPrevision(prevision);
        this.ordenes = new ArrayList<>();
    }

    public void agregarOrden(VentaLente orden) {
        if (orden == null) {
            throw new IllegalArgumentException("La orden no puede ser nula.");
        }
        if (this.ordenes.size() >= 3) {
            throw new IllegalArgumentException("El cliente ya tiene el máximo de 3 órdenes asociadas.");
        }
        this.ordenes.add(orden);
    }

    public List<VentaLente> getOrdenes() {
        return ordenes;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || !validarRutChileno(rut)) {
            throw new IllegalArgumentException("El RUT ingresado no es válido.");
        }
        this.rut = rut.trim().replace(".", "").toUpperCase();
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre completo es obligatorio.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || telefono.trim().length() != 9 || !esSoloNumeros(telefono.trim())) {
            throw new IllegalArgumentException("El teléfono debe tener exactamente 9 dígitos numéricos.");
        }
        this.telefono = telefono.trim();
    }

    public String getPrevision() {
        return prevision;
    }

    public void setPrevision(String prevision) {
        if (prevision == null || !PREVISIONES_VALIDAS.contains(prevision.trim())) {
            throw new IllegalArgumentException("Previsión inválida. Debe ser: Fonasa, Isapre o Particular.");
        }
        this.prevision = prevision.trim();
    }

    private boolean esSoloNumeros(String texto) {
        for (int i = 0; i < texto.length(); i++) {
            if (!Character.isDigit(texto.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    private boolean validarRutChileno(String rut) {
        String limpio = rut.trim().replace(".", "").toUpperCase();
        if (!limpio.contains("-")) {
            return false;
        }

        String[] partes = limpio.split("-");
        if (partes.length != 2) {
            return false;
        }

        String cuerpo = partes[0];
        String dv = partes[1];

        if (cuerpo.length() < 7 || cuerpo.length() > 8 || !esSoloNumeros(cuerpo) || dv.length() != 1) {
            return false;
        }

        int suma = 0;
        int multiplicador = 2;

        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            int digito = Character.getNumericValue(cuerpo.charAt(i));
            suma += digito * multiplicador;
            multiplicador++;
            if (multiplicador > 7) {
                multiplicador = 2;
            }
        }

        int resto = 11 - (suma % 11);
        String dvEsperado;
        if (resto == 11) {
            dvEsperado = "0";
        } else if (resto == 10) {
            dvEsperado = "K";
        } else {
            dvEsperado = String.valueOf(resto);
        }

        return dv.equals(dvEsperado);
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}