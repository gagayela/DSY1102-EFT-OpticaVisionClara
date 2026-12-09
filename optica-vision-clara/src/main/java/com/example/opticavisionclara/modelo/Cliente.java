package com.example.opticavisionclara.modelo;

import java.util.List;

public class Cliente {

    private String rut;
    private String nombreCompleto;
    private String telefono;
    private String prevision;

    private static final List<String> PREVISIONES_VALIDAS = List.of("Fonasa", "Isapre", "Particular");


    public Cliente(String rut, String nombreCompleto, String telefono, String prevision) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
        setPrevision(prevision);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || !validarRutChileno(rut)) {
            throw new IllegalArgumentException("El RUT ingresado no tiene un formato chileno válido.");
        }
        this.rut = rut.trim().toUpperCase();
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new IllegalArgumentException("El nombre completo es obligatorio y no puede estar vacío.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.trim().matches("\\d{9}")) {
            throw new IllegalArgumentException("El teléfono debe contener exactamente 9 dígitos numéricos.");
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

    // Validación estándar de RUT chileno (acepta con o sin puntos, con guion)
    private boolean validarRutChileno(String rut) {
        String rutLimpio = rut.trim().replace(".", "").toUpperCase();
        if (!rutLimpio.matches("^\\d{7,8}-[0-9K]$")) {
            return false;
        }
        String[] partes = rutLimpio.split("-");
        int cuerpo = Integer.parseInt(partes[0]);
        char dvIngresado = partes[1].charAt(0);

        int m = 0, s = 1;
        for (; cuerpo != 0; cuerpo /= 10) {
            s = (s + cuerpo % 10 * (9 - m++ % 6)) % 11;
        }
        char dvCalculado = (char) (s != 0 ? s + 47 : 75);
        return dvIngresado == dvCalculado;
    }







}
