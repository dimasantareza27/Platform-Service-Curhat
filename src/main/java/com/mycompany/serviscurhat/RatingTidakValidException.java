package com.mycompany.serviscurhat;

/** Checked exception untuk rating di luar rentang. */
public class RatingTidakValidException extends Exception {
    private static final long serialVersionUID = 1L;

    public RatingTidakValidException(String pesan) {
        super(pesan);
    }
}
