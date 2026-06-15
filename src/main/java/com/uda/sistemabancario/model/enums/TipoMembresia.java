package com.uda.sistemabancario.model.enums;

public enum TipoMembresia {
    BASICA(0.015,  "Basica",   0.00),
    PREMIUM(0.005, "Premium",  500.00),
    BLACK(0.00,    "Black",    1500.00);

    private final double comision;
    private final String nombre;
    private final double costoMensual;

    TipoMembresia(double comision, String nombre, double costoMensual) {
        this.comision     = comision;
        this.nombre       = nombre;
        this.costoMensual = costoMensual;
    }

    public double getComision()     { return comision; }
    public String getNombre()       { return nombre; }
    public double getCostoMensual() { return costoMensual; }

    @Override
    public String toString() { return nombre; }
}
