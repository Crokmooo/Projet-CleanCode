package fr.cleancode.backend.infrastructure.rest.card;

import fr.cleancode.backend.domain.card.ReviewCard;
import fr.cleancode.backend.domain.card.Tag;
import fr.cleancode.backend.domain.level.Level;
import fr.cleancode.backend.domain.metric.MetricCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record CardResponse(
        UUID id,
        String module,
        MetricCode metric,
        BigDecimal threshold,
        List<String> tags,
        Level level,
        LocalDate lastReviewDate) {

    public static CardResponse from(ReviewCard card) {
        return new CardResponse(
                card.id().value(),
                card.module().value(),
                card.metric(),
                card.threshold().value(),
                card.tags().stream().map(Tag::value).toList(),
                card.level(),
                card.lastReviewDate().orElse(null));
    }
}
