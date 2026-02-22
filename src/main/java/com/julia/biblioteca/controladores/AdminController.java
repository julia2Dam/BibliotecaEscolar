package com.julia.biblioteca.controladores;

import com.julia.biblioteca.dao.LibroDAO;
import com.julia.biblioteca.modelo.Libro;
import com.julia.biblioteca.main.App;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class AdminController {

    // 1. COMPONENTES DE LA VISTA
    @FXML private TableView<Libro> tablaAdmin;
    @FXML private TableColumn<Libro, String> col1, col2, col3, col4;
    @FXML private TextField txtBuscador; // Antes txtFiltroGenero
    @FXML private Label lblVistaActual;

    private LibroDAO libroDAO = new LibroDAO();

    @FXML
    public void initialize() {
        // CABLEADO DE COLUMNAS: Mañana solo cambias lo que hay entre ""
        col1.setCellValueFactory(new PropertyValueFactory<>("titulo"));
        col2.setCellValueFactory(new PropertyValueFactory<>("autor"));
        col3.setCellValueFactory(new PropertyValueFactory<>("genero"));
        col4.setCellValueFactory(new PropertyValueFactory<>("estadoTexto"));

        mostrarTodo(); // Carga inicial al abrir
    }

    // --- MÉTODOS DE FILTRADO (BOTONES SUPERIORES) ---

    @FXML
    private void mostrarTodo() {
        lblVistaActual.setText("Vista: Catálogo Completo");
        try {
            refrescarTabla(libroDAO.listarTodos());
        } catch (SQLException e) { e.printStackTrace(); }
    }

    @FXML
    private void mostrarDisponibles() {
        lblVistaActual.setText("Vista: Libros en Biblioteca");
        try {
            // true = disponible para préstamo
            refrescarTabla(libroDAO.listarDisponibles(true, null));
        } catch (SQLException e) { e.printStackTrace(); }
    }

    @FXML
    private void mostrarPrestados() {
        lblVistaActual.setText("Vista: Libros Fuera (Prestados)");
        try {
            // false = no disponible (está prestado)
            refrescarTabla(libroDAO.listarDisponibles(false, null));
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // --- BUSCADOR (FILTRO AL ESCRIBIR) ---
    @FXML
    private void filtrarAlEscribir() {
        String texto = txtBuscador.getText();
        if (texto == null || texto.isEmpty()) {
            mostrarTodo();
        } else {
            refrescarTabla(libroDAO.listarPorGenero(texto));
        }
    }

    // --- GESTIÓN (AÑADIR, EDITAR, ELIMINAR) ---

    @FXML
    private void accionAnadir(ActionEvent event) {
        abrirFormulario(null, "Añadir Nuevo");
    }

    @FXML
    private void accionEditar(ActionEvent event) {
        Libro seleccionado = tablaAdmin.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            abrirFormulario(seleccionado, "Editar Selección");
        } else {
            mostrarAlerta("Atención", "Selecciona un elemento de la lista.");
        }
    }

    @FXML
    private void accionEliminar(ActionEvent event) {
        Libro seleccionado = tablaAdmin.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
            confirmacion.setTitle("Eliminar");
            confirmacion.setContentText("¿Borrar definitivamente: " + seleccionado.getTitulo() + "?");
            
            Optional<ButtonType> resultado = confirmacion.showAndWait();
            if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
                try {
                    libroDAO.eliminar(seleccionado.getId());
                    mostrarTodo(); // Recargar tras borrar
                } catch (SQLException e) {
                    mostrarAlerta("Error", "No se puede borrar: el libro tiene préstamos asociados.");
                }
            }
        }
    }

    // --- UTILIDADES ---

    private void refrescarTabla(List<Libro> lista) {
        if (lista != null) {
            tablaAdmin.setItems(FXCollections.observableArrayList(lista));
            tablaAdmin.refresh();
        }
    }

    private void abrirFormulario(Libro libro, String tituloVentana) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("/com/julia/biblioteca/fxml/anadir_editar_libro.fxml"));
            Parent root = loader.load();
            
            LibroFormController controller = loader.getController();
            controller.setLibro(libro);
            
            Stage stage = new Stage();
            stage.setTitle(tituloVentana);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.showAndWait();
            
            mostrarTodo(); // Recargar al volver de la ventana
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
    
    @FXML
    private void handleCerrarSesion(ActionEvent event) {
        try {
            // 1. Limpiamos los datos de la sesión (si usas una variable global en App)
            // App.setUsuarioLogueado(null); 

            // 2. Cambiamos la raíz de la escena al Login
            // Nota: "login" debe ser el nombre de tu archivo FXML (sin el .fxml)
            App.setRoot("login", "Acceso al Sistema");

        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo cerrar la sesión correctamente.");
        }
    }
}