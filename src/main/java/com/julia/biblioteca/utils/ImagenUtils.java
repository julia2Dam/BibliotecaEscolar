package com.julia.biblioteca.utils;

import javafx.scene.image.Image;
import java.io.File;

/**
 * Utilidad para cargar imágenes. 
 * Muy útil para mostrar las portadas de los libros en el ImageView de JavaFX.
 */
public class ImagenUtils {

    /**
     * Carga una imagen desde una ruta de disco.
     * TRUCO : JavaFX no lee rutas "C:\fotos\img.jpg" directamente, 
     * necesita que las convirtamos a formato URI.
     */
    public static Image cargarImagen(String ruta) {
        // Control de errores: si la base de datos devuelve una ruta vacía, no hacemos nada
        if (ruta == null || ruta.isEmpty()) {
            return null;
        }

        try {
            File file = new File(ruta);
            if (file.exists()) {
                // file.toURI().toString() convierte la ruta en algo tipo "file:/C:/..."
                // que es lo que el constructor de Image de JavaFX necesita.
                return new Image(file.toURI().toString());
            } else {
                System.out.println("LOG: El archivo de imagen no existe en: " + ruta);
            }
        } catch (Exception e) {
            // Usamos un catch genérico para que un error en una foto no cierre la App entera
            System.err.println("Error al cargar la imagen: " + e.getMessage());
        }
        
        return null;
    }
}