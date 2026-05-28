package com.julia.biblioteca.controladores;

import javafx.fxml.FXML;
import javafx.scene.control.*;

public class LoginController {

    @FXML private TextField txtUsuario;
    @FXML private PasswordField txtPassword;
    @FXML private TextField txtPasswordVisible;
    @FXML private CheckBox chkMostrar;
    @FXML private Label lblError;

    @FXML
    public void initialize() {

        // Oculto el campo visible al inicio
        txtPasswordVisible.setVisible(false);
        txtPasswordVisible.setManaged(false);

        // Sincronización simple (sin cosas raras)
        txtPasswordVisible.textProperty().addListener((obs, oldVal, newVal) -> {
            if (txtPasswordVisible.isVisible()) {
                txtPassword.setText(newVal);
            }
        });

        txtPassword.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!txtPasswordVisible.isVisible()) {
                txtPasswordVisible.setText(newVal);
            }
        });
    }

    @FXML
    private void manejarMostrarPassword() {

        boolean mostrar = chkMostrar.isSelected();

        if (mostrar) {
            txtPasswordVisible.setText(txtPassword.getText());
        } else {
            txtPassword.setText(txtPasswordVisible.getText());
        }

        txtPasswordVisible.setVisible(mostrar);
        txtPasswordVisible.setManaged(mostrar);

        txtPassword.setVisible(!mostrar);
        txtPassword.setManaged(!mostrar);
    }

    @FXML
    private void login() {

        String user = txtUsuario.getText();
        String pass = txtPassword.getText();

        if (user.isEmpty() || pass.isEmpty()) {
            lblError.setText("Rellena todos los campos");
            return;
        }

        if (user.equals("admin") && pass.equals("1234")) {
            lblError.setText("");
            System.out.println("LOGIN OK ADMIN");

        } else {
            lblError.setText("Usuario o contraseña incorrectos");
        }
    }
}