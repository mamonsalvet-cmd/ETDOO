package com.example.copihue_express.controller;

import com.example.copihue_express.EnvioApplication;
import com.example.copihue_express.model.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

public class EnvioController {

    @FXML
    private Label lblTotalEnvios;
    @FXML private Label lblSumaCostos;
    @FXML private Label lblPesoNoEntregados;

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;

    @FXML private TableView<Envio> tableviewEnvios;
    @FXML private TableColumn<Envio, String> columnCodigo;
    @FXML private TableColumn<Envio, String> columnTipo;
    @FXML private TableColumn<Envio, String> columnRemitente;
    @FXML private TableColumn<Envio, String> columnZona;
    @FXML private TableColumn<Envio, String> columnEstado;
    @FXML private TableColumn<Envio, String> columnCosto;

    private ObservableList<Envio> coleccion;
    private FilteredList<Envio> listaFiltrada;

    @FXML
    public void initialize() {
        this.coleccion = FXCollections.observableArrayList();
        try {
            this.coleccion.addAll(Envio.listar());
            recalcularDescuentosFrecuentes();
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Carga de envíos",
                    "Imposible cargar los envíos desde MySQL.\n" + e.getMessage());
        }

        this.columnCodigo.setCellValueFactory(new PropertyValueFactory<>("codigoSeguimiento"));
        this.columnTipo.setCellValueFactory(new PropertyValueFactory<>("tipoNombre"));
        this.columnZona.setCellValueFactory(new PropertyValueFactory<>("zonaDestino"));
        this.columnEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        this.columnRemitente.setCellValueFactory(cellData -> {
            Remitente r = cellData.getValue().getRemitente();
            return new SimpleStringProperty(r.getNombreCompleto() + " (" + r.getRut() + ")");
        });

        this.columnCosto.setCellValueFactory(cellData -> {
            int costo = cellData.getValue().calcularCosto();
            return new SimpleStringProperty(formatearPesos(costo));
        });


        this.tableviewEnvios.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Envio item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("fila-admitido", "fila-bodega", "fila-ruta", "fila-entregado");
                if (item != null && !empty) {
                    switch (item.getEstado()) {
                        case Envio.ESTADO_ADMITIDO -> getStyleClass().add("fila-admitido");
                        case Envio.ESTADO_EN_BODEGA -> getStyleClass().add("fila-bodega");
                        case Envio.ESTADO_EN_RUTA -> getStyleClass().add("fila-ruta");
                        case Envio.ESTADO_ENTREGADO -> getStyleClass().add("fila-entregado");
                    }
                }
            }
        });


        this.cmbFiltroTipo.setItems(FXCollections.observableArrayList("Todos", "Sobre", "Paquete", "Carga"));
        this.cmbFiltroTipo.setValue("Todos");

        this.listaFiltrada = new FilteredList<>(this.coleccion, p -> true);
        this.txtBuscar.textProperty().addListener((obs, oldV, newV) -> aplicarFiltros());
        this.cmbFiltroTipo.valueProperty().addListener((obs, oldV, newV) -> aplicarFiltros());

        SortedList<Envio> listaOrdenada = new SortedList<>(this.listaFiltrada);
        listaOrdenada.comparatorProperty().bind(this.tableviewEnvios.comparatorProperty());
        this.tableviewEnvios.setItems(listaOrdenada);

        actualizarIndicadores();
    }

    private void aplicarFiltros() {
        String texto = this.txtBuscar.getText() == null ? "" : this.txtBuscar.getText().trim().toLowerCase();
        String tipo = this.cmbFiltroTipo.getValue();

        this.listaFiltrada.setPredicate(envio -> {
            boolean coincideTipo = "Todos".equals(tipo) || envio.getTipoNombre().equalsIgnoreCase(tipo);
            if (!coincideTipo) return false;
            if (texto.isEmpty()) return true;

            return envio.getCodigoSeguimiento().toLowerCase().contains(texto)
                    || envio.getRemitente().getRut().toLowerCase().contains(texto)
                    || envio.getRemitente().getNombreCompleto().toLowerCase().contains(texto);
        });
    }

    @FXML
    void handleNuevo(ActionEvent event) {
        abrirFormulario(null);
    }

    @FXML
    void handleEditar(ActionEvent event) {
        Envio seleccionado = this.tableviewEnvios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Editar envío",
                    "Primero selecciona un envío de la tabla.");
            return;
        }

        if (Envio.ESTADO_ENTREGADO.equals(seleccionado.getEstado())) {
            mostrarAlerta(Alert.AlertType.WARNING, "Edición no permitida (RN1)",
                    "Un envío en estado Entregado no puede editarse.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    void handleEliminar(ActionEvent event) {
        Envio seleccionado = this.tableviewEnvios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Eliminar envío",
                    "Primero selecciona un envío de la tabla.");
            return;
        }

        if (Envio.ESTADO_ENTREGADO.equals(seleccionado.getEstado())) {
            mostrarAlerta(Alert.AlertType.WARNING, "Eliminación no permitida (RN1)",
                    "Un envío en estado Entregado no puede eliminarse.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Seguro que deseas eliminar este envío?");
        confirmacion.setContentText("Código: " + seleccionado.getCodigoSeguimiento()
                + "\nRemitente: " + seleccionado.getRemitente().getNombreCompleto()
                + "\nEsta acción no se puede deshacer.");

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                seleccionado.eliminar();
                this.coleccion.remove(seleccionado);
                recalcularDescuentosFrecuentes();
                actualizarIndicadores();
                this.tableviewEnvios.refresh();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Eliminado",
                        "El envío se eliminó correctamente.");
            } catch (SQLException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Eliminación de envíos",
                        "Imposible eliminar.\n" + e.getMessage());
            }
        }
    }

    @FXML
    void handleLimpiarFiltros(ActionEvent event) {
        this.txtBuscar.clear();
        this.cmbFiltroTipo.setValue("Todos");
    }

    private void abrirFormulario(Envio editable) {
        try {
            FXMLLoader loader = new FXMLLoader(EnvioApplication.class.getResource("formulario-view.fxml"));
            Scene scene = new Scene(loader.load());
            scene.getStylesheets().add(EnvioApplication.class.getResource("estilos.css").toExternalForm());

            FormularioEnvioController ctrl = loader.getController();
            ctrl.inicializar(this.coleccion, editable, () -> {
                recalcularDescuentosFrecuentes();
                actualizarIndicadores();
                this.tableviewEnvios.refresh();
            });

            Stage stage = new Stage();
            stage.setTitle(editable == null ? "Registrar nuevo envío" : "Editar envío " + editable.getCodigoSeguimiento());
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(this.tableviewEnvios.getScene().getWindow());
            stage.setScene(scene);
            stage.setResizable(false);
            stage.showAndWait();
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de interfaz",
                    "No se pudo abrir el formulario.\n" + e.getMessage());
        }
    }


    public void recalcularDescuentosFrecuentes() {
        for (Envio e : this.coleccion) {
            long cantidadPorRemitente = this.coleccion.stream()
                    .filter(x -> x.getRemitente().equals(e.getRemitente()))
                    .count();
            e.setDescuentoFrecuente(cantidadPorRemitente >= 3);
        }
    }


    public void actualizarIndicadores() {
        int totalEnvios = this.coleccion.size();
        int sumaCostos = 0;
        int pesoNoEntregados = 0;

        for (Envio e : this.coleccion) {
            sumaCostos += e.calcularCosto();
            if (!Envio.ESTADO_ENTREGADO.equals(e.getEstado()) && e instanceof Pesable p) {
                pesoNoEntregados += p.getPesoKilos();
            }
        }

        this.lblTotalEnvios.setText(String.valueOf(totalEnvios));
        this.lblSumaCostos.setText(formatearPesos(sumaCostos));
        this.lblPesoNoEntregados.setText(pesoNoEntregados + " kg");
    }

    private String formatearPesos(int monto) {
        return "$" + String.format("%,d", monto).replace(',', '.');
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
