package fr.cleancode.backend.infrastructure.rest.review;

import fr.cleancode.backend.domain.evaluation.Conformity;
import fr.cleancode.backend.domain.evaluation.Evaluation;
import fr.cleancode.backend.domain.metric.Comparison;

import java.math.BigDecimal;

public record EvaluationResponse(
        BigDecimal measuredValue,
        BigDecimal threshold,
        Comparison comparison,
        BigDecimal deviationRate,
        Conformity conformity) {

    static EvaluationResponse from(Evaluation evaluation) {
        return new EvaluationResponse(
                evaluation.measure().value(),
                evaluation.threshold().value(),
                evaluation.comparison(),
                evaluation.deviationRate(),
                evaluation.conformity());
    }
}
