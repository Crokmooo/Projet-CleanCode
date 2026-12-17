package fr.cleancode.backend.infrastructure.rest.review;

import fr.cleancode.backend.application.review.StartedReviewSession;
import fr.cleancode.backend.infrastructure.rest.card.CardResponse;

import java.time.LocalDate;
import java.util.List;

public record ReviewSessionResponse(LocalDate date, List<CardResponse> cards) {

    static ReviewSessionResponse from(StartedReviewSession session) {
        return new ReviewSessionResponse(session.date(), session.cards().stream().map(CardResponse::from).toList());
    }
}
