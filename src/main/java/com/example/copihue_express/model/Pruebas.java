package com.example.copihue_express.model;
import java.util.ArrayList;
public class Pruebas {
    public static void main(String[] args) {
        Remitente remitente = new Remitente("12345678-K", "Juan Perez", "912345678");

        Sobre sobre = new Sobre("SB-000001", "Documentos", "Pedro Soto", "Chillan", "Regional", remitente, 60, "Certificado");

        Paquete paquete = new Paquete("PQ-000001", "Ropa", "Maria Silva", "Concepcion", "Local", remitente, 8, "Mediano");

        Carga carga = new Carga("CG-000001", "Maquinaria", "Diego Torres", "Santiago", "Nacional", remitente, 120, 3);
        ArrayList<Envio> envios = new ArrayList<>();

        envios.add(sobre);
        envios.add(paquete);
        envios.add(carga);
        for (Envio envio : envios) {
            System.out.println(envio.getCodigo());
            System.out.println(envio.calcularCostoBase());
            System.out.println(envio.calcularCosto());
        }
    }
}
