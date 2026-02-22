package com.julia.biblioteca.controladores;

import com.julia.biblioteca.dao.LibroDAO;
import com.julia.biblioteca.dao.PrestamoDAO;
import com.julia.biblioteca.dao.ReservaDAO;
import com.julia.biblioteca.modelo.Libro;
import com.julia.biblioteca.modelo.Prestamo;
import com.julia.biblioteca.modelo.Reserva;
import com.julia.biblioteca.modelo.Usuario;
import com.julia.biblioteca.utils.PdfUtils;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import java.time.LocalDate;

/**
 * Controlador de Detalle.
 * Une la lógica de Libros, Préstamos y Reservas en una sola pantalla.
 */
public class Libro_detalleController {

    @FXML private ImageView imgPortada;
    @FXML private Label lblTitulo, lblAutor, lblGenero, lblFecha;

    private Usuario usuarioActual; 
    private Libro libro;           

    /**
     * RECIBIR DATOS: Fundamental para saber quién está navegando.
     */
    public void setUsuario(Usuario u) {
        this.usuarioActual = u;
    }

    /**
     * CARGAR DATOS: Rellena la interfaz con el libro seleccionado.
     */
    public void setLibro(Libro l) {
        this.libro = l;
        if (l != null) {
            lblTitulo.setText(l.getTitulo());
            lblAutor.setText(l.getAutor());
            lblGenero.setText(l.getGenero());
            if (l.getFechaPublicacion() != null) {
                lblFecha.setText(l.getFechaPublicacion().toString());
            }
        }
    }

    /**
     * ACCIÓN: PEDIR PRÉSTAMO
     * OJO EXAMEN: Aquí usamos dos DAOs. Uno para crear el préstamo y 
     * otro para decir que el libro ya NO está disponible.
     */
    @FXML
    private void pedirPrestamo(ActionEvent event) {
        try {
            // 1. Creamos el objeto Préstamo con lógica de fechas (14 días)
            Prestamo p = new Prestamo();
            p.setIdUsuario(usuarioActual.getId());
            p.setIdLibro(libro.getId());
            p.setFechaInicio(LocalDate.now());
            p.setFechaFin(LocalDate.now().plusDays(14)); // Lógica de negocio
            p.setProrrogado(false);

            // 2. Guardamos el préstamo
            new PrestamoDAO().insertarPrestamo(p);
            
            // 3. ACTUALIZAMOS EL LIBRO: Ahora disponible = false
            new LibroDAO().actualizarDisponibilidad(libro.getId(), false);

            mostrarAlerta("Éxito", "Préstamo registrado. Tienes 14 días para devolverlo.", Alert.AlertType.INFORMATION);
        } catch(Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se ha podido procesar el préstamo.", Alert.AlertType.ERROR);
        }
    }

    /**
     * ACCIÓN: RESERVAR
     */
    @FXML
    private void reservarLibro(ActionEvent event) {
        try {
            Reserva r = new Reserva();
            r.setIdUsuario(usuarioActual.getId());
            r.setIdLibro(libro.getId());
            r.setFechaReserva(LocalDate.now());

            new ReservaDAO().insertarReserva(r);
            mostrarAlerta("Reserva Confirmada", "Se ha registrado tu reserva correctamente.", Alert.AlertType.INFORMATION);
        } catch(Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "Error técnico al registrar la reserva.", Alert.AlertType.ERROR);
        }
    }

    /**
     * ACCIÓN: LEER PDF
     */
    @FXML
    private void abrirPDF(ActionEvent event) {
        if (libro != null && libro.getResumenPdf() != null && !libro.getResumenPdf().isEmpty()) {
            PdfUtils.abrirPdf(libro.getResumenPdf());
        } else {
            mostrarAlerta("No disponible", "Este libro no tiene resumen en PDF.", Alert.AlertType.WARNING);
        }
    }

    /**
     * UTILIDAD: Mostrar alertas rápido.
     */
    private void mostrarAlerta(String titulo, String msj, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null); 
        alert.setContentText(msj);
        alert.show();
    }
}