package com.example.opticavisionclara.modelo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Cliente {

    private String rut;
    private String nombre;
    private String apellidoP;
    private String apellidoM;
    private String telefono;
    private String prevision;
    private List<VentaLente> ordenes;

    private static final List<String> PREVISIONES_VALIDAS = Arrays.asList("Fonasa", "Isapre", "Particular");

    public Cliente() {
        this.ordenes = new ArrayList<>();
    }

    public Cliente(String rut, String nombre,String apellidoP, String apellidoM, String telefono, String prevision) {
        setRut(rut);
        setNombre(nombre);
        setApellidoP(apellidoP);
        setApellidoM(apellidoM);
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

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    public String getApellidoP() {
        return apellidoP;
    }

    public void setApellidoP(String apellidoP) {
        if (apellidoP == null || apellidoP.trim().isEmpty()) {
            throw new IllegalArgumentException("El apellido paterno es obligatorio.");
        }
        this.apellidoP = apellidoP.trim();
    }

    public String getApellidoM() {
        return apellidoM;
    }

    public void setApellidoM(String apellidoM) {
        if (apellidoM == null || apellidoM.trim().isEmpty()) {
            throw new IllegalArgumentException("El apellido materno es obligatorio.");
        }
        this.apellidoM = apellidoM.trim();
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
        return nombre + " (" + rut + ")";
    }
}