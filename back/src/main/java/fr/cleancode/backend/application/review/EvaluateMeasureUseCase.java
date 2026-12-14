package fr.cleancode.backend.application.review;

import fr.cleancode.backend.application.card.CardNotFoundException;
import fr.cleancode.backend.application.port.CurrentUserProvider;
import fr.cleancode.backend.domain.card.CardId;
import fr.cleancode.backend.domain.evaluation.Evaluation;
import fr.cleancode.backend.domain.metric.Measure;
import fr.cleancode.backend.domain.port.CardRepository;

import java.math.BigDecimal;

public class EvaluateMeasureUseCase {

    private final CardRepository cardRepository;
    private final CurrentUserProvider currentUserProvider;

    public EvaluateMeasureUseCase(CardRepository cardRepository, CurrentUserProvider currentUserProvider) {
        this.cardRepository = cardRepository;
        this.currentUserProvider = currentUserProvider;
    }

    public Evaluation evaluate(CardId cardId, BigDecimal measuredValue) {
        Measure measure = new Measure(measuredValue);
        return cardRepository.findByOwnerAndId(currentUserProvider.currentUser(), cardId)
                .map(card -> card.evaluate(measure))
                .orElseThrow(() -> new CardNotFoundException(cardId));
    }
}
