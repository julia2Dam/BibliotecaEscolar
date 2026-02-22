package com.julia.biblioteca.main;

import com.julia.biblioteca.modelo.Usuario;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {

    private static Scene scene;
    private static Usuario usuarioLogueado;  // Almacena el usuario que hace login

    //INICIO DE LA APP: Configura la primera ventana (Login)
    @Override
    public void start(Stage stage) throws IOException {
        scene = new Scene(loadFXML("login"), 800, 600);
        stage.setScene(scene);
        stage.setTitle("Acceso al Sistema");
        stage.show();
    }

    /**
     * NAVEGACIÓN: Este método es el que usarás en el Login para pasar al Menú.
     * Ejemplo: App.setRoot("menu_principal", "Panel de Control");
     */
    public static void setRoot(String fxml, String titulo) throws IOException {
        scene.setRoot(loadFXML(fxml));
        Stage stage = (Stage) scene.getWindow();
        stage.setTitle(titulo);
        stage.sizeToScene(); 
        stage.centerOnScreen(); // Añadido: ayuda a que la nueva ventana no salga desplazada
    }

    /**
     * CARGADOR DE FXML: 
     * MUCHO CUIDADO con la ruta "/com/julia/biblioteca/fxml/". 
     * Si mueves los archivos de carpeta, el programa no arrancará.
     */
    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource("/com/julia/biblioteca/fxml/" + fxml + ".fxml"));
        return fxmlLoader.load();
    }

    // MÉTODOS DE SESIÓN: Imprescindibles para filtrar qué ve cada usuario
    public static Usuario getUsuarioLogueado() { return usuarioLogueado; }
    public static void setUsuarioLogueado(Usuario u) { usuarioLogueado = u; }

    public static void main(String[] args) {
        launch();
    }
}