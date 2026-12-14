package fr.cleancode.backend.application.metric;

import fr.cleancode.backend.domain.metric.MetricCode;

import java.util.List;

public class ListMetricsUseCase {

    public List<MetricCode> listAll() {
        return List.of(MetricCode.values());
    }
}
