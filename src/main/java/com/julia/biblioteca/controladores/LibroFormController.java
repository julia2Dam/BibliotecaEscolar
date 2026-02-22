package com.julia.biblioteca.controladores;

import com.julia.biblioteca.dao.LibroDAO;
import com.julia.biblioteca.modelo.Libro;
import com.julia.biblioteca.utils.ImagenUtils;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

public class LibroFormController {

    @FXML private TextField txtTitulo, txtAutor, txtGenero, txtISBN, txtFechaPublicacion;
    @FXML private Button btnGuardar, btnCargarPDF; 
    @FXML private ImageView imgPortada;

    private File imagenFile; 
    private File pdfFile;    
    private Libro libro; // OBJETO ÚNICO: null = Nuevo | con datos = Editar

    /**
     * MÉTODO CLAVE: Recibe el objeto desde el AdminController.
     * Si el objeto viene vacío, el formulario se queda en blanco para "Añadir".
     */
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
                imgPortada.setImage(ImagenUtils.cargarImagen(l.getPortadaImg()));
            }
        }
    }

    /**
     * GESTIÓN DE ARCHIVOS: Selección de imagen.
     */
    @FXML
    private void handleCargarImagen(ActionEvent event) {
        FileChooser fc = new FileChooser();
        fc.setTitle("Seleccionar Imagen");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Imágenes", "*.png", "*.jpg", "*.jpeg"));
        imagenFile = fc.showOpenDialog(btnGuardar.getScene().getWindow());
        if(imagenFile != null) {
            imgPortada.setImage(new Image(imagenFile.toURI().toString()));
        }
    }

    /**
     * GESTIÓN DE ARCHIVOS: Selección de PDF.
     */
    @FXML
    private void handleCargarArchivo(ActionEvent event) {
        FileChooser fc = new FileChooser();
        fc.setTitle("Seleccionar PDF");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF", "*.pdf"));
        pdfFile = fc.showOpenDialog(btnGuardar.getScene().getWindow());
    }

    /**
     * OPERACIÓN PRINCIPAL: Guarda los cambios en la BD.
     * El 'if(this.libro == null)' decide si llama a INSERT o a EDITAR.
     */
    @FXML
    private void handleGuardar(ActionEvent event) {
        try {
            // 1. VALIDACIÓN: Evita campos vacíos en campos obligatorios
            if(txtTitulo.getText().isEmpty() || txtISBN.getText().isEmpty()) {
                mostrarAlerta("Validación", "Rellena los campos obligatorios.", Alert.AlertType.WARNING);
                return;
            }

            // 2. CONVERSIÓN: String a LocalDate (formato AAAA-MM-DD)
            LocalDate fecha;
            try {
                fecha = LocalDate.parse(txtFechaPublicacion.getText());
            } catch (DateTimeParseException e) {
                mostrarAlerta("Error", "Fecha inválida. Usa: AAAA-MM-DD", Alert.AlertType.ERROR);
                return;
            }

            LibroDAO dao = new LibroDAO();
            
            // 3. LÓGICA DE PERSISTENCIA:
            if(this.libro == null) {
                // Si es nuevo: Instanciamos, mapeamos datos y llamamos al INSERT
                this.libro = new Libro();
                this.libro.setDisponible(true); 
                mapearYCopiarArchivos(this.libro, fecha);
                dao.insertar(this.libro);
            } else {
                // Si ya existe: Mapeamos los nuevos datos sobre el objeto y llamamos al EDITAR
                mapearYCopiarArchivos(this.libro, fecha);
                dao.editar(this.libro);
            }
            
            // 4. CIERRE: Cierra la ventana modal automáticamente tras guardar
            ((Stage) btnGuardar.getScene().getWindow()).close();
            
        } catch(Exception e) {
            e.printStackTrace();
            mostrarAlerta("BD Error", "Error al guardar el registro.", Alert.AlertType.ERROR);
        }
    }

    /**
     * UTILIDAD: Traspasa los datos de los TextFields al objeto Libro y copia archivos.
     * Centraliza el proceso para no repetir código en Insertar y Editar.
     */
    private void mapearYCopiarArchivos(Libro l, LocalDate fecha) {
        l.setTitulo(txtTitulo.getText());
        l.setAutor(txtAutor.getText());
        l.setGenero(txtGenero.getText());
        l.setIsbn(txtISBN.getText());
        l.setFechaPublicacion(fecha);

        // LÓGICA DE COPIA FÍSICA: Guarda una copia local del archivo seleccionado
        if (imagenFile != null) {
            try {
                File carpeta = new File("portadas");
                if (!carpeta.exists()) carpeta.mkdir(); // Crea la carpeta si no existe
                File destino = new File(carpeta, imagenFile.getName());
                Files.copy(imagenFile.toPath(), destino.toPath(), StandardCopyOption.REPLACE_EXISTING);
                l.setPortadaImg("portadas/" + imagenFile.getName()); // Guarda la RUTA en el objeto
            } catch (Exception e) { e.printStackTrace(); }
        }

        if (pdfFile != null) {
            try {
                File carpetaPdf = new File("resumenes");
                if (!carpetaPdf.exists()) carpetaPdf.mkdir();
                File destinoPdf = new File(carpetaPdf, pdfFile.getName());
                Files.copy(pdfFile.toPath(), destinoPdf.toPath(), StandardCopyOption.REPLACE_EXISTING);
                l.setResumenPdf("resumenes/" + pdfFile.getName());
            } catch (Exception e) { e.printStackTrace(); }
        }
    }

    private void mostrarAlerta(String t, String c, Alert.AlertType tipo) {
        Alert a = new Alert(tipo);
        a.setTitle(t);
        a.setHeaderText(null);
        a.setContentText(c);
        a.show();
    }
}