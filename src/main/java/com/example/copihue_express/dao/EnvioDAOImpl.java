package com.example.copihue_express.dao;

import com.example.copihue_express.config.Conexion;
import com.example.copihue_express.model.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;


public class EnvioDAOImpl implements EnvioDAO {
    @Override
    public void crear(Envio envio) throws SQLException {
        try (Connection conexion = Conexion.getConnection()) {
            conexion.setAutoCommit(false);

            try {
                insertarEnvio(conexion, envio);
                insertarSubtipo(conexion, envio);

                conexion.commit();
            } catch (SQLException | RuntimeException e) {
                conexion.rollback();
                throw e;
            }
        }

    }

    private void insertarEnvio(Connection conexion, Envio envio) throws SQLException {
        String sql = """
                INSERT INTO envio
                (codigo,descripcion,destinatario, ciudad_destino,
                zona,estado,remitente_rut)
                VALUES(?,?,?,?,?,?,?)
                """;

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, envio.getCodigo());
            ps.setString(2, envio.getDescripcion());
            ps.setString(3, envio.getDestinatario());
            ps.setString(4, envio.getCiudadDestino());
            ps.setString(5, envio.getZona());
            ps.setString(6, envio.getEstado());
            ps.setString(7, envio.getRemitente().getRut());
            ps.executeUpdate();
        }
    }

    private void insertarSubtipo(Connection conexion, Envio envio) throws SQLException {
        if (envio instanceof Sobre sobre) {
            String sql = "INSERT INTO sobre (codigo,cantidad_hojas,servicio)VALUES(?,?,?)";
            try (PreparedStatement ps = conexion.prepareStatement(sql)) {
                ps.setString(1, sobre.getCodigo());
                ps.setInt(2, sobre.getCantidadHojas());
                ps.setString(3, sobre.getServicio());
                ps.executeUpdate();
            }
        } else if (envio instanceof Paquete paquete) {
            String sql = "INSERT INTO paquete(codigo, peso,tamano)VALUES(?,?,?)";

            try (PreparedStatement ps = conexion.prepareStatement(sql)) {
                ps.setString(1, paquete.getCodigo());
                ps.setInt(2, paquete.getPeso());
                ps.setString(3, paquete.getTamano());
                ps.executeUpdate();
            }
        } else if (envio instanceof Carga carga) {
            String sql = "INSERT INTO carga (codigo,peso,cantidad_bultos)VALUES(?,?,?)";
            try (PreparedStatement ps = conexion.prepareStatement(sql)) {
                ps.setString(1, carga.getCodigo());
                ps.setInt(2, carga.getPeso());
                ps.setInt(3, carga.getCantidadBultos());
                ps.executeUpdate();
            }
        } else {
            throw new IllegalArgumentException("Tipo de envio no valido");
        }
    }

    private static final String SELECT_ENVIOS = """
            SELECT e.*, r.nombre, r.telefono,
                   s.cantidad_hojas, s.servicio,
                   p.peso AS peso_paquete, p.tamano,
                   c.peso AS peso_carga, c.cantidad_bultos
            FROM envio e
            JOIN remitente r ON e.remitente_rut = r.rut
            LEFT JOIN sobre s ON e.codigo = s.codigo
            LEFT JOIN paquete p ON e.codigo = p.codigo
            LEFT JOIN carga c ON e.codigo = c.codigo
            """;

    @Override
    public List<Envio> listar() throws SQLException {
        List<Envio> envios = new ArrayList<>();

        try (Connection conexion = Conexion.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SELECT_ENVIOS);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                envios.add(construirEnvio(rs));
            }
        }

        return envios;
    }

    @Override
    public Envio buscarPorCodigo(String codigo) throws SQLException {
        String sql = SELECT_ENVIOS + " WHERE e.codigo = ?";

        try (Connection conexion = Conexion.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, codigo);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return construirEnvio(rs);
                }
            }
        }

        return null;
    }

    private Envio construirEnvio(ResultSet rs) throws SQLException {
        Remitente remitente = new Remitente(
                rs.getString("remitente_rut"),
                rs.getString("nombre"),
                rs.getString("telefono")
        );

        String codigo = rs.getString("codigo");
        String descripcion = rs.getString("descripcion");
        String destinatario = rs.getString("destinatario");
        String ciudadDestino = rs.getString("ciudad_destino");
        String zona = rs.getString("zona");

        Envio envio;

        if (codigo.startsWith("SB-")) {
            envio = new Sobre(
                    codigo, descripcion, destinatario, ciudadDestino,
                    zona, remitente,
                    rs.getInt("cantidad_hojas"),
                    rs.getString("servicio")
            );

        } else if (codigo.startsWith("PQ-")) {
            envio = new Paquete(
                    codigo, descripcion, destinatario, ciudadDestino,
                    zona, remitente,
                    rs.getInt("peso_paquete"),
                    rs.getString("tamano")
            );

        } else if (codigo.startsWith("CG-")) {
            envio = new Carga(
                    codigo, descripcion, destinatario, ciudadDestino,
                    zona, remitente,
                    rs.getInt("peso_carga"),
                    rs.getInt("cantidad_bultos")
            );

        } else {
            throw new SQLException("Tipo de envio desconocido: " + codigo);
        }

        recuperarEstado(envio, rs.getString("estado"));

        return envio;
    }

    private void recuperarEstado(Envio envio, String estado) throws SQLException {
        switch (estado) {
            case "Admitido":
                break;

            case "En bodega":
                envio.setEstado("En bodega");
                break;

            case "En ruta":
                envio.setEstado("En bodega");
                envio.setEstado("En ruta");
                break;

            case "Entregado":
                envio.setEstado("En bodega");
                envio.setEstado("En ruta");
                envio.setEstado("Entregado");
                break;

            default:
                throw new SQLException("Estado desconocido: " + estado);
        }
    }

    @Override
    public void actualizar(Envio envio) throws SQLException {
        try (Connection conexion = Conexion.getConnection()) {
            conexion.setAutoCommit(false);
            try {
                actualizarEnvio(conexion, envio);
                actualizarSubtipo(conexion, envio);

                conexion.commit();
            } catch (SQLException | RuntimeException e) {
                conexion.rollback();
                throw e;
            }
        }
    }

    @Override
    public void eliminar(String codigo) throws SQLException {
        try (Connection conexion = Conexion.getConnection()) {
            conexion.setAutoCommit(false);
            try {
                eliminarSubtipo(conexion, codigo);
                eliminarEnvio(conexion, codigo);

                conexion.commit();
            } catch (SQLException | RuntimeException e) {
                conexion.rollback();
                throw e;
            }
        }
    }

    private void actualizarEnvio(Connection conexion, Envio envio) throws SQLException {
        String sql = """
                UPDATE envio
                SET descripcion =?, destinatario=?,ciudad_destino=?,zona=?,estado=?
                WHERE codigo =?
                """;
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, envio.getDescripcion());
            ps.setString(2, envio.getDestinatario());
            ps.setString(3, envio.getCiudadDestino());
            ps.setString(4, envio.getZona());
            ps.setString(5, envio.getEstado());
            ps.setString(6, envio.getCodigo());

            if (ps.executeUpdate() != 1) {
                throw new SQLException("No se pudo actualizar el envio");
            }
        }
    }

    private void actualizarSubtipo(Connection conexion, Envio envio) throws SQLException {
        if (envio instanceof Sobre sobre) {
            String sql = "UPDATE sobre SET cantidad_hojas =?, servicio=? WHERE codigo =?";
            try (PreparedStatement ps = conexion.prepareStatement(sql)) {
                ps.setInt(1, sobre.getCantidadHojas());
                ps.setString(2, sobre.getServicio());
                ps.setString(3, sobre.getCodigo());

                if (ps.executeUpdate() != 1) {
                    throw new SQLException("No se pudo actualizar el sobre");
                }
            }
        } else if (envio instanceof Paquete paquete) {
            String sql = "UPDATE paquete SET peso=?, tamano=? WHERE codigo=?";
            try (PreparedStatement ps = conexion.prepareStatement(sql)) {
                ps.setInt(1, paquete.getPeso());
                ps.setString(2, paquete.getTamano());
                ps.setString(3, paquete.getCodigo());
                if (ps.executeUpdate() != 1) {
                    throw new SQLException("No se pudo actualizar el paquete");
                }
            }

        } else if (envio instanceof Carga carga) {
            String sql = "UPDATE carga SET peso=?, cantidad_bultos=? WHERE codigo=?";
            try (PreparedStatement ps = conexion.prepareStatement(sql)) {
                ps.setInt(1, carga.getPeso());
                ps.setInt(2, carga.getCantidadBultos());
                ps.setString(3, carga.getCodigo());

                if (ps.executeUpdate() != 1) {
                    throw new SQLException("No se pudo actualizar la carga");
                }
            }
        } else {
            throw new IllegalArgumentException("Tipo de envio no valido");
        }
    }

    private void eliminarSubtipo(Connection conexion, String codigo) throws SQLException {
        String sql;
        if (codigo.startsWith("SB-")) {
            sql = "DELETE FROM sobre WHERE codigo =?";
        } else if (codigo.startsWith("PQ-")) {
            sql = "DELETE FROM paquete WHERE codigo = ?";
        } else if (codigo.startsWith("CG-")) {
            sql = "DELETE FROM carga WHERE codigo =?";
        } else {
            throw new IllegalArgumentException("Codigo de envio no valido");
        }
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, codigo);
            if (ps.executeUpdate() != 1) {
                throw new SQLException("No se pudo eliminar el subtipo");
            }
        }
    }

    private void eliminarEnvio(Connection conexion, String codigo) throws SQLException {
        String sql = "DELETE FROM envio WHERE codigo =?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, codigo);

            if (ps.executeUpdate() != 1) {
                throw new SQLException("No se pudo eliminar el envio");
            }
        }
    }

}
