package com.example.opticavisionclara.controller;

import com.example.opticavisionclara.dao.OpticaDAO;
import com.example.opticavisionclara.modelo.Cliente;
import com.example.opticavisionclara.modelo.LenteOptico;
import com.example.opticavisionclara.modelo.LenteSol;
import com.example.opticavisionclara.modelo.VentaLente;
import com.example.opticavisionclara.repository.VentaRepository;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class OpticaController {

    private final VentaRepository repository = new VentaRepository(new OpticaDAO());
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtApellidoP;
    @FXML private TextField txtApellidoM;
    @FXML private TextField txtTelefono;
    @FXML private ComboBox<String> comboPrevision;
    @FXML private TextField txtCodigoLente;
    @FXML private ComboBox<String> comboMarca;
    @FXML private TextField txtPrecioA;
    @FXML private TextField txtFechaVenta;
    @FXML private CheckBox checkOptico;
    @FXML private CheckBox checkSol;
    @FXML private TextField txtRutVerificar;
    @FXML private TextField txtCodigoVerificar;
    @FXML private Button botonBuscar;
    @FXML private TextField txtGraduacionOpti;
    @FXML private ComboBox<String> comboTipoEnfoque;
    @FXML private CheckBox checkAntirreflejoOptico;
    @FXML private CheckBox checkFiltroOptico;
    @FXML private CheckBox checkAntirreflejoSol;
    @FXML private CheckBox checkFiltroSol;
    @FXML private CheckBox checkPolarizadoSol;
    @FXML private CheckBox checkEspejadoSol;
    @FXML private CheckBox checkGraduacionM;
    @FXML private TextField txtGraudacionSol;
    @FXML private ComboBox<String> comboTipoEnfoqueSol;
    @FXML private TableView<VentaLente> tablaHistorial;
    @FXML private TableColumn<VentaLente, String> colRut;
    @FXML private TableColumn<VentaLente, String> colNombre;
    @FXML private TableColumn<VentaLente, String> colAp;
    @FXML private TableColumn<VentaLente, String> colAm;
    @FXML private TableColumn<VentaLente, String> colTelefono;
    @FXML private TableColumn<VentaLente, String> colPrevision;
    @FXML private TableColumn<VentaLente, String> colCodigo;
    @FXML private TableColumn<VentaLente, Integer> colPrecio;
    @FXML private TableColumn<VentaLente, String> colEstado;
    @FXML private Button botonEliminar;
    @FXML private Button botonEditar;
    @FXML private TextField txtBuscar;
    @FXML private Label lblTotal;
    @FXML private ComboBox<String> comboEstadoInicial;
    @FXML private Label lbldetalleVenta;
    @FXML private Button botonRegistrarVenta;
    @FXML private Button botonLimpiarF;
    @FXML private Label mostrarMensaje;
    @FXML private ComboBox<String> comboTinte;
    @FXML private Label lblGarantia;
    @FXML private Label lblCuposSol;
    @FXML private Label lblCuposOptico;

    private VentaLente ventaEnEdicion = null;
    private ObservableList<VentaLente> listaVentas = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        comboPrevision.setItems(FXCollections.observableArrayList("Fonasa", "Isapre", "Particular"));
        comboMarca.setItems(FXCollections.observableArrayList("Ray-Ban", "Oakley", "Vogue", "Harper"));
        comboEstadoInicial.setItems(FXCollections.observableArrayList("Ingresada", "En taller", "Lista para retiro", "Entregada"));
        comboTipoEnfoque.setItems(FXCollections.observableArrayList("Monofocal", "Bifocal", "Multifocal"));
        comboTipoEnfoqueSol.setItems(FXCollections.observableArrayList("Monofocal", "Bifocal", "Multifocal"));
        comboTinte.setItems(FXCollections.observableArrayList("Rosado", "Gris", "Café", "Verde"));

        checkOptico.selectedProperty().addListener((obs, anterior, marcado) -> {
            if (marcado) {
                checkSol.setSelected(false);
            }
            actualizarPanelDinamico();
            actualizarTotalEnVivo();
        });

        checkSol.selectedProperty().addListener((obs, anterior, marcado) -> {
            if (marcado) {
                checkOptico.setSelected(false);
            }
            actualizarPanelDinamico();
            actualizarTotalEnVivo();
        });

        checkGraduacionM.selectedProperty().addListener((obs, anterior, marcado) -> {
            actualizarPanelDinamico();
            actualizarTotalEnVivo();
        });

        txtPrecioA.textProperty().addListener((obs, a, b) -> actualizarTotalEnVivo());
        txtGraduacionOpti.textProperty().addListener((obs, a, b) -> actualizarTotalEnVivo());
        txtGraudacionSol.textProperty().addListener((obs, a, b) -> actualizarTotalEnVivo());
        comboMarca.valueProperty().addListener((obs, a, b) -> actualizarTotalEnVivo());
        comboPrevision.valueProperty().addListener((obs, a, b) -> actualizarTotalEnVivo());
        comboEstadoInicial.valueProperty().addListener((obs, a, b) -> actualizarTotalEnVivo());
        comboTipoEnfoque.valueProperty().addListener((obs, a, b) -> actualizarTotalEnVivo());
        comboTipoEnfoqueSol.valueProperty().addListener((obs, a, b) -> actualizarTotalEnVivo());
        comboTinte.valueProperty().addListener((obs, a, b) -> actualizarTotalEnVivo());
        checkAntirreflejoOptico.selectedProperty().addListener((obs, a, b) -> actualizarTotalEnVivo());
        checkFiltroOptico.selectedProperty().addListener((obs, a, b) -> actualizarTotalEnVivo());
        checkAntirreflejoSol.selectedProperty().addListener((obs, a, b) -> actualizarTotalEnVivo());
        checkFiltroSol.selectedProperty().addListener((obs, a, b) -> actualizarTotalEnVivo());
        checkPolarizadoSol.selectedProperty().addListener((obs, a, b) -> actualizarTotalEnVivo());
        checkEspejadoSol.selectedProperty().addListener((obs, a, b) -> actualizarTotalEnVivo());

        colRut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().getRut()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().getNombre()));
        colAp.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().getApellidoP()));
        colAm.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().getApellidoM()));
        colTelefono.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().getTelefono()));
        colPrevision.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().getPrevision()));
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigoVenta()));
        colPrecio.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getPrecioArmazon()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));

        FilteredList<VentaLente> listaFiltrada = new FilteredList<>(listaVentas, p -> true);
        txtBuscar.textProperty().addListener((obs, anterior, filtro) -> {
            listaFiltrada.setPredicate(ventaLente -> {
                if (filtro == null || filtro.isBlank()) {
                    return true;
                }
                String texto = filtro.toLowerCase().trim();
                return ventaLente.getCliente().getRut().toLowerCase().contains(texto)
                        || ventaLente.getCliente().getNombre().toLowerCase().contains(texto)
                        || ventaLente.getCliente().getApellidoP().toLowerCase().contains(texto)
                        || ventaLente.getCodigoVenta().toLowerCase().contains(texto)
                        || ventaLente.getEstado().toLowerCase().contains(texto);
            });
        });

        tablaHistorial.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionada) -> {
            if (seleccionada != null) {
                double total = seleccionada.calcularPrecioTotal();
                lblTotal.setText(String.format(LOCALE_CL, "$%,.0f", total));
                lbldetalleVenta.setText("Fecha: " + seleccionada.getFechaVenta()
                        + " | Marca: " + seleccionada.getMarca()
                        + " | Estado: " + seleccionada.getEstado());
            } else {
                lblTotal.setText("$");
                lbldetalleVenta.setText("");
            }
        });

        tablaHistorial.setItems(listaFiltrada);
        tablaHistorial.setPlaceholder(new Label("Tabla sin contenido"));

        actualizarPanelDinamico();
        cargarTabla();
    }



    private void actualizarPanelDinamico() {
        boolean esOptico = checkOptico.isSelected();
        boolean esSol = checkSol.isSelected();

        txtGraduacionOpti.setDisable(!esOptico);
        comboTipoEnfoque.setDisable(!esOptico);
        checkAntirreflejoOptico.setDisable(!esOptico);
        checkFiltroOptico.setDisable(!esOptico);

        checkAntirreflejoSol.setDisable(!esSol);
        checkEspejadoSol.setDisable(!esSol);
        checkFiltroSol.setDisable(!esSol);
        checkPolarizadoSol.setDisable(!esSol);
        checkGraduacionM.setDisable(!esSol);

        if (!esSol) {
            checkGraduacionM.setSelected(false);
        }

        boolean solConGraduacion = esSol && checkGraduacionM.isSelected();
        txtGraudacionSol.setDisable(!solConGraduacion);
        comboTipoEnfoqueSol.setDisable(!solConGraduacion);
        comboTinte.setDisable(!solConGraduacion);

        if (!solConGraduacion) {
            txtGraudacionSol.clear();
            comboTipoEnfoqueSol.setValue(null);
            comboTinte.setValue(null);
        }
    }

    private boolean hayRepository() {
        if (repository == null) {
            mostrarError("Aún no hay una implementación de VentaRepository asignada.");
            return false;
        }
        return true;
    }

    @FXML
    private void registrar() {
        if (!hayRepository()) {
            return;
        }
        try {
            VentaLente ventaLente = crearDesdeFormulario();

            if (ventaEnEdicion == null) {
                repository.registrarVenta(ventaLente);
                cargarTabla();
                limpiarFormulario();
                mostrarExito("Venta registrada correctamente.");
            } else {
                repository.actualizarVenta(ventaLente);
                cargarTabla();
                limpiarFormulario();
                mostrarExito("Venta actualizada correctamente.");
            }
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        } catch (Exception e) {
            mostrarError("Error de base de datos: " + e.getMessage());
        }
    }

    @FXML
    private void editarVenta() {
        VentaLente seleccionada = tablaHistorial.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una venta de la tabla para editar.");
            return;
        }
        ventaEnEdicion = seleccionada;

        txtRut.setText(seleccionada.getCliente().getRut());
        txtNombre.setText(seleccionada.getCliente().getNombre());
        txtApellidoP.setText(seleccionada.getCliente().getApellidoP());
        txtApellidoM.setText(seleccionada.getCliente().getApellidoM());
        txtTelefono.setText(seleccionada.getCliente().getTelefono());
        comboPrevision.setValue(seleccionada.getCliente().getPrevision());

        txtCodigoLente.setText(seleccionada.getCodigoVenta());
        txtCodigoLente.setDisable(true);
        comboMarca.setValue(seleccionada.getMarca());
        txtPrecioA.setText(String.valueOf(seleccionada.getPrecioArmazon()));
        txtFechaVenta.setText(seleccionada.getFechaVenta());
        comboEstadoInicial.setValue(seleccionada.getEstado());

        if (seleccionada instanceof LenteOptico optico) {
            checkOptico.setSelected(true);
            txtGraduacionOpti.setText(String.valueOf(optico.getGraduacionEsferica()));
            comboTipoEnfoque.setValue(optico.getTipoEnfoque());
            List<String> trat = optico.getTratamientosOpticos();
            checkAntirreflejoOptico.setSelected(trat != null && trat.contains("Antirreflejo"));
            checkFiltroOptico.setSelected(trat != null && trat.contains("Filtro Luz Azul"));
        } else if (seleccionada instanceof LenteSol sol) {
            checkSol.setSelected(true);
            List<String> trat = sol.getTratamientos();
            checkAntirreflejoSol.setSelected(trat != null && trat.contains("Antirreflejo"));
            checkFiltroSol.setSelected(trat != null && trat.contains("Filtro Luz Azul"));
            checkPolarizadoSol.setSelected(trat != null && trat.contains("Polarizado"));
            checkEspejadoSol.setSelected(trat != null && trat.contains("Espejado"));
            checkGraduacionM.setSelected(sol.isConGraduacionMedica());
            if (sol.isConGraduacionMedica()) {
                txtGraudacionSol.setText(String.valueOf(sol.getGraduacionEsferica()));
                comboTipoEnfoqueSol.setValue(sol.getTipoEnfoque());
                comboTinte.setValue(sol.getTinteCristal());
            }
        }

        actualizarPanelDinamico();
        actualizarTotalEnVivo();
        botonRegistrarVenta.setText("Guardar cambios");
        mostrarInfo("Editando venta " + seleccionada.getCodigoVenta() + ". Modifica los datos y guarda.");
    }

    @FXML
    private void eliminar() {
        VentaLente seleccionada = tablaHistorial.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una venta de la tabla para eliminar.");
            return;
        }
        try {
            repository.eliminarVenta(seleccionada.getCodigoVenta());
            cargarTabla();
            if (ventaEnEdicion == seleccionada) {
                limpiarFormulario();
            }
            mostrarExito("Venta eliminada correctamente.");
        } catch (Exception e) {
            mostrarError("Error al eliminar: " + e.getMessage());
        }
    }

    @FXML
    private void verificarGarantia() {
        String rutBuscado = txtRutVerificar.getText().trim().replace(".", "").toUpperCase();
        String codigoBuscado = txtCodigoVerificar.getText().trim().toUpperCase();

        if (rutBuscado.isEmpty() || codigoBuscado.isEmpty()) {
            lblGarantia.setStyle("-fx-text-fill: #8a1f1f;");
            lblGarantia.setText("Ingresa RUT y código del lente.");
            mostrarError("Ingresa el RUT y el código del lente para verificar garantía.");
            return;
        }

        for (VentaLente venta : listaVentas) {
            if (venta.getCliente().getRut().equalsIgnoreCase(rutBuscado)
                    && venta.getCodigoVenta().equalsIgnoreCase(codigoBuscado)) {
                boolean vigente = venta.verificarGarantia();
                if (vigente) {
                    lblGarantia.setStyle("-fx-text-fill: #1e4620; -fx-font-weight: bold;");
                    lblGarantia.setText("VIGENTE (Compra: " + venta.getFechaVenta() + " - Cubierta por 12 meses)");
                } else {
                    lblGarantia.setStyle("-fx-text-fill: #8a1f1f; -fx-font-weight: bold;");
                    lblGarantia.setText("VENCIDA (Superó los 12 meses desde " + venta.getFechaVenta() + ")");
                }
                mostrarInfo("Garantía consultada para " + codigoBuscado + ".");
                return;
            }
        }

        lblGarantia.setStyle("-fx-text-fill: #8a1f1f;");
        lblGarantia.setText("No se encontró venta con ese RUT y código.");
        mostrarError("No se encontró ninguna venta con ese RUT y código.");
    }

    private void actualizarTotalEnVivo() {
        try {
            VentaLente temporal = crearDesdeFormulario();
            double total = temporal.calcularPrecioTotal();
            lblTotal.setText(String.format(LOCALE_CL, "$%,.0f", total));
        } catch (Exception e) {
            lblTotal.setText("$");
        }
    }

    private void cargarTabla() {
        if (!hayRepository()) {
            listaVentas.clear();
            return;
        }
        try {
            listaVentas.setAll(repository.listarVentas());
        } catch (Exception e) {
            listaVentas.clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
        actualizarContadoresTaller(listaVentas);
    }

    private void actualizarContadoresTaller(List<VentaLente> ventas) {
        long enTallerOptico = ventas.stream()
                .filter(v -> v instanceof LenteOptico && "En taller".equalsIgnoreCase(v.getEstado()))
                .count();
        long enTallerSol = ventas.stream()
                .filter(v -> v instanceof LenteSol && "En taller".equalsIgnoreCase(v.getEstado()))
                .count();

        lblCuposOptico.setText("Taller - Lente Óptico: " + enTallerOptico + "/10 cupos");
        lblCuposSol.setText("Taller - Lente Sol: " + enTallerSol + "/8 cupos");
    }

    @FXML
    private void limpiarFormulario() {
        ventaEnEdicion = null;
        txtCodigoLente.setDisable(false);

        txtRut.clear();
        txtNombre.clear();
        txtApellidoP.clear();
        txtApellidoM.clear();
        txtTelefono.clear();
        comboPrevision.setValue(null);

        txtCodigoLente.clear();
        comboMarca.setValue(null);
        txtPrecioA.clear();
        txtFechaVenta.clear();
        comboEstadoInicial.setValue(null);

        checkOptico.setSelected(false);
        checkSol.setSelected(false);

        txtGraduacionOpti.clear();
        comboTipoEnfoque.setValue(null);
        checkAntirreflejoOptico.setSelected(false);
        checkFiltroOptico.setSelected(false);

        checkAntirreflejoSol.setSelected(false);
        checkFiltroSol.setSelected(false);
        checkPolarizadoSol.setSelected(false);
        checkEspejadoSol.setSelected(false);
        checkGraduacionM.setSelected(false);
        txtGraudacionSol.clear();
        comboTipoEnfoqueSol.setValue(null);
        comboTinte.setValue(null);

        lblTotal.setText("$");
        botonRegistrarVenta.setText("Registrar Venta");
        actualizarPanelDinamico();
        tablaHistorial.getSelectionModel().clearSelection();
        txtRutVerificar.clear();
        txtCodigoVerificar.clear();
        lblGarantia.setText("");
    }

    private VentaLente crearDesdeFormulario() {
        if (!checkOptico.isSelected() && !checkSol.isSelected()) {
            throw new IllegalArgumentException("Debes seleccionar Tipo de Lente (Óptico o Sol).");
        }
        if (comboPrevision.getValue() == null || comboMarca.getValue() == null || comboEstadoInicial.getValue() == null) {
            throw new IllegalArgumentException("Completa todos los campos desplegables (Previsión, Marca y Estado).");
        }

        int precio = leerEntero(txtPrecioA.getText(), "El precio del armazón debe ser un número entero.");
        List<String> tratamientos = obtenerTratamientosSeleccionados();

        Cliente cliente = new Cliente(
                txtRut.getText(),
                txtNombre.getText(),
                txtApellidoP.getText(),
                txtApellidoM.getText(),
                txtTelefono.getText(),
                comboPrevision.getValue()
        );

        if (checkOptico.isSelected()) {
            double graduacion = leerDecimal(txtGraduacionOpti.getText(), "La graduación óptica debe ser un número.");
            LenteOptico lenteOptico = new LenteOptico(
                    txtCodigoLente.getText(),
                    comboMarca.getValue(),
                    txtFechaVenta.getText(),
                    precio,
                    cliente,
                    graduacion,
                    comboTipoEnfoque.getValue(),
                    tratamientos
            );
            lenteOptico.setEstado(comboEstadoInicial.getValue());
            return lenteOptico;

        } else {
            boolean conGraduacion = checkGraduacionM.isSelected();
            double gradSol = 0.0;
            String enfoqueSol = null;
            String tinteSol = null;

            if (conGraduacion) {
                gradSol = leerDecimal(txtGraudacionSol.getText(), "La graduación médica de sol debe ser un número.");
                enfoqueSol = comboTipoEnfoqueSol.getValue();
                tinteSol = comboTinte.getValue();
            }

            LenteSol lenteSol = new LenteSol(
                    txtCodigoLente.getText(),
                    comboMarca.getValue(),
                    txtFechaVenta.getText(),
                    precio,
                    cliente,
                    tratamientos,
                    conGraduacion,
                    gradSol,
                    enfoqueSol,
                    tinteSol
            );
            lenteSol.setEstado(comboEstadoInicial.getValue());
            return lenteSol;
        }
    }

    private List<String> obtenerTratamientosSeleccionados() {
        List<String> lista = new ArrayList<>();

        if (checkOptico.isSelected()) {
            if (checkAntirreflejoOptico.isSelected()) lista.add("Antirreflejo");
            if (checkFiltroOptico.isSelected()) lista.add("Filtro Luz Azul");
        } else if (checkSol.isSelected()) {
            if (checkAntirreflejoSol.isSelected()) lista.add("Antirreflejo");
            if (checkFiltroSol.isSelected()) lista.add("Filtro Luz Azul");
            if (checkPolarizadoSol.isSelected()) lista.add("Polarizado");
            if (checkEspejadoSol.isSelected()) lista.add("Espejado");
        }
        return lista;
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private double leerDecimal(String texto, String mensajeError) {
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }


    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        mostrarMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        mostrarMensaje.setText(mensaje);
    }
}