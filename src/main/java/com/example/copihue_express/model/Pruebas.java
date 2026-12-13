package com.example.copihue_express.model;

public class Pruebas {
    public static void main(String[] args) {
        Remitente remitente = new Remitente("12345678-k","Javier Barriga", "123456789");
        System.out.println(remitente.getNombre());
        System.out.println(remitente.getRut());
        System.out.println(remitente.getTelefono());

        Sobre sobre = new Sobre("SB-000001","Documentos","Javier Barriga","Concepcion","Nacional",remitente,100,"Certificado");
        System.out.println(sobre.calcularCostoBase());
        System.out.println(sobre.calcularCosto());
    }
}
