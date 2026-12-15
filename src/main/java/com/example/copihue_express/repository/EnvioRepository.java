package com.example.copihue_express.repository;

import com.example.copihue_express.dao.EnvioDAO;
import com.example.copihue_express.dao.RemitenteDAO;
import com.example.copihue_express.model.*;

import java.sql.SQLException;
import java.util.List;
import java.util.ArrayList;

public class EnvioRepository {

    private final EnvioDAO envioDAO;
    private final RemitenteDAO remitenteDAO;

    public EnvioRepository(EnvioDAO envioDAO, RemitenteDAO remitenteDAO) {
        this.envioDAO = envioDAO;
        this.remitenteDAO = remitenteDAO;
    }

    public List<Envio> listar() throws SQLException {
        return envioDAO.listar();
    }

    public Envio buscarPorCodigo(String codigo) throws SQLException {
        return envioDAO.buscarPorCodigo(codigo);
    }

    public Remitente buscarRemitente(String rut) throws SQLException {
        return remitenteDAO.buscarPorRut(rut);
    }

    public void crear(Envio envio) throws SQLException {
        if (envioDAO.buscarPorCodigo(envio.getCodigo()) != null) {
            throw new IllegalArgumentException("El codigo de envio ya existe");
        }

        List<Envio> envios = envioDAO.listar();

        validarLimiteRemitente(envio, envios);
        validarCapacidad(envio, envios);

        Remitente remitente = envio.getRemitente();

        if (remitenteDAO.buscarPorRut(remitente.getRut()) == null) {
            remitenteDAO.crear(remitente);
        }

        envioDAO.crear(envio);
    }

    private void validarLimiteRemitente(Envio nuevo, List<Envio> envios) {
        int cantidad = 0;

        for (Envio envio : envios) {
            if (envio.getRemitente().getRut().equals(nuevo.getRemitente().getRut())) {
                cantidad++;
            }
        }

        if (cantidad >= 5) {
            throw new IllegalArgumentException(
                    "El remitente ya tiene el maximo de 5 envios"
            );
        }
    }

    private void validarCapacidad(Envio nuevo, List<Envio> envios) {
        int sobres = 0;
        int paquetes = 0;
        int cargas = 0;

        for (Envio envio : envios) {
            if (!envio.getEstado().equals("Entregado")) {
                if (envio instanceof Sobre) {
                    sobres++;
                } else if (envio instanceof Paquete) {
                    paquetes++;
                } else if (envio instanceof Carga) {
                    cargas++;
                }
            }
        }

        if (nuevo instanceof Sobre && sobres >= 10) {
            throw new IllegalArgumentException("Capacidad maxima de sobres alcanzada");
        }

        if (nuevo instanceof Paquete && paquetes >= 6) {
            throw new IllegalArgumentException("Capacidad maxima de paquetes alcanzada");
        }

        if (nuevo instanceof Carga && cargas >= 3) {
            throw new IllegalArgumentException("Capacidad maxima de cargas alcanzada");
        }
    }

    public void actualizar(Envio envio) throws SQLException {
        Envio original = envioDAO.buscarPorCodigo(envio.getCodigo());

        if (original == null) {
            throw new IllegalArgumentException("El envio no existe");
        }

        if (original.getEstado().equals("Entregado")) {
            throw new IllegalArgumentException("No se puede modificar un envio entregado");
        }

        if (!original.getClass().equals(envio.getClass())) {
            throw new IllegalArgumentException("No se puede cambiar el tipo de envio");
        }

        if (!original.getRemitente().getRut().equals(envio.getRemitente().getRut())) {
            throw new IllegalArgumentException("No se puede cambiar el remitente");
        }

        validarCambioEstado(original, envio);

        envioDAO.actualizar(envio);
    }

    public void eliminar(String codigo) throws SQLException {
        Envio envio = envioDAO.buscarPorCodigo(codigo);

        if (envio == null) {
            throw new IllegalArgumentException("El envio no existe");
        }

        if (envio.getEstado().equals("Entregado")) {
            throw new IllegalArgumentException("No se puede eliminar un envio entregado");
        }

        envioDAO.eliminar(codigo);
    }

    private void validarCambioEstado(Envio original, Envio modificado) {
        String estadoActual = original.getEstado();
        String estadoNuevo = modificado.getEstado();

        if (estadoActual.equals(estadoNuevo)) {
            return;
        }

        if (estadoActual.equals("Admitido") && estadoNuevo.equals("En bodega")) {
            return;
        }

        if (estadoActual.equals("En bodega") && estadoNuevo.equals("En ruta")) {
            return;
        }

        if (estadoActual.equals("En ruta") && estadoNuevo.equals("Entregado")) {
            return;
        }

        throw new IllegalArgumentException("Cambio de estado no permitido");
    }

    public int calcularCostoFinal(Envio envio, List<Envio> envios) {
        int cantidad = 0;

        for (Envio registrado : envios) {
            if (registrado.getRemitente().getRut().equals(envio.getRemitente().getRut())) {
                cantidad++;
            }
        }

        if (cantidad >= 3) {
            return (int) Math.round(envio.calcularCosto() * 0.90);
        }

        return envio.calcularCosto();
    }

    public int calcularCostoTotal(List<Envio> envios) {
        int total = 0;

        for (Envio envio : envios) {
            total += calcularCostoFinal(envio, envios);
        }

        return total;
    }

    public int calcularPesoTotal(List<Envio> envios) {
        int pesoTotal = 0;

        for (Envio envio : envios) {
            if (!envio.getEstado().equals("Entregado")) {
                if (envio instanceof Pesable pesable) {
                    pesoTotal += pesable.getPeso();
                }
            }
        }

        return pesoTotal;
    }

    public int contarEnvios(List<Envio> envios) {
        return envios.size();
    }

    public List<Envio> filtrar(List<Envio> envios, String busqueda, String tipo) {
        List<Envio> resultados = new ArrayList<>();

        busqueda = busqueda.trim().toLowerCase();

        for (Envio envio : envios) {

            boolean coincideBusqueda =
                    envio.getCodigo().toLowerCase().contains(busqueda)
                            || envio.getRemitente().getRut().toLowerCase().contains(busqueda)
                            || envio.getRemitente().getNombre().toLowerCase().contains(busqueda);

            boolean coincideTipo =
                    tipo.equals("Todos")
                            || (tipo.equals("Sobre") && envio instanceof Sobre)
                            || (tipo.equals("Paquete") && envio instanceof Paquete)
                            || (tipo.equals("Carga") && envio instanceof Carga);

            if (coincideBusqueda && coincideTipo) {
                resultados.add(envio);
            }
        }

        return resultados;
    }
}