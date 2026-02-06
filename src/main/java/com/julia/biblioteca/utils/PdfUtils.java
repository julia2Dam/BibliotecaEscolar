/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.julia.biblioteca.utils;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;

public class PdfUtils {
    public static void abrirPdf(String ruta) {
        try {
            File file = new File(ruta);
            if(file.exists()) {
                Desktop.getDesktop().open(file);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
