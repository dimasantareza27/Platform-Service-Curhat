package com.mycompany.serviscurhat;

import java.util.ArrayList;


/** Pendamping/pemberi rating. Setara Dosen pada materi (Aggregation, Association, Exception, Overloading). */
public class Konselor extends Pengguna implements Berinteraksi, Penilai {
    private static final long serialVersionUID = 1L;

    private String spesialisasi;
    private ArrayList<TopikKonseling> daftarTopik; // Aggregation

    public Konselor(String nama, String spesialisasi) {
        super(nama);
        this.spesialisasi = spesialisasi;
        this.daftarTopik = new ArrayList<>();
    }

    @Override
    public String getPeran() {
        return "Konselor " + spesialisasi;
    }

    @Override
    public void lakukanAktivitas() {
        System.out.println(nama + " sedang mendampingi sesi " + spesialisasi + ".");
    }

    @Override
    public void tampilkanJadwal() {
        System.out.println("Jadwal " + nama + ": Senin, 08.00 - 10.00");
    }

    public void tambahTopik(TopikKonseling topik) {
        daftarTopik.add(topik);
    }

    public void tampilkanTopik() {
        System.out.println("=== TOPIK KONSELING ===");
        if (daftarTopik.isEmpty()) {
            System.out.println("Belum ada topik.");
            return;
        }
        for (TopikKonseling t : daftarTopik) {
            System.out.println("- " + t.getNama() + " (" + t.getDurasiMenit() + " menit)");
        }
    }

    // Association
    public void mendampingi(Penulis penulis) {
        System.out.println(nama + " mendampingi " + penulis.getNama());
    }

    @Override
    public void beriRating(String namaPenulis, int rating) throws RatingTidakValidException {
        if (rating < RATING_MINIMAL || rating > RATING_MAKSIMAL) {
            throw new RatingTidakValidException("Rating " + rating + " tidak valid. Harus antara "
                    + RATING_MINIMAL + " dan " + RATING_MAKSIMAL + ".");
        }
        System.out.println(nama + " memberi rating " + rating + " kepada " + namaPenulis);
    }

    // Overloading
    public void beriRating(String namaPenulis, int rating, String catatan) throws RatingTidakValidException {
        beriRating(namaPenulis, rating);
        System.out.println("Catatan: " + catatan);
    }
}
