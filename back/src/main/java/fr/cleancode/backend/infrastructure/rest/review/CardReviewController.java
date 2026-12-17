package fr.cleancode.backend.infrastructure.rest.review;

import fr.cleancode.backend.application.review.EvaluateMeasureUseCase;
import fr.cleancode.backend.domain.card.CardId;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/cards/{cardId}")
public class CardReviewController {

    private final EvaluateMeasureUseCase evaluateMeasure;

    public CardReviewController(EvaluateMeasureUseCase evaluateMeasure) {
        this.evaluateMeasure = evaluateMeasure;
    }

    @PostMapping("/evaluation")
    public EvaluationResponse evaluateMeasure(@PathVariable UUID cardId, @RequestBody MeasureRequest request) {
        return EvaluationResponse.from(evaluateMeasure.evaluate(new CardId(cardId), request.measuredValue()));
    }
}
