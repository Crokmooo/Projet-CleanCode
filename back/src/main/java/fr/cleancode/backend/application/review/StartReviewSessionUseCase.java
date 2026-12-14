package fr.cleancode.backend.application.review;

import fr.cleancode.backend.application.port.CurrentUserProvider;
import fr.cleancode.backend.application.port.TodayProvider;
import fr.cleancode.backend.domain.card.ReviewCard;
import fr.cleancode.backend.domain.port.CardRepository;
import fr.cleancode.backend.domain.port.ReviewSessionRepository;
import fr.cleancode.backend.domain.session.ReviewSession;
import fr.cleancode.backend.domain.user.OwnerId;

import java.time.LocalDate;
import java.util.List;

public class StartReviewSessionUseCase {

    private final CardRepository cardRepository;
    private final ReviewSessionRepository sessionRepository;
    private final CurrentUserProvider currentUserProvider;
    private final TodayProvider todayProvider;

    public StartReviewSessionUseCase(CardRepository cardRepository, ReviewSessionRepository sessionRepository,
                                     CurrentUserProvider currentUserProvider, TodayProvider todayProvider) {
        this.cardRepository = cardRepository;
        this.sessionRepository = sessionRepository;
        this.currentUserProvider = currentUserProvider;
        this.todayProvider = todayProvider;
    }

    public StartedReviewSession startToday() {
        return startOn(todayProvider.today());
    }

    public StartedReviewSession startOn(LocalDate date) {
        OwnerId owner = currentUserProvider.currentUser();
        if (sessionRepository.findByOwnerAndDate(owner, date).isPresent()) {
            throw new ReviewSessionAlreadyStartedException(date);
        }
        List<ReviewCard> ownerCards = cardRepository.findAllByOwner(owner);
        ReviewSession session = ReviewSession.start(owner, date, ownerCards);
        sessionRepository.save(session);
        return new StartedReviewSession(date, proposedAmong(ownerCards, session));
    }

    private static List<ReviewCard> proposedAmong(List<ReviewCard> cards, ReviewSession session) {
        return cards.stream().filter(card -> session.proposes(card.id())).toList();
    }
}
