package com.example.copihue_express.dao;

import com.example.copihue_express.config.Conexion;
import com.example.copihue_express.model.Remitente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RemitenteDAOImpl implements RemitenteDAO {
    @Override
    public void crear(Remitente remitente) throws SQLException {
        String sql = "INSERT INTO remitente (rut, nombre, telefono) VALUES (?,?,?)";
        try (Connection conexion = Conexion.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, remitente.getRut());
            ps.setString(2, remitente.getNombre());
            ps.setString(3, remitente.getTelefono());

            ps.executeUpdate();
        }

    }

    @Override
    public Remitente buscarPorRut(String rut) throws SQLException {
        String sql = "SELECT * FROM remitente WHERE rut = ?";
        try (Connection conexion = Conexion.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Remitente(
                            rs.getString("rut"),
                            rs.getString("nombre"),
                            rs.getString("telefono")
                    );
                }
            }
        }
        return null;
    }

    @Override
    public List<Remitente> listar() throws SQLException {
        List<Remitente> remitentes = new ArrayList<>();
        String sql = "SELECT * FROM remitente";
        try (Connection conexion = Conexion.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Remitente remitente = new Remitente(rs.getString("rut"), rs.getString("nombre"), rs.getString("telefono"));
                remitentes.add(remitente);
            }
        }
        return remitentes;
    }
}
