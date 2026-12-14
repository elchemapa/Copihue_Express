package com.example.copihue_express.config;
import java.sql.Connection;
import java.sql.SQLException;

public class TestConexion {
    public static void main(String[] args){
        try (Connection conexion = Conexion.getConnection()){
            System.out.println("Conexion exitosa");
        }catch (SQLException e){
            System.out.println("Error de conexion: " + e.getMessage());
        }
    }
}
