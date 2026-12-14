/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.kampus.courierservice.model;

import java.io.Serializable;

/**
 *
 * @author NABIL MUHAMMAD S
 */

// Composition
public class GudangEkspedisi implements Serializable{
    private static final long serialVersionUID = 1L;
    private String namaGudang;
    private int luasGudang;
    private int kapasitasGudang;
    
    public GudangEkspedisi(String namaGudang, int luasGudang, int kapasitasGudang){
        this.namaGudang = namaGudang;
        this.luasGudang = luasGudang;
        this.kapasitasGudang = kapasitasGudang;
    }
    
    public void informasiGudang(){
        System.out.println("-----> [" + this.namaGudang + "]" + " [Luas : " + this.luasGudang + " m2] [Kapasitas : " + this.kapasitasGudang + "] <-----");
    }
}