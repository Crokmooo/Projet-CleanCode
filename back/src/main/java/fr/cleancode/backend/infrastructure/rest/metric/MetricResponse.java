package fr.cleancode.backend.infrastructure.rest.metric;

import fr.cleancode.backend.domain.metric.Comparison;
import fr.cleancode.backend.domain.metric.MetricCode;

public record MetricResponse(MetricCode code, String label, String unit, Comparison comparison) {

    static MetricResponse from(MetricCode metric) {
        return new MetricResponse(metric, metric.label(), metric.unit(), metric.comparison());
    }
}
