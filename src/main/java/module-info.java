module com.example.copihue_express {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.example.copihue_express to javafx.fxml;
    exports com.example.copihue_express;

    opens com.example.copihue_express.controller to javafx.fxml;
    exports com.example.copihue_express.controller;

    opens com.example.copihue_express.model to javafx.base;
    opens com.example.copihue_express.dao to javafx.base;

    exports com.example.copihue_express.config;
    exports com.example.copihue_express.model;
    exports com.example.copihue_express.dao;
    exports com.example.copihue_express.ui;
}