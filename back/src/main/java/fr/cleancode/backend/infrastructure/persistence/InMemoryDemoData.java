package fr.cleancode.backend.infrastructure.persistence;

import fr.cleancode.backend.domain.card.CardDefinition;
import fr.cleancode.backend.domain.card.CardId;
import fr.cleancode.backend.domain.card.ModulePath;
import fr.cleancode.backend.domain.card.ReviewCard;
import fr.cleancode.backend.domain.card.Tag;
import fr.cleancode.backend.domain.metric.Measure;
import fr.cleancode.backend.domain.metric.MetricCode;
import fr.cleancode.backend.domain.metric.Threshold;
import fr.cleancode.backend.domain.user.OwnerId;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.stream.Collectors;

public final class InMemoryDemoData {

    private InMemoryDemoData() {
    }

    public static List<ReviewCard> cardsOf(OwnerId owner, LocalDate today) {
        ReviewCard reviewedYesterday = card(owner, "src/payment/PaymentGateway.ts", MetricCode.FUNCTION_LENGTH, "30", "back", "legacy");
        reviewedYesterday.review(new Measure(new BigDecimal("25")), today.minusDays(1));
        ReviewCard reviewedTwoDaysAgo = card(owner, "src/cart/CartPage.tsx", MetricCode.PARAMETER_COUNT, "4", "front");
        reviewedTwoDaysAgo.review(new Measure(new BigDecimal("3")), today.minusDays(2));
        return List.of(
                card(owner, "src/order/OrderService.ts", MetricCode.CYCLOMATIC_COMPLEXITY, "10", "back", "domain"),
                card(owner, "src/order/OrderController.ts", MetricCode.TEST_COVERAGE, "80", "back", "api"),
                reviewedYesterday,
                reviewedTwoDaysAgo,
                card(owner, "src/shared/formatters.ts", MetricCode.DUPLICATION_RATE, "5", "front", "shared"));
    }

    private static ReviewCard card(OwnerId owner, String module, MetricCode metric, String threshold, String... tags) {
        CardDefinition definition = new CardDefinition(
                new ModulePath(module),
                metric,
                new Threshold(new BigDecimal(threshold)),
                Arrays.stream(tags).map(Tag::new).collect(Collectors.toCollection(LinkedHashSet::new)));
        return ReviewCard.create(CardId.generate(), owner, definition);
    }
}
