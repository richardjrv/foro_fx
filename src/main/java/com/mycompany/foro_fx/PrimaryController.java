package com.mycompany.foro_fx;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class PrimaryController {
    
    // TableView y columnas
    @FXML private TableView<Estudiante> tableEstudiantes;
    @FXML private TableColumn<Estudiante, String> colMatricula;
    @FXML private TableColumn<Estudiante, String> colNombre;
    @FXML private TableColumn<Estudiante, String> colCarrera;
    @FXML private TableColumn<Estudiante, Integer> colSemestre;
    @FXML private TableColumn<Estudiante, String> colEmail;
    
    // Campos del formulario
    @FXML private TextField txtMatricula;
    @FXML private TextField txtNombre;
    @FXML private TextField txtCarrera;
    @FXML private Spinner<Integer> spinSemestre;
    @FXML private TextField txtEmail;
    
    // Botones
    @FXML private Button btnNuevo;
    @FXML private Button btnGuardar;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Button btnLimpiar;
    
    // Array tradicional para almacenar estudiantes
    private Estudiante[] estudiantes;
    private int capacidad = 50;
    private int contador = 0;
    
    // ObservableList para el TableView
    private ObservableList<Estudiante> listaObservable;
    
    // Índice del estudiante seleccionado para editar
    private int indiceEditar = -1;
    
    @FXML
    public void initialize() {
        // Inicializar array
        estudiantes = new Estudiante[capacidad];
        listaObservable = FXCollections.observableArrayList();
        
        // Configurar columnas del TableView
        colMatricula.setCellValueFactory(new PropertyValueFactory<>("matricula"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colCarrera.setCellValueFactory(new PropertyValueFactory<>("carrera"));
        colSemestre.setCellValueFactory(new PropertyValueFactory<>("semestre"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        
        // Configurar Spinner
        SpinnerValueFactory<Integer> valueFactory = 
            new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 12, 1);
        spinSemestre.setValueFactory(valueFactory);
        
        // Listener para selección en tabla
        tableEstudiantes.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldSelection, newSelection) -> {
                if (newSelection != null) {
                    cargarDatosEnFormulario(newSelection);
                }
            });

    }
    
    @FXML
    private void handleNuevo() {
        limpiarFormulario();
        indiceEditar = -1;
        txtMatricula.requestFocus();
        mostrarMensaje("Nuevo", "Ingrese los datos del nuevo estudiante", Alert.AlertType.INFORMATION);
    }
    
    @FXML
    private void handleGuardar() {
        if (!validarCampos()) {
            mostrarMensaje("Error de validación", 
                "Por favor complete todos los campos obligatorios", 
                Alert.AlertType.ERROR);
            return;
        }
        
        if (contador >= capacidad) {
            mostrarMensaje("Error", "Capacidad máxima alcanzada", Alert.AlertType.ERROR);
            return;
        }
        
        Estudiante nuevo = new Estudiante(
            txtMatricula.getText(),
            txtNombre.getText(),
            txtCarrera.getText(),
            spinSemestre.getValue(),
            txtEmail.getText()
        );
        
        // Agregar al array
        estudiantes[contador] = nuevo;
        contador++;
        
        // Actualizar tabla
        actualizarTabla();
        limpiarFormulario();
        
        mostrarMensaje("Éxito", "Estudiante guardado correctamente", Alert.AlertType.INFORMATION);
    }
    
    @FXML
    private void handleEditar() {
        Estudiante seleccionado = tableEstudiantes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Advertencia", "Seleccione un estudiante de la tabla", Alert.AlertType.WARNING);
            return;
        }
        
        // Buscar índice en el array
        for (int i = 0; i < contador; i++) {
            if (estudiantes[i].getMatricula().equals(seleccionado.getMatricula())) {
                indiceEditar = i;
                break;
            }
        }
        
        if (indiceEditar != -1) {
            // Actualizar datos
            estudiantes[indiceEditar].setMatricula(txtMatricula.getText());
            estudiantes[indiceEditar].setNombre(txtNombre.getText());
            estudiantes[indiceEditar].setCarrera(txtCarrera.getText());
            estudiantes[indiceEditar].setSemestre(spinSemestre.getValue());
            estudiantes[indiceEditar].setEmail(txtEmail.getText());
            
            actualizarTabla();
            limpiarFormulario();
            indiceEditar = -1;
            
            mostrarMensaje("Éxito", "Estudiante actualizado correctamente", Alert.AlertType.INFORMATION);
        }
    }
    
    @FXML
    private void handleEliminar() {
        Estudiante seleccionado = tableEstudiantes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Advertencia", "Seleccione un estudiante de la tabla", Alert.AlertType.WARNING);
            return;
        }
        
        // Buscar y eliminar del array
        for (int i = 0; i < contador; i++) {
            if (estudiantes[i].getMatricula().equals(seleccionado.getMatricula())) {
                // Desplazar elementos
                for (int j = i; j < contador - 1; j++) {
                    estudiantes[j] = estudiantes[j + 1];
                }
                estudiantes[contador - 1] = null;
                contador--;
                break;
            }
        }
        
        actualizarTabla();
        limpiarFormulario();
        
        mostrarMensaje("Éxito", "Estudiante eliminado correctamente", Alert.AlertType.INFORMATION);
    }
    
    @FXML
    private void handleLimpiar() {
        limpiarFormulario();
        indiceEditar = -1;
        tableEstudiantes.getSelectionModel().clearSelection();
    }
    
    private void limpiarFormulario() {
        txtMatricula.clear();
        txtNombre.clear();
        txtCarrera.clear();
        spinSemestre.getValueFactory().setValue(1);
        txtEmail.clear();
    }
    
    private void cargarDatosEnFormulario(Estudiante est) {
        txtMatricula.setText(est.getMatricula());
        txtNombre.setText(est.getNombre());
        txtCarrera.setText(est.getCarrera());
        spinSemestre.getValueFactory().setValue(est.getSemestre());
        txtEmail.setText(est.getEmail());
    }
    
    private void actualizarTabla() {
        listaObservable.clear();
        for (int i = 0; i < contador; i++) {
            listaObservable.add(estudiantes[i]);
        }
        tableEstudiantes.setItems(listaObservable);
    }
    
    private boolean validarCampos() {
        return !txtMatricula.getText().trim().isEmpty() &&
               !txtNombre.getText().trim().isEmpty() &&
               !txtCarrera.getText().trim().isEmpty() &&
               !txtEmail.getText().trim().isEmpty();
    }
    
    private void mostrarMensaje(String titulo, String contenido, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(contenido);
        alert.showAndWait();
    }

}