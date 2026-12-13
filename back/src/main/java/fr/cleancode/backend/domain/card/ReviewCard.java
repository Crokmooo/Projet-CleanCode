package fr.cleancode.backend.domain.card;

import fr.cleancode.backend.domain.evaluation.Conformity;
import fr.cleancode.backend.domain.evaluation.Evaluation;
import fr.cleancode.backend.domain.level.Level;
import fr.cleancode.backend.domain.metric.Measure;
import fr.cleancode.backend.domain.metric.MetricCode;
import fr.cleancode.backend.domain.metric.Threshold;
import fr.cleancode.backend.domain.user.OwnerId;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public class ReviewCard {

    private final CardId id;
    private final OwnerId owner;
    private final CardDefinition definition;
    private Level level;
    private LocalDate lastReviewDate;

    private ReviewCard(CardId id, OwnerId owner, CardDefinition definition) {
        this.id = id;
        this.owner = owner;
        this.definition = definition;
        this.level = Level.LEVEL_1;
    }

    public static ReviewCard create(CardId id, OwnerId owner, CardDefinition definition) {
        return new ReviewCard(id, owner, definition);
    }

    public Evaluation evaluate(Measure measure) {
        return Evaluation.of(measure, threshold(), metric().comparison());
    }

    public ReviewOutcome review(Measure measure, LocalDate reviewDate) {
        Evaluation evaluation = evaluate(measure);
        Level previousLevel = moveAccordingTo(evaluation.conformity(), reviewDate);
        return ReviewOutcome.measured(evaluation, previousLevel);
    }

    public ReviewOutcome reviewWithWaiver(Measure measure, LocalDate reviewDate) {
        Evaluation evaluation = evaluate(measure);
        Level previousLevel = moveAccordingTo(Conformity.CONFORM, reviewDate);
        return ReviewOutcome.waived(evaluation, previousLevel);
    }

    public boolean isDueOn(LocalDate date) {
        return lastReviewDate == null || level.isDueOn(date, lastReviewDate);
    }

    public boolean hasAnyTagAmong(Collection<Tag> wantedTags) {
        return tags().stream().anyMatch(wantedTags::contains);
    }

    private Level moveAccordingTo(Conformity conformity, LocalDate reviewDate) {
        if (level.isStabilized()) {
            throw new CardStabilizedException(id);
        }
        Level previousLevel = level;
        level = conformity.applyTo(level);
        lastReviewDate = reviewDate;
        return previousLevel;
    }

    public CardId id() {
        return id;
    }

    public OwnerId owner() {
        return owner;
    }

    public ModulePath module() {
        return definition.module();
    }

    public MetricCode metric() {
        return definition.metric();
    }

    public Threshold threshold() {
        return definition.threshold();
    }

    public Set<Tag> tags() {
        return definition.tags();
    }

    public Level level() {
        return level;
    }

    public Optional<LocalDate> lastReviewDate() {
        return Optional.ofNullable(lastReviewDate);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof ReviewCard card && id.equals(card.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
