package com.example.opticavisionclara.controller;

import com.example.opticavisionclara.dao.OpticaDAO;
import com.example.opticavisionclara.modelo.Cliente;
import com.example.opticavisionclara.modelo.LenteOptico;
import com.example.opticavisionclara.modelo.LenteSol;
import com.example.opticavisionclara.modelo.VentaLente;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;


public class OpticaController {

    private final OpticaDAO dao = new OpticaDAO();
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtApellidoP;
    @FXML private TextField txtApellidoM;
    @FXML private TextField txtTelefono;
    @FXML private ComboBox<String> comboPrevision;
    @FXML private TextField txtCodigoLente;
    @FXML private ComboBox <String>comboMarca;
    @FXML private TextField txtPrecioA;
    @FXML private TextField txtFechaVenta;
    @FXML private CheckBox checkOptico;
    @FXML private CheckBox checkSol;
    @FXML private TextField txtRutVerficar;
    @FXML private TextField txtCodigoVerificar;
    @FXML private Button botonBuscar;
    @FXML private TextField txtGraduacionOpti;
    @FXML private ComboBox <String>comboTipoEnfoque;
    @FXML private CheckBox checkAntirreflejoOptico;
    @FXML private CheckBox checkFiltroOptico;
    @FXML private CheckBox checkAntirreflejoSol;
    @FXML private CheckBox checkFiltroSol;
    @FXML private CheckBox checkPolarizadoSol;
    @FXML private CheckBox checkEspejadoSol;
    @FXML private CheckBox checkGraduacionM;
    @FXML private TextField txtGraudacionSol;
    @FXML private ComboBox <String>comboTipoEnfoqueSol;
    @FXML private TableView<VentaLente> tablaHistorial;
    @FXML private TableColumn <VentaLente,String> colRut;
    @FXML private TableColumn <VentaLente, String> colNombre;
    @FXML private TableColumn <VentaLente, String> colAp;
    @FXML private TableColumn <VentaLente, String> colAm;
    @FXML private TableColumn <VentaLente, String> colTelefono;
    @FXML private TableColumn <VentaLente, String> colPrevision;
    @FXML private TableColumn <VentaLente, String> colCodigo;
    @FXML private TableColumn <VentaLente, Integer> colPrecio;
    @FXML private TableColumn <VentaLente, String> colEstado;
    @FXML private Button botonEliminar;
    @FXML private Button botonEditar;
    @FXML private TextField txtBuscar;
    @FXML private Label lblTotal;
    @FXML private ComboBox <String>comboEstadoInicial;
    @FXML private Label lbldetalleVenta;
    @FXML private Button botonRegistrarVenta;
    @FXML private Button botonLimpiarF;
    @FXML private Label mostrarMensaje;
    @FXML private ComboBox <String> comboTinte;


    private VentaLente ventaEnEdicion = null;
    private ObservableList<VentaLente> listaVentas = FXCollections.observableArrayList();

    private void initialize(){
        comboPrevision.setItems(FXCollections.observableArrayList("Fonasa","Isapre", "Particular"));
        comboMarca.setItems(FXCollections.observableArrayList("Ray-Ban", "Oakley", "Vogue", "Harper" ));
        comboEstadoInicial.setItems(FXCollections.observableArrayList("Ingresada", "En Taller", "Lista para retiro", "Entregada"));
        comboTipoEnfoque.setItems(FXCollections.observableArrayList("Monofocal", "Bifocal", "Multifocal"));
        comboTipoEnfoqueSol.setItems(FXCollections.observableArrayList("Monofocal","Bifocal", "Multifocal"));
        comboTinte.setItems(FXCollections.observableArrayList("Verde", "Gris", "Rosa", "Café", "Negro"));

        checkOptico.selectedProperty().addListener((obs,anterior,marcado) -> {
            if (marcado) {
                checkSol.setSelected(false);
            }
            actualizarPanelDinamico();
        });

        checkSol.selectedProperty().addListener((obs,anterior,marcado) -> {
           if(marcado){
               checkOptico.setSelected(false);
           }
           actualizarPanelDinamico();
        });

        checkGraduacionM.selectedProperty().addListener((obs, anterior, marcado) -> {
            actualizarPanelDinamico();
        });

        colRut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().getRut()));
        colNombre.setCellValueFactory(c-> new SimpleStringProperty(c.getValue().getCliente().getNombre()));
        colAp.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().getApellidoP()));
        colAm.setCellValueFactory(c->new SimpleStringProperty(c.getValue().getCliente().getApellidoM()));
        colTelefono.setCellValueFactory(c->new SimpleStringProperty(c.getValue().getCliente().getTelefono()));
        colPrevision.setCellValueFactory(c-> new SimpleStringProperty(c.getValue().getCliente().getPrevision()));
        colCodigo.setCellValueFactory(c->new SimpleStringProperty(c.getValue().getCodigoVenta()));
        colPrecio.setCellValueFactory(c->new SimpleObjectProperty(c.getValue().getPrecioArmazon()));
        colEstado.setCellValueFactory(c-> new SimpleStringProperty(c.getValue().getEstado()));

        tablaHistorial.setItems(listaVentas);
        tablaHistorial.setPlaceholder(new Label("Tabla sin contenido"));

        actualizarPanelDinamico();
    }

    //----------------acciones

    private void actualizarPanelDinamico(){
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


        boolean solConGraduacion = esSol && checkGraduacionM.isSelected();
        txtGraudacionSol.setDisable(!solConGraduacion);
        comboTipoEnfoqueSol.setDisable(!solConGraduacion);
        comboTinte.setDisable(!esSol);

    }

    private boolean hayDao() {
        if (dao == null) {
            mostrarError("Aún no hay una implementación de OpticaDAO asignada en OpticaController.");
            return false;
        }
        return true;
    }

    @FXML
    private void registrar(){
        if(!hayDao()){
            return;
        }
        VentaLente ventaLente;
        try{
            ventaLente = crearDesdeFormulario();

            if(ventaEnEdicion == null){
                listaVentas.add(ventaLente);
                //insertarDao
                mostrarExito("Venta registrada correctamente.");

            }else{
                int indice = listaVentas.indexOf(ventaEnEdicion);
                if(indice >= 0){
                    listaVentas.set(indice,ventaLente);
                }
                //actualizarDao
                limpiarFormulario();
                mostrarExito("Venta actualizada correctamente");
            }
        }catch (IllegalArgumentException e){
            mostrarError(e.getMessage());
        }

    }


    @FXML private void editarVenta(){
        VentaLente seleccionada = tablaHistorial.getSelectionModel().getSelectedItem();
        if(seleccionada == null){
            mostrarError("Seleccionada una venta de la tabla para editar");
            return;
        }
        ventaEnEdicion = seleccionada;

        txtRut.setText(seleccionada.getCliente().getRut());
        txtNombre.setText(seleccionada.getCliente().getNombre());
        txtApellidoP.setText(seleccionada.getCliente().getApellidoP());
        txtApellidoM.setText(seleccionada.getCliente().getApellidoM());

        txtCodigoLente.setText(seleccionada.getCodigoVenta());
        txtPrecioA.setText(String.valueOf(seleccionada.getPrecioArmazon()));
        txtFechaVenta.setText(seleccionada.getFechaVenta());
        comboEstadoInicial.setValue(seleccionada.getEstado());


        botonRegistrarVenta.setText("Guardar cambios");
        mostrarInfo("Editando venta "+ seleccionada.getCodigoVenta()+" .Modifica los datos y guarda.");
    }



    @FXML
    private void eliminar(){
        VentaLente seleccionada = tablaHistorial.getSelectionModel().getSelectedItem();
        if(seleccionada == null){
            mostrarError("SElecciona un venta de la tabla para eliminar");
            return;
        }
        listaVentas.remove(seleccionada);
        //eliminarDao
        if(ventaEnEdicion == seleccionada){
            limpiarFormulario();
        }
        mostrarExito("Venta eliminada correctamente");


    }




    @FXML
    private void limpiarFormulario(){
        ventaEnEdicion = null;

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

        lblTotal.setText("$");
        botonRegistrarVenta.setText("Registrar Venta");
        actualizarPanelDinamico();
        tablaHistorial.getSelectionModel().clearSelection();


    }

    private VentaLente crearDesdeFormulario() {
        if (!checkOptico.isSelected() && !checkSol.isSelected()) {
            throw new IllegalArgumentException("Denes seleccionar Tipo de Lente (Óptico o Sol).");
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
            LenteSol lenteSol = new LenteSol(
                    txtCodigoLente.getText(),
                    comboMarca.getValue(),
                    txtFechaVenta.getText(),
                    precio,
                    cliente,
                    tratamientos,
                    checkGraduacionM.isSelected(),
                    comboTinte.getValue()
            );
            lenteSol.setEstado(comboEstadoInicial.getValue());
            return lenteSol;
        }
    }

        private List<String> obtenerTratamientosSeleccionados () {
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





    private int leerEntero(String texto, String mensajeError){
        try{
            return Integer.parseInt(texto.trim());
        }catch (NumberFormatException e){
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private double leerDecimal (String texto, String mensajeError){
        try{
            return Double.parseDouble(texto.trim().replace(',','.'));
        }catch (NumberFormatException e){
            throw new IllegalArgumentException(mensajeError);
        }
    }
//---------mensajes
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






