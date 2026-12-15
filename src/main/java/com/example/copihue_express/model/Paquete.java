package com.example.copihue_express.model;


public class Paquete extends Envio implements Pesable {
    private int peso;
    private String tamano;

    public Paquete(String codigo, String descripcion, String destinatario, String ciudadDestino, String zona, Remitente remitente, int peso, String tamano) {
        super(codigo, descripcion, destinatario, ciudadDestino, zona, remitente);
        if (!codigo.startsWith("PQ-")) {
            throw new IllegalArgumentException("El codigo de un paquete debe comenzar con PQ");
        }
        this.setPeso(peso);
        this.setTamano(tamano);
    }

    @Override
    public int getPeso() {
        return peso;
    }

    public void setPeso(int peso) {
        if (peso < 1 || peso > 30) {
            throw new IllegalArgumentException("El peso debe estar entre 1 y 30 kilos");
        }
        this.peso = peso;
    }

    public String getTamano() {
        return tamano;
    }

    public void setTamano(String tamano) {
        if (!"Pequeño".equals(tamano) && !"Mediano".equals(tamano) && !"Grande".equals(tamano)) {
            throw new IllegalArgumentException("El tamaño debe ser Pequeño, Mediano o Grande");
        }
        this.tamano = tamano;
    }

    @Override
    public int calcularCostoBase() {
        int costo = 4500 + (this.peso * 600);
        if ("Mediano".equals(this.tamano)) {
            costo = costo + 1500;
        } else if ("Grande".equals(this.tamano)) {
            costo = costo + 3000;
        }
        return costo;
    }
}
