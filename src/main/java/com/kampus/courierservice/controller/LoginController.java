package com.kampus.courierservice.controller;

import java.util.function.Consumer;
import javafx.fxml.FXML;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {
    @FXML private TextField tfUsername;
    @FXML private PasswordField pfPassword;

    private Consumer<String> onLoginBerhasil;

    public void setOnLoginBerhasil(Consumer<String> aksi){
        onLoginBerhasil = aksi;
    }

    @FXML
    private void handleLogin(){
        String username = tfUsername.getText().trim();
        String password = pfPassword.getText();

        if(username.isEmpty() || password.isEmpty()){
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Input Kosong", 
                "Isi username dan password terlebih dahulu."
            );
            return;
        }

        if("admin".equals(username) && "676767".equals(password)){
            handleReset();

            onLoginBerhasil.accept(username);
            return;
        }

        DialogHelper.tampilkanAlert(AlertType.ERROR, "Login Gagal", 
            "Username atau password salah"
        );
    }

    @FXML
    private void handleReset(){
        tfUsername.clear();
        pfPassword.clear();
        tfUsername.requestFocus();
    }
}
