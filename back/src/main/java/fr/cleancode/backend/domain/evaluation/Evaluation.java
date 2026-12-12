package fr.cleancode.backend.domain.evaluation;

import fr.cleancode.backend.domain.metric.Comparison;
import fr.cleancode.backend.domain.metric.Measure;
import fr.cleancode.backend.domain.metric.Threshold;

import java.math.BigDecimal;

public record Evaluation(
        Measure measure,
        Threshold threshold,
        Comparison comparison,
        Deviation deviation,
        Conformity conformity
) {

    public static Evaluation of(Measure measure, Threshold threshold, Comparison comparison) {
        if (comparison.isRespectedBy(measure, threshold)) {
            return new Evaluation(measure, threshold, comparison, Deviation.none(threshold), Conformity.CONFORM);
        }
        Deviation deviation = Deviation.between(measure, threshold);
        return new Evaluation(measure, threshold, comparison, deviation, severityOf(deviation));
    }

    public BigDecimal deviationRate() {
        return deviation.rate();
    }

    private static Conformity severityOf(Deviation deviation) {
        return deviation.isMinor() ? Conformity.MINOR_DEVIATION : Conformity.MAJOR_DEVIATION;
    }
}
