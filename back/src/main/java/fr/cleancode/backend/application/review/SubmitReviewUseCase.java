package fr.cleancode.backend.application.review;

import fr.cleancode.backend.application.card.CardNotFoundException;
import fr.cleancode.backend.application.port.CurrentUserProvider;
import fr.cleancode.backend.application.port.TodayProvider;
import fr.cleancode.backend.domain.card.CardId;
import fr.cleancode.backend.domain.card.ReviewCard;
import fr.cleancode.backend.domain.card.ReviewOutcome;
import fr.cleancode.backend.domain.metric.Measure;
import fr.cleancode.backend.domain.port.CardRepository;
import fr.cleancode.backend.domain.port.ReviewSessionRepository;
import fr.cleancode.backend.domain.session.CardNotProposedException;
import fr.cleancode.backend.domain.session.ReviewSession;
import fr.cleancode.backend.domain.user.OwnerId;

import java.time.LocalDate;

public class SubmitReviewUseCase {

    private final CardRepository cardRepository;
    private final ReviewSessionRepository sessionRepository;
    private final CurrentUserProvider currentUserProvider;
    private final TodayProvider todayProvider;

    public SubmitReviewUseCase(CardRepository cardRepository, ReviewSessionRepository sessionRepository,
                               CurrentUserProvider currentUserProvider, TodayProvider todayProvider) {
        this.cardRepository = cardRepository;
        this.sessionRepository = sessionRepository;
        this.currentUserProvider = currentUserProvider;
        this.todayProvider = todayProvider;
    }

    public SubmittedReview submit(SubmitReviewCommand command) {
        Measure measure = new Measure(command.measuredValue());
        OwnerId owner = currentUserProvider.currentUser();
        LocalDate today = todayProvider.today();
        ReviewCard card = cardRepository.findByOwnerAndId(owner, command.cardId())
                .orElseThrow(() -> new CardNotFoundException(command.cardId()));

        ReviewSession todaySession = todaySessionFor(owner, today, card.id());
        todaySession.registerReviewOf(card.id());
        ReviewOutcome outcome = command.forceConformity()
                ? card.reviewWithWaiver(measure, today)
                : card.review(measure, today);

        cardRepository.save(card);
        sessionRepository.save(todaySession);
        return new SubmittedReview(card, outcome);
    }

    private ReviewSession todaySessionFor(OwnerId owner, LocalDate today, CardId cardId) {
        return sessionRepository.findByOwnerAndDate(owner, today)
                .orElseThrow(() -> new CardNotProposedException(cardId, today));
    }
}
