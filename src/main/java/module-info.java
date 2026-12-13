module com.example.copihue_express {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.copihue_express to javafx.fxml;
    exports com.example.copihue_express;
}