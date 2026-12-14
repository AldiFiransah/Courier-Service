/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package com.kampus.courierservice;

import com.kampus.courierservice.controller.DashboardController;
import com.kampus.courierservice.controller.DialogHelper;
import com.kampus.courierservice.controller.LoginController;
import com.kampus.courierservice.model.SistemEkspedisi;
import java.io.IOException;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;

/**
 *
 * @author NABIL MUHAMMAD S
 */

public class MainApp extends Application {
    private Stage stage;
    private Scene sceneLogin;
    private SistemEkspedisi ngawiHub;

    @Override
    public void start(Stage primaryStage){
        stage = primaryStage;

        ngawiHub = new SistemEkspedisi("NGAWI HUB");

        try {
            ngawiHub.muatFile();

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/kampus/courierservice/view/LoginView.fxml"));

            Parent root = loader.load();

            LoginController controller = loader.getController();
            controller.setOnLoginBerhasil(this::bukaDashboard);

            sceneLogin = new Scene(root);
        } catch (IOException | ClassNotFoundException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal membuka Aplikasi",
            e.getMessage());
            Platform.exit();
            return;
        }

        stage.setOnCloseRequest(event -> {
            boolean setuju = DialogHelper.tampilkanKonfirmasi("Konfirmasi keluar", 
                "Simpan dan Tutup", "Simpan data lalu tutup aplikasi?"
            );

            if(!setuju){
                event.consume();
                return;
            }

            try {
                ngawiHub.simpanFile();
            } catch (IOException e) {
                event.consume();
                DialogHelper.tampilkanAlert(AlertType.ERROR,
                    "Gagal Menyimpan", e.getMessage()
                );
            }
        });
        tampilkanLogin();
        stage.show();
        stage.centerOnScreen();
    }

    private void tampilkanLogin(){
        stage.setMinWidth(420);
        stage.setMinHeight(320);
        stage.setTitle("NGAWI HUB - Login Administrator");
        stage.setScene(sceneLogin);
        stage.setResizable(false);
        stage.sizeToScene();
    }

    private void bukaDashboard(String namaAdmin){
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/kampus/courierservice/view/DashboardView.fxml"));

            Parent root = loader.load();

            DashboardController controller = loader.getController();

            controller.initData(ngawiHub, namaAdmin, this::tampilkanLogin);

            Scene sceneDashboard = new Scene(root, 980, 680);

            sceneDashboard.setOnKeyPressed(event -> {
                if(event.isControlDown() && event.getCode() == KeyCode.S){
                    controller.handleSimpanData();
                    event.consume();
                }
            });

            stage.setTitle(ngawiHub.getNamaEkspedisi() + " - Dashboard");
            stage.setScene(sceneDashboard);
            stage.setResizable(true);
            stage.setMinWidth(900);
            stage.setMinHeight(620);
            stage.sizeToScene();
            stage.centerOnScreen();

        } catch (IOException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal membuka dashboard", e.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}