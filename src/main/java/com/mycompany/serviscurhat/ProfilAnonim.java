package com.mycompany.serviscurhat;

import java.io.Serializable;

/** Relasi Composition: dibuat dan dimiliki oleh Penulis. Setara KartuTandaMahasiswa. */
public class ProfilAnonim implements Serializable {
    private static final long serialVersionUID = 1L;

    private String kodeAnonim;

    public ProfilAnonim(String kodeAnonim) {
        this.kodeAnonim = kodeAnonim;
        System.out.println("Profil anonim dengan kode " + kodeAnonim + " diterbitkan.");
    }

    public String getKodeAnonim() {
        return kodeAnonim;
    }

    public void tampilkanProfil() {
        System.out.println("=== PROFIL ANONIM ===");
        System.out.println("Kode Anonim : " + kodeAnonim);
    }
}
