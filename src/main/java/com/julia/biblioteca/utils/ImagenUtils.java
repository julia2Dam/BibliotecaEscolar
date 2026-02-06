/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.julia.biblioteca.utils;

import javafx.scene.image.Image;
import java.io.File;

public class ImagenUtils {
    public static Image cargarImagen(String ruta) {
        File file = new File(ruta);
        if(file.exists()) {
            return new Image(file.toURI().toString());
        }
        return null;
    }
}
