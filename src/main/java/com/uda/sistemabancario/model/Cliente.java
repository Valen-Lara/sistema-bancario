package com.uda.sistemabancario.model;

import com.uda.sistemabancario.model.enums.TipoMembresia;

public class Cliente {

    private int idCliente;
    private String nombreCompleto;
    private String dni;
    private TipoMembresia membresia;

    public Cliente(String nombreCompleto, String dni) {
        this.nombreCompleto = nombreCompleto;
        this.dni = dni;
        this.membresia = TipoMembresia.BASICA;
    }

    public Cliente(int idCliente, String nombreCompleto, String dni) {
        this.idCliente = idCliente;
        this.nombreCompleto = nombreCompleto;
        this.dni = dni;
        this.membresia = TipoMembresia.BASICA;
    }

    public int getIdCliente()                       { return idCliente; }
    public void setIdCliente(int idCliente)         { this.idCliente = idCliente; }

    public String getNombreCompleto()               { return nombreCompleto; }
    public void setNombreCompleto(String n)         { this.nombreCompleto = n; }

    public String getDni()                          { return dni; }
    public void setDni(String dni)                  { this.dni = dni; }

    public TipoMembresia getMembresia()             { return membresia; }
    public void setMembresia(TipoMembresia m)       { this.membresia = m; }

    @Override
    public String toString() {
        return "Cliente{id=" + idCliente + ", nombre='" + nombreCompleto
                + "', dni='" + dni + "', membresia=" + membresia + "}";
    }
}
