package com.example.copihue_express;

import com.example.copihue_express.controller.HelloController;
import com.example.copihue_express.dao.EnvioDAO;
import com.example.copihue_express.dao.EnvioDAOImpl;
import com.example.copihue_express.dao.RemitenteDAO;
import com.example.copihue_express.dao.RemitenteDAOImpl;
import com.example.copihue_express.repository.EnvioRepository;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {

    @Override
    public void start(Stage stage) throws IOException {

        EnvioDAO envioDAO = new EnvioDAOImpl();
        RemitenteDAO remitenteDAO = new RemitenteDAOImpl();

        EnvioRepository repository =
                new EnvioRepository(envioDAO, remitenteDAO);

        FXMLLoader fxmlLoader = new FXMLLoader(
                HelloApplication.class.getResource("hello-view.fxml"));

        Scene scene = new Scene(fxmlLoader.load(), 1050, 650);

        HelloController controller = fxmlLoader.getController();
        controller.setRepository(repository);

        stage.setTitle("Encomiendas Copihue Express");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}