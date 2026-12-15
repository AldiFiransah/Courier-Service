/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.kampus.courierservice;
import java.io.Serializable;

/**
 *
 * @author NABIL MUHAMMAD S
 */

// Entitas Mandiri - Aggregation
// Wajib implements Serializable agar bisa tersimpan ke memory

public class Pelanggan implements Serializable{
    private String idPelanggan;
    private String namaPelanggan;

    private String alamatPelanggan;
    private String emailPelanggan;

    private static final long serialVersionUID = 1L;
    
    // Constructor lama tetap dipertahankan (Overloading)
    public Pelanggan(String idPelanggan, String namaPelanggan){
        this(idPelanggan, namaPelanggan, "-", "-");
    }
    public Pelanggan(String idPelanggan, String namaPelanggan, String emailPelanggan, String alamatPelanggan){
        this.idPelanggan = idPelanggan;
        this.namaPelanggan = namaPelanggan;
        this.emailPelanggan = emailPelanggan;
        this.alamatPelanggan = alamatPelanggan;
    }
    
    public String getIdPelanggan(){return this.idPelanggan;}
    public String getNamaPelanggan(){return this.namaPelanggan;}
    
    public String getEmailPelanggan(){
        if(emailPelanggan == null){
            return "-";
        }   
        return this.emailPelanggan;
    }

    public String getAlamatPelanggan(){
        if(alamatPelanggan == null){
            return "-";
        }
        return this.alamatPelanggan;
    }

}
