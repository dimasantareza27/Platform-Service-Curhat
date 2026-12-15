package com.mycompany.serviscurhat;

/** Penulis curhatan. Setara Mahasiswa pada materi (Encapsulation + Inheritance + Composition). */
public class Penulis extends Pengguna implements Berinteraksi {
    private static final long serialVersionUID = 1L;

    protected String kodeAnonim;
    protected String asal;
    private int umur;
    private final ProfilAnonim profil; // Composition

    public Penulis(String nama, String kodeAnonim, String asal, int umur) {
        super(nama);
        this.kodeAnonim = kodeAnonim;
        this.asal = asal;
        setUmur(umur);
        this.profil = new ProfilAnonim(kodeAnonim);
    }

    @Override
    public String getPeran() {
        return "Penulis Curhat (" + asal + ")";
    }

    @Override
    public void lakukanAktivitas() {
        System.out.println(nama + " sedang menulis curhatan.");
    }

    public void tampilkanData() {
        System.out.println("=== DATA PENULIS ===");
        System.out.println("Nama        : " + nama);
        System.out.println("Kode Anonim : " + kodeAnonim);
        System.out.println("Asal        : " + asal);
        System.out.println("Umur        : " + umur);
        System.out.println("Peran       : " + getPeran());
    }

    public void menulis() {
        System.out.println(nama + " sedang menuangkan isi hati.");
    }

    public void tampilkanProfil() {
        profil.tampilkanProfil();
    }

    public String getKodeAnonim() {
        return kodeAnonim;
    }

    public void setKodeAnonim(String kodeAnonim) {
        this.kodeAnonim = kodeAnonim;
    }

    public String getAsal() {
        return asal;
    }

    public void setAsal(String asal) {
        this.asal = asal;
    }

    public int getUmur() {
        return umur;
    }

    public void setUmur(int umur) {
        if (umur > 0) {
            this.umur = umur;
        } else {
            this.umur = 0;
            System.out.println("Peringatan: umur harus lebih dari 0. Umur diset ke 0.");
        }
    }
}
