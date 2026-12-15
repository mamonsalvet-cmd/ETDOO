package com.example.copihue_express.controller;
import com.example.copihue_express.model.*;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.List;

public class FormularioEnvioController {

    @FXML
    private Label lblTitulo;

    @FXML private RadioButton rbRemitenteExistente;
    @FXML private RadioButton rbRemitenteNuevo;
    @FXML private ToggleGroup grupoRemitente;
    @FXML private ComboBox<Remitente> cmbRemitente;
    @FXML private VBox boxNuevoRemitente;
    @FXML private TextField txtRutRemitente;
    @FXML private TextField txtNombreRemitente;
    @FXML private TextField txtTelefonoRemitente;

    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cmbEstado;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtDestinatario;
    @FXML private TextField txtCiudad;
    @FXML private ComboBox<String> cmbZona;

    /* RF6: Contenedores propios por tipo */
    @FXML private VBox boxSobre;
    @FXML private TextField txtHojas;
    @FXML private ComboBox<String> cmbServicio;

    @FXML private VBox boxPaquete;
    @FXML private TextField txtPesoPaquete;
    @FXML private ComboBox<String> cmbTamano;

    @FXML private VBox boxCarga;
    @FXML private TextField txtPesoCarga;
    @FXML private TextField txtBultos;

    @FXML private Button btnGuardar;

    private ObservableList<Envio> coleccion;
    private Envio editable;
    private Runnable onExito;

    @FXML
    public void initialize() {
        this.cmbTipo.setItems(FXCollections.observableArrayList("Sobre", "Paquete", "Carga"));
        this.cmbZona.setItems(FXCollections.observableArrayList(
                Envio.ZONA_LOCAL, Envio.ZONA_REGIONAL, Envio.ZONA_NACIONAL));
        this.cmbServicio.setItems(FXCollections.observableArrayList(
                Sobre.SERVICIO_NORMAL, Sobre.SERVICIO_CERTIFICADO));
        this.cmbTamano.setItems(FXCollections.observableArrayList(
                Paquete.TAMANO_PEQUENO, Paquete.TAMANO_MEDIANO, Paquete.TAMANO_GRANDE));

        this.grupoRemitente.selectedToggleProperty().addListener((obs, oldV, newV) -> actualizarModoRemitente());
        this.cmbTipo.valueProperty().addListener((obs, oldV, newV) -> actualizarCamposPorTipo(newV));

        this.cmbTipo.setValue("Sobre");
        actualizarModoRemitente();
    }

    public void inicializar(ObservableList<Envio> coleccion, Envio editable, Runnable onExito) {
        this.coleccion = coleccion;
        this.editable = editable;
        this.onExito = onExito;

        cargarRemitentes();

        if (this.editable == null) {
            /* MODO REGISTRO (RF1 + C6) */
            this.lblTitulo.setText("Registrar Nuevo Envío");
            this.cmbEstado.setItems(FXCollections.observableArrayList(Envio.ESTADO_ADMITIDO));
            this.cmbEstado.setValue(Envio.ESTADO_ADMITIDO);
            this.cmbEstado.setDisable(true);
            this.btnGuardar.setText("Registrar");
        } else {
            this.lblTitulo.setText("Editar Envío");
            this.btnGuardar.setText("Guardar");

            this.cmbTipo.setValue(this.editable.getTipoNombre());
            this.cmbTipo.setDisable(true);

            this.txtCodigo.setText(this.editable.getCodigoSeguimiento());
            this.txtCodigo.setEditable(false);

            this.rbRemitenteExistente.setSelected(true);
            this.rbRemitenteExistente.setDisable(true);
            this.rbRemitenteNuevo.setDisable(true);
            this.cmbRemitente.setValue(this.editable.getRemitente());
            this.cmbRemitente.setDisable(true);

            this.cmbEstado.setItems(FXCollections.observableArrayList(
                    this.editable.estadosPermitidosEdicion()));
            this.cmbEstado.setValue(this.editable.getEstado());
            this.cmbEstado.setDisable(false);

            this.txtDescripcion.setText(this.editable.getDescripcion());
            this.txtDestinatario.setText(this.editable.getNombreDestinatario());
            this.txtCiudad.setText(this.editable.getCiudadDestino());
            this.cmbZona.setValue(this.editable.getZonaDestino());

            if (this.editable instanceof Sobre sobre) {
                this.txtHojas.setText(String.valueOf(sobre.getCantidadHojas()));
                this.cmbServicio.setValue(sobre.getTipoServicio());
            } else if (this.editable instanceof Paquete paquete) {
                this.txtPesoPaquete.setText(String.valueOf(paquete.getPesoKilos()));
                this.cmbTamano.setValue(paquete.getTamano());
            } else if (this.editable instanceof Carga carga) {
                this.txtPesoCarga.setText(String.valueOf(carga.getPesoKilos()));
                this.txtBultos.setText(String.valueOf(carga.getCantidadBultos()));
            }
        }
    }

    private void cargarRemitentes() {
        try {
            List<Remitente> lista = Remitente.listar();
            this.cmbRemitente.setItems(FXCollections.observableArrayList(lista));
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Remitentes",
                    "No se pudieron cargar los remitentes.\n" + e.getMessage());
        }
    }

    private void actualizarModoRemitente() {
        boolean existente = this.rbRemitenteExistente.isSelected();
        this.cmbRemitente.setDisable(!existente);
        this.boxNuevoRemitente.setDisable(existente);
    }

    private void actualizarCamposPorTipo(String tipo) {
        this.boxSobre.setDisable(!"Sobre".equals(tipo));
        this.boxPaquete.setDisable(!"Paquete".equals(tipo));
        this.boxCarga.setDisable(!"Carga".equals(tipo));
    }

    @FXML
    void handleGuardar(ActionEvent event) {
        try {
            boolean esRemitenteNuevo = this.editable == null && this.rbRemitenteNuevo.isSelected();
            Remitente remitente = construirOObtenerRemitente();
            Envio envio = construirEnvio(remitente);

            if (this.editable == null) {
                if (this.coleccion.contains(envio)) {
                    mostrarAlerta(Alert.AlertType.WARNING, "Código duplicado (C5)",
                            "Ya existe un envío con el código " + envio.getCodigoSeguimiento());
                    return;
                }

                long enviosRemitente = this.coleccion.stream()
                        .filter(x -> x.getRemitente().equals(remitente))
                        .count();
                if (enviosRemitente >= 5) {
                    mostrarAlerta(Alert.AlertType.WARNING, "Límite por remitente (RN2)",
                            "El remitente " + remitente.getNombreCompleto() + " ya alcanzó el máximo de 5 envíos.");
                    return;
                }

                validarCapacidadBodega(envio.getTipoNombre());

                // Todo validado: recién ahora guardamos en la base de datos
                if (esRemitenteNuevo) {
                    remitente.crear();
                }
                envio.crear();
                this.coleccion.add(envio);
                mostrarAlerta(Alert.AlertType.INFORMATION, "Copihue Express",
                        "Envío registrado exitosamente.");
            } else {
                envio.setEstado(this.cmbEstado.getValue());
                envio.actualizar();
                int indice = this.coleccion.indexOf(envio);
                this.coleccion.set(indice, envio);
                mostrarAlerta(Alert.AlertType.INFORMATION, "Copihue Express",
                        "Envío actualizado exitosamente.");
            }

            if (this.onExito != null) {
                this.onExito.run();
            }
            cerrar();

        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Datos inválidos",
                    "Los campos numéricos (hojas, peso o bultos) deben ser números enteros.");
        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Datos inválidos", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Base de datos",
                    "No se pudo guardar el envío.\n" + e.getMessage());
        }
    }

    private Remitente construirOObtenerRemitente() {
        if (this.editable != null) {
            return this.editable.getRemitente();
        }
        if (this.rbRemitenteExistente.isSelected()) {
            Remitente sel = this.cmbRemitente.getValue();
            if (sel == null) {
                throw new IllegalArgumentException("Debe seleccionar un remitente registrado.");
            }
            return sel;
        } else {
            Remitente nuevo = new Remitente(
                    this.txtRutRemitente.getText(),
                    this.txtNombreRemitente.getText(),
                    this.txtTelefonoRemitente.getText()
            );
            if (this.cmbRemitente.getItems().contains(nuevo)) {
                throw new IllegalArgumentException("Ya existe un remitente registrado con el RUT " + nuevo.getRut());
            }
            return nuevo;
        }
    }

    private Envio construirEnvio(Remitente remitente) {
        String tipo = this.cmbTipo.getValue();
        String codigo = this.txtCodigo.getText();
        String descripcion = this.txtDescripcion.getText();
        String destinatario = this.txtDestinatario.getText();
        String ciudad = this.txtCiudad.getText();
        String zona = this.cmbZona.getValue();

        if ("Sobre".equals(tipo)) {
            int hojas = Integer.parseInt(this.txtHojas.getText().trim());
            String servicio = this.cmbServicio.getValue();
            return new Sobre(codigo, descripcion, destinatario, ciudad, zona, remitente, hojas, servicio);
        } else if ("Paquete".equals(tipo)) {
            int peso = Integer.parseInt(this.txtPesoPaquete.getText().trim());
            String tamano = this.cmbTamano.getValue();
            return new Paquete(codigo, descripcion, destinatario, ciudad, zona, remitente, peso, tamano);
        } else {
            int peso = Integer.parseInt(this.txtPesoCarga.getText().trim());
            int bultos = Integer.parseInt(this.txtBultos.getText().trim());
            return new Carga(codigo, descripcion, destinatario, ciudad, zona, remitente, peso, bultos);
        }
    }

    private void validarCapacidadBodega(String tipoNombre) {
        long activos = this.coleccion.stream()
                .filter(e -> e.getTipoNombre().equals(tipoNombre)
                        && !Envio.ESTADO_ENTREGADO.equals(e.getEstado()))
                .count();
        int limite = switch (tipoNombre) {
            case "Sobre" -> 10;
            case "Paquete" -> 6;
            case "Carga" -> 3;
            default -> 0;
        };
        if (activos >= limite) {
            throw new IllegalArgumentException("Capacidad de bodega llena (RN3): máximo " + limite
                    + " envíos activos de tipo " + tipoNombre + " (sin contar entregados).");
        }
    }

    @FXML
    void handleCancelar(ActionEvent event) {
        cerrar();
    }

    private void cerrar() {
        Stage stage = (Stage) this.txtCodigo.getScene().getWindow();
        stage.close();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
