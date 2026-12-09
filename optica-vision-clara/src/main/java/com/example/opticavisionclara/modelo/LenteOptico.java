package com.example.opticavisionclara.modelo;

public class LenteOptico  extends VentaLente{


    @Override
    public int calcularPrecioTotal() {
        return 0;
    }

    @Override
    public boolean verificarGarantia() {
        return false;
    }
}
