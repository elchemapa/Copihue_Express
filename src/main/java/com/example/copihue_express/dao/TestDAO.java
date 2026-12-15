package com.example.copihue_express.dao;

import com.example.copihue_express.model.Envio;
import com.example.copihue_express.model.Remitente;
import com.example.copihue_express.model.Sobre;

import java.sql.SQLException;

public class TestDAO {
    public static void main(String[] args) {
        RemitenteDAO dao = new RemitenteDAOImpl();

        try {
            System.out.println("LISTADO DE REMITENTES");

            for (Remitente remitente : dao.listar()) {
                System.out.println(remitente.getRut() + " - "
                        + remitente.getNombre() + " - "
                        + remitente.getTelefono());
            }

            System.out.println("\nBUSQUEDA POR RUT");

            Remitente encontrado = dao.buscarPorRut("12345678-K");

            if (encontrado != null) {
                System.out.println(encontrado.getNombre());
            } else {
                System.out.println("Remitente no encontrado");
            }
            EnvioDAO envioDAO = new EnvioDAOImpl();

            System.out.println("\n=== LISTADO DE ENVIOS ===");

            for (Envio envio : envioDAO.listar()) {
                System.out.println(
                        envio.getCodigo() + " | " +
                                envio.getClass().getSimpleName() + " | " +
                                envio.getEstado() + " | $" +
                                envio.calcularCosto()
                );
            }

            System.out.println("\n=== BUSQUEDA POR CODIGO ===");

            Envio envioEncontrado = envioDAO.buscarPorCodigo("PQ-000001");

            if (envioEncontrado != null) {
                System.out.println(envioEncontrado.getCodigo());
                System.out.println(envioEncontrado.getDescripcion());
                System.out.println(envioEncontrado.getEstado());
            }

            System.out.println("\n=== REGISTRO DE ENVIO ===");

            if (envioDAO.buscarPorCodigo("SB-000003") == null) {
                Remitente remitente = dao.buscarPorRut("34567890-2");

                Sobre nuevo = new Sobre(
                        "SB-000003",
                        "Documentos de prueba",
                        "Pedro Soto",
                        "Concepcion",
                        "Local",
                        remitente,
                        30,
                        "Normal"
                );

                envioDAO.crear(nuevo);
                System.out.println("Envio registrado correctamente");
            } else {
                System.out.println("El envio de prueba ya existe");
            }

            System.out.println("\n=== TOTAL DE ENVIOS ===");
            System.out.println(envioDAO.listar().size());

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
