package fr.cleancode.backend.infrastructure.rest.review;

import fr.cleancode.backend.application.review.SubmitReviewCommand;
import fr.cleancode.backend.domain.card.CardId;

import java.math.BigDecimal;

public record ReviewRequest(BigDecimal measuredValue, Boolean forceConformity) {

    SubmitReviewCommand toCommand(CardId cardId) {
        return new SubmitReviewCommand(cardId, measuredValue, Boolean.TRUE.equals(forceConformity));
    }
}
