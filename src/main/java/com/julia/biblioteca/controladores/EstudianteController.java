package com.julia.biblioteca.controladores;

import com.julia.biblioteca.dao.LibroDAO;
import com.julia.biblioteca.dao.PrestamoDAO;
import com.julia.biblioteca.modelo.Libro;
import com.julia.biblioteca.modelo.Prestamo;
import com.julia.biblioteca.modelo.Usuario;
import com.julia.biblioteca.main.App;
import com.julia.biblioteca.utils.ImagenUtils;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import java.io.File;
import java.sql.SQLException;
import java.time.LocalDate;

public class EstudianteController {

    private Usuario usuarioActual;
    private LibroDAO libroDAO = new LibroDAO();
    private PrestamoDAO prestamoDAO = new PrestamoDAO();

    // TABLA Y COLUMNAS
    @FXML private TableView<Object> tablaPrincipal;
    @FXML private TableColumn<Object, ?> col1, col2, col3;
    
    // ELEMENTOS DE INTERFAZ
    @FXML private Label lblEstadoVista;
    @FXML private Button btnAccionPrincipal, btnProrrogar, btnDevolver;
    
    // FICHA DE DETALLES (Derecha)
    @FXML private Label lblDetalleTitulo, lblDetalleAutor, lblDetalleIsbn;
    @FXML private ImageView imgPortada;

    @FXML
    public void initialize() {
        this.usuarioActual = App.getUsuarioLogueado();

        // LISTENER: Detecta el cambio de selección en la tabla
        tablaPrincipal.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) {
                mostrarDetallesSeleccionado(newV);
            }
        });

        mostrarCatalogo(); // Carga inicial al abrir la ventana
    }

    /**
     * Muestra la información en la ficha lateral según lo seleccionado en la tabla.
     */
    private void mostrarDetallesSeleccionado(Object seleccionado) {
        if (seleccionado instanceof Libro) {
            Libro libro = (Libro) seleccionado;
            
            // 1. Actualizar textos de la ficha
            lblDetalleTitulo.setText("Título: " + libro.getTitulo());
            lblDetalleAutor.setText("Autor: " + libro.getAutor());
            lblDetalleIsbn.setText("ISBN: " + libro.getIsbn());
            
            // 2. Cargar imagen con validación de ruta
            if (libro.getPortadaImg() != null && !libro.getPortadaImg().isEmpty()) {
                File file = new File(libro.getPortadaImg());
                if (file.exists()) {
                    imgPortada.setImage(new Image(file.toURI().toString()));
                } else {
                    imgPortada.setImage(null); 
                }
            } else {
                imgPortada.setImage(null);
            }
            
            actualizarBotonAccion(libro);

        } else if (seleccionado instanceof Prestamo) {
            // Si es un préstamo, mostramos info básica o vaciamos
            lblDetalleTitulo.setText("Préstamo Seleccionado");
            lblDetalleAutor.setText("ID Libro: " + ((Prestamo) seleccionado).getIdLibro());
            lblDetalleIsbn.setText("");
            imgPortada.setImage(null);
        }
    }

    /**
     * VISTA: CATÁLOGO DE LIBROS
     */
    @FXML
    private void mostrarCatalogo() {
        lblEstadoVista.setText("Catálogo de Libros");
        gestionarVisibilidadBotones(true); 
        limpiarFichaDetalles();

        col1.setText("Título"); col1.setCellValueFactory(new PropertyValueFactory<>("titulo"));
        col2.setText("Autor"); col2.setCellValueFactory(new PropertyValueFactory<>("autor"));
        col3.setText("Género"); col3.setCellValueFactory(new PropertyValueFactory<>("genero"));

        try {
            tablaPrincipal.setItems(FXCollections.observableArrayList(libroDAO.listarTodos()));
        } catch (SQLException e) { e.printStackTrace(); }
    }

    /**
     * VISTA: MIS PRÉSTAMOS
     */
    @FXML
    private void mostrarMisPrestamos() {
        lblEstadoVista.setText("Mis Préstamos");
        gestionarVisibilidadBotones(false);
        limpiarFichaDetalles();

        col1.setText("ID Libro"); col1.setCellValueFactory(new PropertyValueFactory<>("idLibro"));
        col2.setText("F. Inicio"); col2.setCellValueFactory(new PropertyValueFactory<>("fechaInicio"));
        col3.setText("F. Límite"); col3.setCellValueFactory(new PropertyValueFactory<>("fechaFin"));

        try {
            tablaPrincipal.setItems(FXCollections.observableArrayList(
                prestamoDAO.listarPorUsuario(usuarioActual.getId())
            ));
        } catch (SQLException e) { e.printStackTrace(); }
    }

    /**
     * ACCIÓN: PRESTAR / RESERVAR
     */
    @FXML
    private void ejecutarAccionPrincipal() {
        Object seleccionado = tablaPrincipal.getSelectionModel().getSelectedItem();
        
        if (seleccionado instanceof Libro) {
            Libro libro = (Libro) seleccionado;
            try {
                if (libro.isDisponible()) {
                    Prestamo p = new Prestamo(0, usuarioActual.getId(), libro.getId(), 
                                             LocalDate.now(), LocalDate.now().plusDays(15), false);
                    prestamoDAO.insertarPrestamo(p);
                    libroDAO.actualizarDisponibilidad(libro.getId(), false);
                    mostrarAlerta("Éxito", "Préstamo realizado.");
                } else {
                    prestamoDAO.insertarReserva(usuarioActual.getId(), libro.getId());
                    mostrarAlerta("Reserva", "Libro reservado.");
                }
                mostrarCatalogo(); 
            } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    @FXML
    private void handleDevolver() {
        Object sel = tablaPrincipal.getSelectionModel().getSelectedItem();
        if (sel instanceof Prestamo) {
            Prestamo p = (Prestamo) sel;
            try {
                prestamoDAO.devolverLibro(p.getIdPrestamo());
                libroDAO.actualizarDisponibilidad(p.getIdLibro(), true);
                mostrarMisPrestamos();
            } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    @FXML
    private void handleProrrogar() {
        Object sel = tablaPrincipal.getSelectionModel().getSelectedItem();
        if (sel instanceof Prestamo) {
            try {
                prestamoDAO.prorrogarPrestamo(((Prestamo) sel).getIdPrestamo());
                mostrarMisPrestamos();
            } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    // --- MÉTODOS DE APOYO (UI) ---

    private void gestionarVisibilidadBotones(boolean esCatalogo) {
        btnAccionPrincipal.setVisible(esCatalogo);
        btnProrrogar.setVisible(!esCatalogo);
        btnDevolver.setVisible(!esCatalogo);
    }

    private void limpiarFichaDetalles() {
        lblDetalleTitulo.setText("Selecciona un elemento");
        lblDetalleAutor.setText("");
        lblDetalleIsbn.setText("");
        imgPortada.setImage(null);
    }

    private void actualizarBotonAccion(Libro l) {
        if (l.isDisponible()) {
            btnAccionPrincipal.setText("Solicitar Préstamo");
            btnAccionPrincipal.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");
        } else {
            btnAccionPrincipal.setText("Reservar Libro");
            btnAccionPrincipal.setStyle("-fx-background-color: #e67e22; -fx-text-fill: white;");
        }
    }

    private void mostrarAlerta(String titulo, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    @FXML
    private void handleCerrarSesion() throws Exception {
        App.setRoot("login", "Login");
    }
}