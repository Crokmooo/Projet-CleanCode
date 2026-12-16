package fr.cleancode.backend.infrastructure.rest.card;

import fr.cleancode.backend.application.card.CreateCardCommand;
import fr.cleancode.backend.domain.metric.MetricCode;

import java.math.BigDecimal;
import java.util.List;

public record CreateCardRequest(String module, MetricCode metric, BigDecimal threshold, List<String> tags) {

    CreateCardCommand toCommand() {
        return new CreateCardCommand(module, metric, threshold, tags);
    }
}
