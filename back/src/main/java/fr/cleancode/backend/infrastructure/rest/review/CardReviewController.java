package fr.cleancode.backend.infrastructure.rest.review;

import fr.cleancode.backend.application.review.EvaluateMeasureUseCase;
import fr.cleancode.backend.application.review.SubmitReviewUseCase;
import fr.cleancode.backend.domain.card.CardId;
import org.springframework.web.bind.annotation.PatchMapping;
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
    private final SubmitReviewUseCase submitReview;

    public CardReviewController(EvaluateMeasureUseCase evaluateMeasure, SubmitReviewUseCase submitReview) {
        this.evaluateMeasure = evaluateMeasure;
        this.submitReview = submitReview;
    }

    @PostMapping("/evaluation")
    public EvaluationResponse evaluateMeasure(@PathVariable UUID cardId, @RequestBody MeasureRequest request) {
        return EvaluationResponse.from(evaluateMeasure.evaluate(new CardId(cardId), request.measuredValue()));
    }

    @PatchMapping("/review")
    public ReviewOutcomeResponse submitReview(@PathVariable UUID cardId, @RequestBody ReviewRequest request) {
        return ReviewOutcomeResponse.from(submitReview.submit(request.toCommand(new CardId(cardId))));
    }
}
