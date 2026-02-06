package com.julia.biblioteca.controladores;

import com.julia.biblioteca.dao.UsuarioDAO;
import com.julia.biblioteca.modelo.Usuario;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.fxml.FXMLLoader;

public class LoginController {

    @FXML private TextField txtUsuario;
    @FXML private PasswordField txtPassword;
    @FXML private Button btnLogin;
    @FXML private Label lblError;

    private UsuarioDAO usuarioDAO = new UsuarioDAO();

    @FXML
    private void login(ActionEvent event) {
        String usuarioText = txtUsuario.getText();
        // Para examen no validamos password, solo usuario
        Usuario u = usuarioDAO.login(usuarioText);
        if(u != null) {
            try {
                Stage stage = (Stage) btnLogin.getScene().getWindow();
                stage.close();

                FXMLLoader loader;
                if(u.getRol().equalsIgnoreCase("admin")) {
                    loader = new FXMLLoader(getClass().getResource("/com/julia/biblioteca/fxml/admin.fxml"));
                } else {
                    loader = new FXMLLoader(getClass().getResource("/com/julia/biblioteca/fxml/estudiante.fxml"));
                }

                Stage newStage = new Stage();
                newStage.setScene(new Scene(loader.load()));
                newStage.setTitle("Biblioteca Escolar - " + u.getRol());
                newStage.show();

            } catch(Exception e) {
                e.printStackTrace();
            }
        } else {
            lblError.setText("Usuario no encontrado");
        }
    }
}
