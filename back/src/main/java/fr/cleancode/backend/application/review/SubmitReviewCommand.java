package fr.cleancode.backend.application.review;

import fr.cleancode.backend.domain.card.CardId;

import java.math.BigDecimal;

public record SubmitReviewCommand(CardId cardId, BigDecimal measuredValue, boolean forceConformity) {
}
