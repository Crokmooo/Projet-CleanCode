package fr.cleancode.backend.domain.session;

import fr.cleancode.backend.domain.card.CardId;
import fr.cleancode.backend.domain.card.ReviewCard;
import fr.cleancode.backend.domain.user.OwnerId;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public class ReviewSession {

    private final OwnerId owner;
    private final LocalDate date;
    private final Set<CardId> proposedCards;
    private final Set<CardId> reviewedCards = new HashSet<>();

    private ReviewSession(OwnerId owner, LocalDate date, Set<CardId> proposedCards) {
        this.owner = owner;
        this.date = date;
        this.proposedCards = proposedCards;
    }

    public static ReviewSession start(OwnerId owner, LocalDate date, Collection<ReviewCard> candidateCards) {
        Set<CardId> dueCards = candidateCards.stream()
                .filter(card -> card.owner().equals(owner))
                .filter(card -> card.isDueOn(date))
                .map(ReviewCard::id)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        return new ReviewSession(owner, date, dueCards);
    }

    public boolean proposes(CardId cardId) {
        return proposedCards.contains(cardId);
    }

    public void registerReviewOf(CardId cardId) {
        if (!proposes(cardId)) {
            throw new CardNotProposedException(cardId, date);
        }
        if (!reviewedCards.add(cardId)) {
            throw new CardAlreadyReviewedException(cardId);
        }
    }

    public OwnerId owner() {
        return owner;
    }

    public LocalDate date() {
        return date;
    }

    public Set<CardId> proposedCards() {
        return Collections.unmodifiableSet(proposedCards);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof ReviewSession session && owner.equals(session.owner) && date.equals(session.date);
    }

    @Override
    public int hashCode() {
        return Objects.hash(owner, date);
    }
}
