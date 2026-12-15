package com.example.copihue_express.controller;

import com.example.copihue_express.model.Envio;
import com.example.copihue_express.repository.EnvioRepository;
import com.example.copihue_express.dao.EnvioDAOImpl;
import com.example.copihue_express.dao.RemitenteDAOImpl;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class HelloController {

    @FXML
    private TextField txtBuscar;

    @FXML
    private ComboBox<String> comboFiltro;

    @FXML
    private TableView<Envio> tableEnvios;

    @FXML
    private TableColumn<Envio, String> columnCodigo;

    @FXML
    private TableColumn<Envio, String> columnTipo;

    @FXML
    private TableColumn<Envio, String> columnRemitente;

    @FXML
    private TableColumn<Envio, String> columnZona;

    @FXML
    private TableColumn<Envio, String> columnEstado;

    @FXML
    private TableColumn<Envio, String> columnCosto;

    @FXML
    private Label lblCantidad;

    @FXML
    private Label lblCostoTotal;

    @FXML
    private Label lblPesoTotal;

    @FXML
    private Label lblMensaje;

    @FXML
    private Button btnRegistrar;

    @FXML
    private Button btnEditar;

    @FXML
    private Button btnEliminar;

    @FXML
    private Button btnSalir;

    private final EnvioRepository repository =
            new EnvioRepository(new EnvioDAOImpl(), new RemitenteDAOImpl());

    private final ObservableList<Envio> coleccion =
            FXCollections.observableArrayList();

    private List<Envio> envios = new ArrayList<>();

    @FXML
    public void initialize() {

        comboFiltro.getItems().addAll("Todos", "Sobre", "Paquete", "Carga");
        comboFiltro.getSelectionModel().selectFirst();

        columnCodigo.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getCodigo()));

        columnTipo.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getClass().getSimpleName()));

        columnRemitente.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getRemitente().getNombre()));

        columnZona.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getZona()));

        columnEstado.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getEstado()));

        columnCosto.setCellValueFactory(data ->
                new SimpleStringProperty("$" +
                        repository.calcularCostoFinal(data.getValue(), envios)));

        tableEnvios.setItems(coleccion);

        txtBuscar.textProperty().addListener(
                (observable, anterior, nuevo) -> aplicarFiltros());

        comboFiltro.valueProperty().addListener(
                (observable, anterior, nuevo) -> aplicarFiltros());

        cargarEnvios();
    }

    private void cargarEnvios() {
        try {
            envios = repository.listar();

            aplicarFiltros();
            actualizarIndicadores();

        } catch (SQLException e) {
            lblMensaje.setText("Error al cargar los envios: " + e.getMessage());
        }
    }

    private void aplicarFiltros() {
        coleccion.setAll(repository.filtrar(
                envios,
                txtBuscar.getText(),
                comboFiltro.getValue()
        ));

        tableEnvios.refresh();
    }

    private void actualizarIndicadores() {
        lblCantidad.setText(String.valueOf(
                repository.contarEnvios(envios)));

        lblCostoTotal.setText("$" +
                repository.calcularCostoTotal(envios));

        lblPesoTotal.setText(
                repository.calcularPesoTotal(envios) + " kg");
    }

    @FXML
    private void handleLimpiarFiltros() {
        txtBuscar.clear();
        comboFiltro.getSelectionModel().selectFirst();
        tableEnvios.getSelectionModel().clearSelection();
    }

    @FXML
    private void handleRegistrar() {
    }

    @FXML
    private void handleEditar() {
    }

    @FXML
    private void handleEliminar() {
    }

    @FXML
    private void handleSalir() {
        btnSalir.getScene().getWindow().hide();
    }
}