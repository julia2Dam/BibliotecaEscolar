package com.julia.biblioteca.controladores;

import com.julia.biblioteca.modelo.Usuario;
import com.julia.biblioteca.main.App;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;

public class LoginController {

    // Componentes vinculados al archivo FXML
    @FXML private TextField txtUsuario;
    @FXML private PasswordField txtPassword;
    @FXML private TextField txtPasswordVisible; // Campo auxiliar para ver la clave
    @FXML private CheckBox chkMostrar;           // Interruptor de visibilidad
    @FXML private Button btnLogin;
    @FXML private Label lblError;

    //Se ejecuta automáticamente al cargar la vista FXML.
    @FXML
    public void initialize() {
        // Enlazamos los textos de ambos campos: si escribes en uno, se refleja en el otro
        txtPasswordVisible.textProperty().bindBidirectional(txtPassword.textProperty());
        
        // Estado inicial: solo se ve el PasswordField
        txtPasswordVisible.setVisible(false);
        txtPasswordVisible.setManaged(false);
        
    }

    //Intercambia la visibilidad de los campos de contraseña.
    @FXML
    private void manejarMostrarPassword(ActionEvent event) {
        boolean mostrar = chkMostrar.isSelected();
        
        // Si 'mostrar' es true, activamos el TextField y ocultamos el PasswordField
        txtPasswordVisible.setVisible(mostrar);
        txtPasswordVisible.setManaged(mostrar);
        
        txtPassword.setVisible(!mostrar);
        txtPassword.setManaged(!mostrar);
    }

    //Lógica principal de acceso.
    @FXML
    private void login(ActionEvent event) {
        String userText = txtUsuario.getText();
        String passText = txtPassword.getText();
        
        Usuario u = null;

        if (userText.equalsIgnoreCase("admin") && passText.equals("1234")) {
            u = new Usuario();
            u.setNombre("Admin de Prueba");
            u.setRol("admin");
            
        } else if (userText.equalsIgnoreCase("usuario") && passText.equals("1234")) {
            u = new Usuario();
            u.setNombre("Estudiante de Prueba");
            u.setRol("estudiante");
        }

        // Si las credenciales coinciden con alguno de los casos anteriores
        if(u != null) {
            try {
                // Guardamos el usuario logueado en la clase principal (Sesión)
                App.setUsuarioLogueado(u);

                // Carga de vista según rol
                String nombreArchivo;
                if (u.getRol().equals("admin")) {
                    nombreArchivo = "admin.fxml";
                } else {
                    nombreArchivo = "estudiante.fxml";
                }
                
                // CARGAR NUEVA VISTA
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/julia/biblioteca/fxml/" + nombreArchivo));
                
                // CAMBIAR ESCENA
                Stage stage = (Stage) btnLogin.getScene().getWindow();
                stage.getScene().setRoot(loader.load());
                
                stage.setTitle("Biblioteca - " + u.getRol().toUpperCase());
                stage.centerOnScreen();

            } catch(Exception e) {
                lblError.setText("Error al cargar la pantalla de " + u.getRol());
                e.printStackTrace();
            }
        } else {
            // Mensaje de error si no es admin/1234 ni usuario/1234
            lblError.setText("Usuario o contraseña incorrectos.");
            lblError.setStyle("-fx-text-fill: red;");
        }
    }
}