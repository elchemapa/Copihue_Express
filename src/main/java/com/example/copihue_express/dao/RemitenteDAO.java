package com.example.copihue_express.dao;
import com.example.copihue_express.model.Remitente;
import java.sql.SQLException;
import java.util.List;

public interface RemitenteDAO {
    void crear(Remitente remitente) throws SQLException;
    Remitente buscarPorRut(String rut) throws SQLException;
    List<Remitente> listar() throws SQLException;
}
