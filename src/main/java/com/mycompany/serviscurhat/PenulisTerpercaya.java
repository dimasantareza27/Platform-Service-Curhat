package com.mycompany.serviscurhat;

/** Penulis dengan badge reputasi. Setara MahasiswaBeasiswa pada materi. */
public class PenulisTerpercaya extends Penulis {
    private static final long serialVersionUID = 1L;

    private String jenisBadge;
    private int poinReputasi;

    public PenulisTerpercaya(String nama, String kodeAnonim, String asal, int umur,
                             String jenisBadge, int poinReputasi) {
        super(nama, kodeAnonim, asal, umur);
        this.jenisBadge = jenisBadge;
        this.poinReputasi = poinReputasi;
    }

    public String getJenisBadge() {
        return jenisBadge;
    }

    public void setJenisBadge(String jenisBadge) {
        this.jenisBadge = jenisBadge;
    }

    public int getPoinReputasi() {
        return poinReputasi;
    }

    public void setPoinReputasi(int poinReputasi) {
        this.poinReputasi = poinReputasi;
    }

    public void tampilkanBadge() {
        System.out.println("Badge          : " + jenisBadge);
        System.out.println("Poin Reputasi  : " + poinReputasi);
    }

    @Override
    public void tampilkanData() {
        super.tampilkanData();
        tampilkanBadge();
    }

    @Override
    public String getPeran() {
        return super.getPeran() + " - Badge " + jenisBadge;
    }
}
