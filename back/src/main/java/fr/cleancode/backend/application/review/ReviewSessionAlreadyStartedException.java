package fr.cleancode.backend.application.review;

import java.time.LocalDate;

public class ReviewSessionAlreadyStartedException extends RuntimeException {

    public ReviewSessionAlreadyStartedException(LocalDate date) {
        super("Une session de revue existe déjà pour le " + date);
    }
}
