module com.example.copihue_express {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens com.example.copihue_express to javafx.fxml;
    exports com.example.copihue_express;
    exports com.example.copihue_express.controller;
    opens com.example.copihue_express.controller to javafx.fxml;
}