package fr.cleancode.backend.infrastructure.rest.metric;

import fr.cleancode.backend.application.metric.ListMetricsUseCase;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/metrics")
public class MetricController {

    private final ListMetricsUseCase listMetrics;

    public MetricController(ListMetricsUseCase listMetrics) {
        this.listMetrics = listMetrics;
    }

    @GetMapping
    public List<MetricResponse> listMetrics() {
        return listMetrics.listAll().stream().map(MetricResponse::from).toList();
    }
}
