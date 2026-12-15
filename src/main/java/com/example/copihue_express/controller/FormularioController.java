package com.example.copihue_express.controller;

import com.example.copihue_express.model.*;
import com.example.copihue_express.repository.EnvioRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.sql.SQLException;

public class FormularioController {

    @FXML
    private TextField txtRut, txtNombre, txtTelefono;

    @FXML
    private TextField txtCodigo, txtDescripcion, txtDestinatario, txtCiudad;

    @FXML
    private TextField txtHojas, txtPesoPaquete, txtPesoCarga, txtBultos;

    @FXML
    private ComboBox<String> comboTipo, comboZona, comboEstado;

    @FXML
    private ComboBox<String> comboServicio, comboTamano;

    @FXML
    private VBox panelSobre, panelPaquete, panelCarga;

    @FXML
    private Label lblTitulo, lblMensaje;

    @FXML
    private Button btnGuardar, btnCancelar, btnBuscarRemitente;

    private EnvioRepository repository;
    private Envio envioOriginal;
    private boolean guardado = false;

    @FXML
    public void initialize() {
        comboTipo.getItems().addAll("Sobre", "Paquete", "Carga");
        comboZona.getItems().addAll("Local", "Regional", "Nacional");
        comboEstado.getItems().addAll("Admitido");
        comboServicio.getItems().addAll("Normal", "Certificado");
        comboTamano.getItems().addAll("Pequeño", "Mediano", "Grande");

        comboTipo.getSelectionModel().selectFirst();
        comboZona.getSelectionModel().selectFirst();
        comboEstado.getSelectionModel().selectFirst();
        comboServicio.getSelectionModel().selectFirst();
        comboTamano.getSelectionModel().selectFirst();

        comboEstado.setDisable(true);

        handleTipo();
    }

    public void setRepository(EnvioRepository repository) {
        this.repository = repository;
    }

    public void cargarEnvio(Envio envio) {
        this.envioOriginal = envio;

        lblTitulo.setText("Editar envio");

        txtRut.setText(envio.getRemitente().getRut());
        txtNombre.setText(envio.getRemitente().getNombre());
        txtTelefono.setText(envio.getRemitente().getTelefono());

        txtCodigo.setText(envio.getCodigo());
        txtDescripcion.setText(envio.getDescripcion());
        txtDestinatario.setText(envio.getDestinatario());
        txtCiudad.setText(envio.getCiudadDestino());

        comboZona.setValue(envio.getZona());
        comboTipo.setValue(envio.getClass().getSimpleName());

        if (envio instanceof Sobre sobre) {
            txtHojas.setText(String.valueOf(sobre.getCantidadHojas()));
            comboServicio.setValue(sobre.getServicio());

        } else if (envio instanceof Paquete paquete) {
            txtPesoPaquete.setText(String.valueOf(paquete.getPeso()));
            comboTamano.setValue(paquete.getTamano());

        } else if (envio instanceof Carga carga) {
            txtPesoCarga.setText(String.valueOf(carga.getPeso()));
            txtBultos.setText(String.valueOf(carga.getCantidadBultos()));
        }

        txtCodigo.setDisable(true);
        comboTipo.setDisable(true);

        txtRut.setDisable(true);
        txtNombre.setDisable(true);
        txtTelefono.setDisable(true);
        btnBuscarRemitente.setDisable(true);

        configurarEstados(envio.getEstado());
        handleTipo();
    }

    private void configurarEstados(String estado) {
        comboEstado.getItems().clear();
        comboEstado.getItems().add(estado);

        switch (estado) {
            case "Admitido":
                comboEstado.getItems().add("En bodega");
                break;

            case "En bodega":
                comboEstado.getItems().add("En ruta");
                break;

            case "En ruta":
                comboEstado.getItems().add("Entregado");
                break;
        }

        comboEstado.setValue(estado);
        comboEstado.setDisable(estado.equals("Entregado"));
    }

    public boolean isGuardado() {
        return guardado;
    }

    @FXML
    private void handleTipo() {
        String tipo = comboTipo.getValue();

        panelSobre.setVisible("Sobre".equals(tipo));
        panelSobre.setManaged("Sobre".equals(tipo));

        panelPaquete.setVisible("Paquete".equals(tipo));
        panelPaquete.setManaged("Paquete".equals(tipo));

        panelCarga.setVisible("Carga".equals(tipo));
        panelCarga.setManaged("Carga".equals(tipo));
    }

    @FXML
    private void handleBuscarRemitente() {
        try {
            String rut = txtRut.getText().trim().toUpperCase();

            Remitente remitente = repository.buscarRemitente(rut);

            if (remitente != null) {
                txtNombre.setText(remitente.getNombre());
                txtTelefono.setText(remitente.getTelefono());

                lblMensaje.setText("Remitente encontrado");
            } else {
                txtNombre.clear();
                txtTelefono.clear();

                lblMensaje.setText("Remitente nuevo. Complete sus datos.");
            }

        } catch (SQLException e) {
            lblMensaje.setText("Error: " + e.getMessage());
        }
    }

    @FXML
    private void handleGuardar() {
        try {
            Envio envio = construirEnvio();

            if (envioOriginal == null) {
                repository.crear(envio);
            } else {
                repository.actualizar(envio);
            }

            guardado = true;
            btnGuardar.getScene().getWindow().hide();

        } catch (NumberFormatException e) {
            lblMensaje.setText("Ingrese valores numericos enteros validos");

        } catch (IllegalArgumentException e) {
            lblMensaje.setText(e.getMessage());

        } catch (SQLException e) {
            lblMensaje.setText("Error de base de datos: " + e.getMessage());
        }
    }

    private Envio construirEnvio() throws SQLException {
        String rut = txtRut.getText().trim().toUpperCase();
        String codigo = txtCodigo.getText().trim().toUpperCase();
        String descripcion = txtDescripcion.getText().trim();
        String destinatario = txtDestinatario.getText().trim();
        String ciudad = txtCiudad.getText().trim();
        String zona = comboZona.getValue();

        Remitente remitente;

        if (envioOriginal != null) {
            remitente = envioOriginal.getRemitente();
        } else {
            remitente = repository.buscarRemitente(rut);

            if (remitente == null) {
                remitente = new Remitente(
                        rut,
                        txtNombre.getText().trim(),
                        txtTelefono.getText().trim()
                );
            }
        }

        Envio envio;

        switch (comboTipo.getValue()) {
            case "Sobre":
                envio = new Sobre(
                        codigo, descripcion, destinatario, ciudad,
                        zona, remitente,
                        Integer.parseInt(txtHojas.getText().trim()),
                        comboServicio.getValue()
                );
                break;

            case "Paquete":
                envio = new Paquete(
                        codigo, descripcion, destinatario, ciudad,
                        zona, remitente,
                        Integer.parseInt(txtPesoPaquete.getText().trim()),
                        comboTamano.getValue()
                );
                break;

            case "Carga":
                envio = new Carga(
                        codigo, descripcion, destinatario, ciudad,
                        zona, remitente,
                        Integer.parseInt(txtPesoCarga.getText().trim()),
                        Integer.parseInt(txtBultos.getText().trim())
                );
                break;

            default:
                throw new IllegalArgumentException("Seleccione un tipo de envio");
        }

        if (envioOriginal != null) {
            String estado = comboEstado.getValue();

            if (estado.equals("En bodega")
                    || estado.equals("En ruta")
                    || estado.equals("Entregado")) {
                envio.setEstado("En bodega");
            }

            if (estado.equals("En ruta")
                    || estado.equals("Entregado")) {
                envio.setEstado("En ruta");
            }

            if (estado.equals("Entregado")) {
                envio.setEstado("Entregado");
            }
        }

        return envio;
    }

    @FXML
    private void handleCancelar() {
        btnCancelar.getScene().getWindow().hide();
    }
}