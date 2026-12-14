/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.kampus.courierservice.controller;

import java.util.List;
import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextInputDialog;

/**
 *
 * @author NABIL MUHAMMAD S
 */

public class DialogHelper {

    // 1. Alert Umum (INFORMATION, WARNING, ERROR)
    public static void tampilkanAlert(AlertType tipe, String judul, String header, String pesan) {
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(header);
        alert.setContentText(pesan);
        alert.showAndWait();
    }

    // Overloading ringkas tanpa header
    public static void tampilkanAlert(AlertType tipe, String judul, String pesan) {
        tampilkanAlert(tipe, judul, null, pesan);
    }

    // 2. Alert Confirmation menggunakan Optional <ButtonType>
    public static boolean tampilkanKonfirmasi(String judul, String header, String pesan){
        Alert konfirmasi = new Alert(AlertType.CONFIRMATION);
        konfirmasi.setTitle(judul);
        konfirmasi.setHeaderText(header);
        konfirmasi.setContentText(pesan);

        Optional<ButtonType> hasil = konfirmasi.showAndWait();
        return hasil.isPresent() && hasil.get() == ButtonType.OK;
    }

    // 3. TextInputDialog menggunakan Optional <String>
    public static Optional<String> tampilkanInputTeks(String judul, String header, String prompt, String nilaiDefault){
        TextInputDialog dialog = new TextInputDialog(nilaiDefault);
        dialog.setTitle(judul);
        dialog.setHeaderText(header);
        dialog.setContentText(prompt);
        return dialog.showAndWait();
    }


    // 4. ChoiceDialog <T> menggunakan Optional <T>
    public static <T> Optional<T> tampilkanPilihan(String judul, String header, String prompt, T nilaiDefault, List<T> opsi){
        ChoiceDialog<T> dialog = new ChoiceDialog<>(nilaiDefault, opsi);
        dialog.setTitle(judul);
        dialog.setHeaderText(header);
        dialog.setContentText(prompt);
        return dialog.showAndWait();
    }

    public static void tampilkanDetailPaket(String judul, String header, String pesan){
        TextArea isi = new TextArea(pesan);

        isi.setEditable(false);
        isi.setPrefColumnCount(60);
        isi.setPrefRowCount(15);
        isi.setStyle("-fx-font-family: 'Monospaced';");

        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle(judul);
        alert.setHeaderText(header);
        alert.getDialogPane().setContent(isi);
        alert.showAndWait();
    }

}