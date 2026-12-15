package com.example.copihue_express.dao;
import com.example.copihue_express.model.Envio;
import java.sql.SQLException;
import java.util.List;

public interface EnvioDAO {
    void crear(Envio envio) throws SQLException;
    Envio buscarPorCodigo(String codigo) throws SQLException;
    List<Envio> listar() throws SQLException;
    void actualizar (Envio envio) throws SQLException;
    void eliminar (String codigo) throws SQLException;
}
