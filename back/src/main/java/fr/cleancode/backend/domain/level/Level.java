package fr.cleancode.backend.domain.level;

import java.time.LocalDate;
import java.time.Period;

public enum Level {
    LEVEL_1(1),
    LEVEL_2(2),
    LEVEL_3(3),
    LEVEL_4(5),
    LEVEL_5(8),
    LEVEL_6(13),
    STABILIZED;

    private final Period delay;

    Level(int delayInDays) {
        this.delay = Period.ofDays(delayInDays);
    }

    Level() {
        this.delay = null;
    }

    public boolean isStabilized() {
        return this == STABILIZED;
    }

    public boolean isDueOn(LocalDate date, LocalDate lastReviewDate) {
        return !isStabilized() && !date.isBefore(lastReviewDate.plus(delay));
    }

    public Level next() {
        ensureReviewable();
        return values()[ordinal() + 1];
    }

    public Level previous() {
        ensureReviewable();
        return this == LEVEL_1 ? LEVEL_1 : values()[ordinal() - 1];
    }

    public Level reset() {
        ensureReviewable();
        return LEVEL_1;
    }

    private void ensureReviewable() {
        if (isStabilized()) {
            throw new IllegalStateException("Une fiche stabilisée n'est plus revue");
        }
    }
}
