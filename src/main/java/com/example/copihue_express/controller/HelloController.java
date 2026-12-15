package com.example.copihue_express.controller;

import com.example.copihue_express.model.Envio;
import com.example.copihue_express.repository.EnvioRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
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

    private EnvioRepository repository;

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
        configurarColoresFilas();
    }

    public void setRepository(EnvioRepository repository) {
        this.repository = repository;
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
        if (repository == null) {
            return;
        }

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
        abrirFormulario();
    }

    @FXML
    private void handleEditar() {
        Envio seleccionado = tableEnvios.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            lblMensaje.setText("Seleccione un envio para editar");
            return;
        }

        if (seleccionado.getEstado().equals("Entregado")) {
            lblMensaje.setText("No se puede editar un envio entregado");
            return;
        }

        abrirFormulario(seleccionado);
    }

    @FXML
    private void handleEliminar() {
        Envio seleccionado = tableEnvios.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            lblMensaje.setText("Seleccione un envio para eliminar");
            return;
        }

        if (seleccionado.getEstado().equals("Entregado")) {
            lblMensaje.setText("No se puede eliminar un envio entregado");
            return;
        }

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Eliminar envio");
        alerta.setHeaderText("Confirmar eliminacion");
        alerta.setContentText(
                "Desea eliminar el envio " + seleccionado.getCodigo() + "?");

        if (alerta.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                repository.eliminar(seleccionado.getCodigo());

                lblMensaje.setText("Envio eliminado correctamente");
                cargarEnvios();

            } catch (SQLException | IllegalArgumentException e) {
                lblMensaje.setText("Error: " + e.getMessage());
            }
        }
    }
    private void abrirFormulario() {
        abrirFormulario(null);
    }

    private void abrirFormulario(Envio envio) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/com/example/copihue_express/formulario.fxml"
                    )
            );

            Scene scene = new Scene(loader.load());

            FormularioController controller = loader.getController();
            controller.setRepository(repository);

            if (envio != null) {
                controller.cargarEnvio(envio);
            }

            Stage stage = new Stage();

            stage.setTitle(envio == null ? "Registrar envio" : "Editar envio");
            stage.setScene(scene);
            stage.initModality(Modality.WINDOW_MODAL);
            stage.initOwner(tableEnvios.getScene().getWindow());

            stage.showAndWait();

            if (controller.isGuardado()) {
                if (envio == null) {
                    lblMensaje.setText("Envio registrado correctamente");
                } else {
                    lblMensaje.setText("Envio actualizado correctamente");
                }

                cargarEnvios();
            }

        } catch (IOException | RuntimeException e) {
            e.printStackTrace();

            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle("Error");
            alerta.setHeaderText("No se pudo abrir el formulario");
            alerta.setContentText(e.getMessage());
            alerta.showAndWait();
        }
    }

    private void configurarColoresFilas() {
        tableEnvios.setRowFactory(tabla -> new TableRow<Envio>() {

            @Override
            protected void updateItem(Envio envio, boolean empty) {
                super.updateItem(envio, empty);

                getStyleClass().removeAll(
                        "estado-admitido",
                        "estado-bodega",
                        "estado-ruta",
                        "estado-entregado"
                );

                if (!empty && envio != null) {
                    switch (envio.getEstado()) {
                        case "Admitido":
                            getStyleClass().add("estado-admitido");
                            break;

                        case "En bodega":
                            getStyleClass().add("estado-bodega");
                            break;

                        case "En ruta":
                            getStyleClass().add("estado-ruta");
                            break;

                        case "Entregado":
                            getStyleClass().add("estado-entregado");
                            break;
                    }
                }
            }
        });
    }

    @FXML
    private void handleSalir() {
        btnSalir.getScene().getWindow().hide();
    }
}