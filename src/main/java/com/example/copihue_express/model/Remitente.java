package com.example.copihue_express.model;

public class Remitente {
    private String rut;
    private String nombre;
    private String telefono;

    public Remitente() {
    }

    public Remitente(String rut, String nombre, String telefono) {
        this.setRut(rut);
        this.setNombre(nombre);
        this.setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || !rut.matches("[0-9]{7,8}-[0-9Kk]")) {
            throw new IllegalArgumentException("El rut no puede estar vacio y debe cumplir con el formato correcto");
        }
        this.rut = rut.toUpperCase();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede ser nulo ni estar vacio");
        }
        this.nombre = nombre;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.matches("[0-9]{9}")) {
            throw new IllegalArgumentException("El telefono no puede estar vacio y debe cumplir el formato");
        }
        this.telefono = telefono;
    }
}
