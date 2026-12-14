package fr.cleancode.backend.application.review;

import fr.cleancode.backend.domain.card.ReviewCard;
import fr.cleancode.backend.domain.card.ReviewOutcome;

public record SubmittedReview(ReviewCard card, ReviewOutcome outcome) {
}
