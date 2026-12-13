package fr.cleancode.backend.domain.card;

import fr.cleancode.backend.domain.evaluation.Evaluation;
import fr.cleancode.backend.domain.level.Level;

public record ReviewOutcome(Evaluation evaluation, Level previousLevel, boolean waived) {

    static ReviewOutcome measured(Evaluation evaluation, Level previousLevel) {
        return new ReviewOutcome(evaluation, previousLevel, false);
    }

    static ReviewOutcome waived(Evaluation evaluation, Level previousLevel) {
        return new ReviewOutcome(evaluation, previousLevel, true);
    }
}
