package com.mycompany.serviscurhat;

import java.io.Serializable;

/**
 * Abstraksi semua pihak di platform (Penulis, Konselor, ...).
 * Setara dengan Civitas pada materi.
 */
public abstract class Pengguna implements Serializable {
    private static final long serialVersionUID = 1L;

    protected String nama;

    public Pengguna(String nama) {
        this.nama = nama;
    }

    public String getNama() {
        return nama;
    }

    public void tampilkanIdentitas() {
        System.out.println("Nama : " + nama);
        System.out.println("Peran : " + getPeran());
    }

    public abstract String getPeran();
}
