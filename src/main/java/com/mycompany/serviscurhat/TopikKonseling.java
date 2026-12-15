package com.mycompany.serviscurhat;

import java.io.Serializable;

/** Topik yang bisa didampingi Konselor (Aggregation). Setara MataKuliah. */
public class TopikKonseling implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nama;
    private int durasiMenit;

    public TopikKonseling(String nama, int durasiMenit) {
        this.nama = nama;
        this.durasiMenit = durasiMenit;
    }

    public String getNama() {
        return nama;
    }

    public int getDurasiMenit() {
        return durasiMenit;
    }
}
