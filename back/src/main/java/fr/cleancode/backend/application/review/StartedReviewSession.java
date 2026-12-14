package fr.cleancode.backend.application.review;

import fr.cleancode.backend.domain.card.ReviewCard;

import java.time.LocalDate;
import java.util.List;

public record StartedReviewSession(LocalDate date, List<ReviewCard> cards) {
}
