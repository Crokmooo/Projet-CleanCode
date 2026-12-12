package fr.cleancode.backend.domain.evaluation;

import fr.cleancode.backend.domain.metric.Measure;
import fr.cleancode.backend.domain.metric.Threshold;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record Deviation(BigDecimal absoluteGap, Threshold threshold) {

    private static final BigDecimal MINOR_TOLERANCE = new BigDecimal("0.20");
    private static final int RATE_SCALE = 4;

    public static Deviation between(Measure measure, Threshold threshold) {
        BigDecimal absoluteGap = measure.value().subtract(threshold.value()).abs();
        return new Deviation(absoluteGap, threshold);
    }

    public static Deviation none(Threshold threshold) {
        return new Deviation(BigDecimal.ZERO, threshold);
    }

    public boolean isMinor() {
        BigDecimal tolerance = threshold.value().multiply(MINOR_TOLERANCE);
        return absoluteGap.compareTo(tolerance) <= 0;
    }

    public BigDecimal rate() {
        return absoluteGap.divide(threshold.value(), RATE_SCALE, RoundingMode.HALF_UP);
    }
}
