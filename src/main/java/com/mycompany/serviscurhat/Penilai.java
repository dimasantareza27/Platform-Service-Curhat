package com.mycompany.serviscurhat;

/** Kontrak pemberi rating. Setara dengan interface Penilai pada materi. */
public interface Penilai {
    int RATING_MINIMAL = 1;
    int RATING_MAKSIMAL = 5;

    void beriRating(String namaPenulis, int rating) throws RatingTidakValidException;
}
