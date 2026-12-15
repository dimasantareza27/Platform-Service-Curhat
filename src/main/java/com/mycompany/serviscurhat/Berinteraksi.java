package com.mycompany.serviscurhat;

/** Kontrak aktivitas di platform. Setara dengan interface Akademik pada materi. */
public interface Berinteraksi {
    void lakukanAktivitas();

    default void tampilkanJadwal() {
        System.out.println("Jadwal sesi belum ditentukan.");
    }
}
