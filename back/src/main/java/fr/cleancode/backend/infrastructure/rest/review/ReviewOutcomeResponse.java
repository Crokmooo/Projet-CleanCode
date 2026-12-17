package fr.cleancode.backend.infrastructure.rest.review;

import fr.cleancode.backend.application.review.SubmittedReview;
import fr.cleancode.backend.domain.level.Level;
import fr.cleancode.backend.infrastructure.rest.card.CardResponse;

public record ReviewOutcomeResponse(CardResponse card, EvaluationResponse evaluation, Level previousLevel, boolean waived) {

    static ReviewOutcomeResponse from(SubmittedReview review) {
        return new ReviewOutcomeResponse(
                CardResponse.from(review.card()),
                EvaluationResponse.from(review.outcome().evaluation()),
                review.outcome().previousLevel(),
                review.outcome().waived());
    }
}
