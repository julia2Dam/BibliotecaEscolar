package com.julia.biblioteca.controladores;

import com.julia.biblioteca.dao.LibroDAO;
import com.julia.biblioteca.modelo.Libro;
import com.julia.biblioteca.utils.ImagenUtils;
import com.julia.biblioteca.utils.PdfUtils;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class LibroFormController {

    @FXML private TextField txtTitulo, txtAutor, txtGenero, txtISBN, txtFechaPublicacion;
    @FXML private Button btnCargarImagen, btnCargarPDF, btnGuardar;
    @FXML private ImageView imgPortada;

    private File imagenFile;
    private File pdfFile;
    private Libro libro; // si es editar, contiene el libro existente

    public void setLibro(Libro l) {
        this.libro = l;
        if(l != null) {
            txtTitulo.setText(l.getTitulo());
            txtAutor.setText(l.getAutor());
            txtGenero.setText(l.getGenero());
            txtISBN.setText(l.getIsbn());
            if(l.getFechaPublicacion() != null) {
                txtFechaPublicacion.setText(l.getFechaPublicacion().toString());
            }
            if(l.getPortadaImg() != null) {
                Image img = ImagenUtils.cargarImagen(l.getPortadaImg());
                imgPortada.setImage(img);
            }
            if(l.getResumenPdf() != null) {
                pdfFile = new File(l.getResumenPdf());
            }
        }
    }

    @FXML
    private void cargarImagen(ActionEvent event) {
        FileChooser fc = new FileChooser();
        fc.setTitle("Seleccionar imagen");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Imágenes", "*.png","*.jpg","*.jpeg"));
        imagenFile = fc.showOpenDialog(btnCargarImagen.getScene().getWindow());
        if(imagenFile != null) {
            Image img = new Image(imagenFile.toURI().toString());
            imgPortada.setImage(img);
        }
    }

    @FXML
    private void cargarPDF(ActionEvent event) {
        FileChooser fc = new FileChooser();
        fc.setTitle("Seleccionar PDF");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF", "*.pdf"));
        pdfFile = fc.showOpenDialog(btnCargarPDF.getScene().getWindow());
    }

    @FXML
    private void guardarLibro(ActionEvent event) {
        try {
            if(txtTitulo.getText().isEmpty() || txtAutor.getText().isEmpty() || txtISBN.getText().isEmpty() || txtFechaPublicacion.getText().isEmpty()) {
                Alert alert = new Alert(Alert.AlertType.WARNING, "Rellena todos los campos obligatorios.");
                alert.show();
                return;
            }

            LocalDate fecha = null;
            try {
                fecha = LocalDate.parse(txtFechaPublicacion.getText());
            } catch (DateTimeParseException e) {
                Alert alert = new Alert(Alert.AlertType.ERROR, "Formato de fecha inválido. Usa YYYY-MM-DD");
                alert.show();
                return;
            }

            LibroDAO libroDAO = new LibroDAO();

            if(libro == null) {
                Libro l = new Libro();
                l.setTitulo(txtTitulo.getText());
                l.setAutor(txtAutor.getText());
                l.setGenero(txtGenero.getText());
                l.setIsbn(txtISBN.getText());
                l.setFechaPublicacion(fecha);
                if(imagenFile != null) l.setPortadaImg(imagenFile.getAbsolutePath());
                if(pdfFile != null) l.setResumenPdf(pdfFile.getAbsolutePath());
                l.setDisponible(true);

                libroDAO.insertar(l);
                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Libro añadido correctamente.");
                alert.show();
            } else {
                libro.setTitulo(txtTitulo.getText());
                libro.setAutor(txtAutor.getText());
                libro.setGenero(txtGenero.getText());
                libro.setIsbn(txtISBN.getText());
                libro.setFechaPublicacion(fecha);
                if(imagenFile != null) libro.setPortadaImg(imagenFile.getAbsolutePath());
                if(pdfFile != null) libro.setResumenPdf(pdfFile.getAbsolutePath());

                libroDAO.editar(libro);
                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Libro editado correctamente.");
                alert.show();
            }

            Stage stage = (Stage) btnGuardar.getScene().getWindow();
            stage.close();

        } catch(Exception e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR, "Error al guardar el libro.");
            alert.show();
        }
    }
}