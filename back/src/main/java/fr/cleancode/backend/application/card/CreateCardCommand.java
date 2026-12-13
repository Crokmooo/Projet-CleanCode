package fr.cleancode.backend.application.card;

import fr.cleancode.backend.domain.metric.MetricCode;

import java.math.BigDecimal;
import java.util.List;

public record CreateCardCommand(String module, MetricCode metric, BigDecimal threshold, List<String> tags) {
}
