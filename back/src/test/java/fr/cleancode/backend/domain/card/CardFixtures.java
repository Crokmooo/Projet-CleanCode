package fr.cleancode.backend.domain.card;

import fr.cleancode.backend.domain.metric.MetricCode;
import fr.cleancode.backend.domain.user.OwnerId;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;

import static fr.cleancode.backend.domain.metric.MetricValues.thresholdOf;

public final class CardFixtures {

    private static final ModulePath MODULE = new ModulePath("src/order/OrderService.ts");

    private CardFixtures() {
    }

    public static CardDefinition definitionOf(MetricCode metric, String threshold, String... tags) {
        Set<Tag> cardTags = Arrays.stream(tags).map(Tag::new).collect(Collectors.toCollection(LinkedHashSet::new));
        return new CardDefinition(MODULE, metric, thresholdOf(threshold), cardTags);
    }

    public static ReviewCard complexityCardOf(OwnerId owner, String... tags) {
        return ReviewCard.create(CardId.generate(), owner, definitionOf(MetricCode.CYCLOMATIC_COMPLEXITY, "10", tags));
    }
}
