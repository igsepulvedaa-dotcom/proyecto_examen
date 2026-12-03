package cl.duoc.verdeurbano.controller;

import cl.duoc.verdeurbano.dao.SolicitudDAO;
import cl.duoc.verdeurbano.dao.SolicitudMySQLDAO;
import cl.duoc.verdeurbano.model.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.SQLException;
import java.time.LocalDate;

public class MainController {

    @FXML private TextField txtCodigo, txtCliente, txtDireccion, txtCantidad, txtFactor;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private DatePicker dpFecha;
    @FXML private ComboBox<String> cmbEstado;
    @FXML private Label lblValor, lblFactor, lblCantidad;
    @FXML private TableView<Solicitud> tblSolicitudes;
    @FXML private TableColumn<Solicitud, String> colCodigo, colTipo, colCliente, colFecha, colEstado, colValor;

    private final SolicitudDAO dao = new SolicitudMySQLDAO();

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList("PODA", "RIEGO"));
        cmbEstado.setItems(FXCollections.observableArrayList("PENDIENTE", "EN PROCESO", "FINALIZADA"));
        cmbEstado.setValue("PENDIENTE");
        dpFecha.setValue(LocalDate.now());

        cmbTipo.valueProperty().addListener((o, a, tipo) -> ajustarEtiquetas(tipo));

        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente()));
        colFecha.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFecha().toString()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colValor.setCellValueFactory(c -> new SimpleStringProperty(String.format("$%,.0f", c.getValue().calcularValor())));

        tblSolicitudes.getSelectionModel().selectedItemProperty().addListener((o, a, s) -> {
            if (s != null) lblValor.setText(String.format("$%,.0f", s.calcularValor()));
        });
        refrescarTabla();
    }

    @FXML
    private void onCalcular() {
        Solicitud s = construirSolicitud(false);
        if (s != null) lblValor.setText(String.format("$%,.0f", s.calcularValor()));
    }

    @FXML
    private void onGuardar() {
        Solicitud s = construirSolicitud(true);
        if (s == null) return;
        try {
            if (dao.existe(s.getCodigo())) {
                alerta(Alert.AlertType.WARNING, "El código " + s.getCodigo() + " ya existe.");
                return;
            }
            dao.insertar(s);
            lblValor.setText(String.format("$%,.0f", s.calcularValor()));
            refrescarTabla();
            limpiar();
            alerta(Alert.AlertType.INFORMATION, "Solicitud registrada.");
        } catch (SQLException e) {
            alerta(Alert.AlertType.ERROR, "Error de base de datos: " + e.getMessage());
        }
    }

    @FXML
    private void onCambiarEstado() {
        Solicitud sel = tblSolicitudes.getSelectionModel().getSelectedItem();
        if (sel == null || cmbEstado.getValue() == null) {
            alerta(Alert.AlertType.WARNING, "Selecciona una solicitud y un estado.");
            return;
        }
        try {
            dao.actualizarEstado(sel.getCodigo(), cmbEstado.getValue());
            refrescarTabla();
        } catch (SQLException e) {
            alerta(Alert.AlertType.ERROR, "Error de base de datos: " + e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        Solicitud sel = tblSolicitudes.getSelectionModel().getSelectedItem();
        if (sel == null) {
            alerta(Alert.AlertType.WARNING, "Selecciona una solicitud.");
            return;
        }
        Alert conf = new Alert(Alert.AlertType.CONFIRMATION, "¿Eliminar " + sel.getCodigo() + "?");
        if (conf.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;
        try {
            dao.eliminar(sel.getCodigo());
            refrescarTabla();
        } catch (SQLException e) {
            alerta(Alert.AlertType.ERROR, "Error de base de datos: " + e.getMessage());
        }
    }

    @FXML private void onLimpiar() { limpiar(); }

    private Solicitud construirSolicitud(boolean exigirCodigo) {
        String codigo = txtCodigo.getText().trim();
        String cliente = txtCliente.getText().trim();
        String direccion = txtDireccion.getText().trim();
        String tipo = cmbTipo.getValue();

        if (tipo == null || cliente.isEmpty() || direccion.isEmpty() || dpFecha.getValue() == null
                || (exigirCodigo && codigo.isEmpty())) {
            alerta(Alert.AlertType.WARNING, "Completa todos los campos.");
            return null;
        }
        int cantidad;
        double factor;
        try {
            cantidad = Integer.parseInt(txtCantidad.getText().trim());
            factor = Double.parseDouble(txtFactor.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            alerta(Alert.AlertType.WARNING, "Cantidad y factor deben ser numéricos.");
            return null;
        }
        if (cantidad <= 0 || factor <= 0) {
            alerta(Alert.AlertType.WARNING, "Cantidad y factor deben ser mayores a 0.");
            return null;
        }
        Solicitud s = tipo.equals("PODA")
                ? new Poda(codigo, cliente, direccion, dpFecha.getValue(), cantidad, factor)
                : new Riego(codigo, cliente, direccion, dpFecha.getValue(), cantidad, factor);
        s.setEstado(cmbEstado.getValue());
        return s;
    }

    private void ajustarEtiquetas(String tipo) {
        if ("PODA".equals(tipo)) { lblCantidad.setText("N° de árboles"); lblFactor.setText("Altura promedio (m)"); }
        else if ("RIEGO".equals(tipo)) { lblCantidad.setText("Superficie (m²)"); lblFactor.setText("Veces por semana"); }
    }

    private void refrescarTabla() {
        try {
            tblSolicitudes.setItems(FXCollections.observableArrayList(dao.listar()));
        } catch (SQLException e) {
            alerta(Alert.AlertType.ERROR, "No se pudo cargar: " + e.getMessage());
        }
    }

    private void limpiar() {
        txtCodigo.clear(); txtCliente.clear(); txtDireccion.clear();
        txtCantidad.clear(); txtFactor.clear(); lblValor.setText("$0");
        cmbTipo.setValue(null); cmbEstado.setValue("PENDIENTE"); dpFecha.setValue(LocalDate.now());
    }

    private void alerta(Alert.AlertType tipo, String msg) {
        new Alert(tipo, msg).showAndWait();
    }
}
