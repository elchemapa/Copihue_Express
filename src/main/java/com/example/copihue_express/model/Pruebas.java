package com.example.copihue_express.model;

public class Pruebas {
    public static void main(String[] args) {
        Remitente remitente = new Remitente("12345678-k","Javier Barriga", "123456789");
        System.out.println(remitente.getNombre());
        System.out.println(remitente.getRut());
        System.out.println(remitente.getTelefono());
    }
}
