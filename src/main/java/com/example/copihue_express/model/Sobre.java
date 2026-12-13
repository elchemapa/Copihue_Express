package com.example.copihue_express.model;

public class Sobre extends Envio{
    private int cantidadHojas;
    private String servicio;

    public Sobre(String codigo, String descripcion, String destinatario, String ciudadDestino, String zona, Remitente remitente, int cantidadHojas, String servicio) {
        super(codigo, descripcion, destinatario, ciudadDestino, zona, remitente);
        if(!codigo.startsWith("SB-")){
            throw new IllegalArgumentException("El codigo de un sobre debe comenzar con SB");
        }
        this.setCantidadHojas(cantidadHojas);
        this.setServicio(servicio);
    }

    public int getCantidadHojas() {
        return cantidadHojas;
    }

    public void setCantidadHojas(int cantidadHojas) {
        if(cantidadHojas < 1 || cantidadHojas>100){
            throw new IllegalArgumentException("La cantidad de hojas debe estar entre 1 y 100");
        }
        this.cantidadHojas = cantidadHojas;
    }

    public String getServicio() {
        return servicio;
    }

    public void setServicio(String servicio) {
        if(!"Normal".equals(servicio) && !"Certificado".equals(servicio)){
            throw new IllegalArgumentException("El servicio debe ser Normal o Certificado");
        }
        this.servicio = servicio;
    }

    @Override
    public int calcularCostoBase() {
        int costo = 3000;
        if("Certificado".equals(this.servicio)){
            costo = costo + 2000;
        }

        if(this.cantidadHojas>50){
            costo=costo+1000;
        }
        return costo;
    }
}
