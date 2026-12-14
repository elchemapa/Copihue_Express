package com.example.copihue_express.dao;
import com.example.copihue_express.model.Remitente;
import java.sql.SQLException;
public class TestRemitenteDAO {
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

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
