package fr.cleancode.backend.domain.metric;

import java.math.BigDecimal;

public final class MetricValues {

    private MetricValues() {
    }

    public static Measure measureOf(String value) {
        return new Measure(new BigDecimal(value));
    }

    public static Threshold thresholdOf(String value) {
        return new Threshold(new BigDecimal(value));
    }
}
