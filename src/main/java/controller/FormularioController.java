package cl.duoc.verdeurbano.controller;

import cl.duoc.verdeurbano.dao.SolicitudDAO;
import cl.duoc.verdeurbano.dao.SolicitudMySQLDAO;
import cl.duoc.verdeurbano.model.*;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.SQLException;

public class FormularioController {

    private static final String REGEX_CODIGO = "JAR-\\d{4}";
    private static final String REGEX_CORREO = "^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$";

    @FXML private Label lblTitulo;
    @FXML private TextField txtCodigo, txtSolCodigo, txtSolNombre, txtSolCorreo,
            txtVisitas, txtPlantas, txtSector;
    @FXML private TextArea txtDescripcion;
    @FXML private ComboBox<String> cmbTipo, cmbAltura, cmbSistema;
    @FXML private VBox boxPoda, boxRiego;

    private final SolicitudDAO dao = new SolicitudMySQLDAO();
    private boolean edicion = false;
    private boolean guardado = false;

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList("PODA", "RIEGO"));
        cmbAltura.setItems(FXCollections.observableArrayList("BAJA", "ALTA"));
        cmbSistema.setItems(FXCollections.observableArrayList("Goteo", "Aspersión", "Manual"));
        cmbTipo.valueProperty().addListener((o, a, tipo) -> mostrarCampos(tipo));
        try {
            txtCodigo.setText(dao.siguienteCodigo());
        } catch (SQLException e) {
            alerta(Alert.AlertType.ERROR, "No se pudo obtener el código: " + e.getMessage());
        }
    }

    /** Modo edición: carga la solicitud y bloquea el código (y el tipo). */
    public void setSolicitud(Solicitud s) {
        edicion = true;
        lblTitulo.setText("Editar solicitud " + s.getCodigo());
        txtCodigo.setText(s.getCodigo());
        txtCodigo.setDisable(true);
        cmbTipo.setValue(s.getTipo());
        cmbTipo.setDisable(true);

        txtSolCodigo.setText(s.getSolicitante().getCodigo());
        txtSolNombre.setText(s.getSolicitante().getNombre());
        txtSolCorreo.setText(s.getSolicitante().getCorreo());
        txtDescripcion.setText(s.getDescripcion());
        txtVisitas.setText(String.valueOf(s.getVisitas()));

        if (s instanceof Poda p) {
            txtPlantas.setText(String.valueOf(p.getPlantas()));
            cmbAltura.setValue(p.getAltura());
        } else if (s instanceof Riego r) {
            cmbSistema.setValue(r.getSistema());
            txtSector.setText(r.getSector());
        }
    }

    public boolean isGuardado() { return guardado; }

    @FXML
    private void onGuardar() {
        String codigo = txtCodigo.getText().trim();
        String tipo = cmbTipo.getValue();
        String solCodigo = txtSolCodigo.getText().trim();
        String solNombre = txtSolNombre.getText().trim();
        String solCorreo = txtSolCorreo.getText().trim();
        String descripcion = txtDescripcion.getText().trim();

        if (!codigo.matches(REGEX_CODIGO)) { aviso("El código debe tener el formato JAR-0001."); return; }
        if (tipo == null) { aviso("Selecciona el tipo de servicio."); return; }
        if (solCodigo.isEmpty() || solCodigo.length() > 10) { aviso("El código del solicitante es obligatorio (máx. 10 caracteres)."); return; }
        if (solNombre.isEmpty()) { aviso("El nombre del solicitante es obligatorio."); return; }
        if (!solCorreo.matches(REGEX_CORREO)) { aviso("El correo del solicitante no es válido."); return; }
        if (descripcion.isEmpty()) { aviso("La descripción es obligatoria."); return; }

        Integer visitas = entero(txtVisitas.getText());
        if (visitas == null || visitas <= 0) { aviso("La cantidad de visitas debe ser un entero mayor a 0."); return; }

        Solicitante solicitante = new Solicitante(solCodigo, solNombre, solCorreo);
        Solicitud s;
        if (tipo.equals("PODA")) {
            Integer plantas = entero(txtPlantas.getText());
            if (plantas == null || plantas <= 0) { aviso("La cantidad de plantas debe ser un entero mayor a 0."); return; }
            if (cmbAltura.getValue() == null) { aviso("Selecciona la altura (baja o alta)."); return; }
            s = new Poda(codigo, solicitante, descripcion, visitas, plantas, cmbAltura.getValue());
        } else {
            String sector = txtSector.getText().trim();
            if (cmbSistema.getValue() == null) { aviso("Selecciona el sistema de riego."); return; }
            if (sector.isEmpty()) { aviso("El sector es obligatorio."); return; }
            s = new Riego(codigo, solicitante, descripcion, visitas, cmbSistema.getValue(), sector);
        }

        try {
            if (edicion) {
                dao.actualizar(s);
            } else {
                if (dao.existe(codigo)) { aviso("El código " + codigo + " ya existe."); return; }
                dao.insertar(s);
            }
            guardado = true;
            cerrar();
        } catch (SQLException e) {
            alerta(Alert.AlertType.ERROR, "Error de base de datos: " + e.getMessage());
        }
    }

    @FXML private void onCancelar() { cerrar(); }

    private void mostrarCampos(String tipo) {
        boolean poda = "PODA".equals(tipo), riego = "RIEGO".equals(tipo);
        boxPoda.setVisible(poda);   boxPoda.setManaged(poda);
        boxRiego.setVisible(riego); boxRiego.setManaged(riego);
        if (boxPoda.getScene() != null) boxPoda.getScene().getWindow().sizeToScene();
    }

    private Integer entero(String texto) {
        try { return Integer.parseInt(texto.trim()); }
        catch (NumberFormatException e) { return null; }
    }

    private void cerrar() { ((Stage) txtCodigo.getScene().getWindow()).close(); }
    private void aviso(String msg) { alerta(Alert.AlertType.WARNING, msg); }
    private void alerta(Alert.AlertType tipo, String msg) { new Alert(tipo, msg).showAndWait(); }
}
