package com.julia.biblioteca.utils;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;

/**
 * Utilidad para abrir archivos PDF.
 * Usa la aplicación predeterminada del sistema (Adobe, Chrome, etc.).
 */
public class PdfUtils {

    /**
     * Abre un PDF desde una ruta.
     * CUIDADO: Desktop.getDesktop().open(file) solo funciona si el sistema operativo 
     * tiene una aplicación asociada para archivos .pdf.
     */
    public static void abrirPdf(String ruta) {
        // Control de nulidad: Evita que el programa explote si el libro no tiene PDF
        if (ruta == null || ruta.isEmpty()) {
            System.out.println("LOG: No hay ruta de PDF definida.");
            return;
        }

        try {
            File file = new File(ruta);
            
            // Verificamos existencia física antes de intentar abrir
            if (file.exists()) {
                // TRUCO : Comprobar si Desktop es compatible con el equipo actual
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(file);
                } else {
                    System.err.println("ERROR: El sistema no soporta la apertura automática de archivos.");
                }
            } else {
                System.err.println("ERROR: Archivo no encontrado en: " + ruta);
            }
        } catch (IOException e) {
            // Capturamos el error si el archivo está bloqueado o no hay permisos
            System.err.println("Error al intentar abrir el PDF: " + e.getMessage());
        }
    }
}