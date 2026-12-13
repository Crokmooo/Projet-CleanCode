package fr.cleancode.backend.infrastructure.persistence;

import fr.cleancode.backend.domain.card.CardId;
import fr.cleancode.backend.domain.card.ReviewCard;
import fr.cleancode.backend.domain.port.CardRepository;
import fr.cleancode.backend.domain.user.OwnerId;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryCardRepository implements CardRepository {

    private final Map<CardId, ReviewCard> cards = new LinkedHashMap<>();

    @Override
    public synchronized void save(ReviewCard card) {
        cards.put(card.id(), card);
    }

    @Override
    public synchronized Optional<ReviewCard> findByOwnerAndId(OwnerId owner, CardId id) {
        return Optional.ofNullable(cards.get(id)).filter(card -> card.owner().equals(owner));
    }

    @Override
    public synchronized List<ReviewCard> findAllByOwner(OwnerId owner) {
        return cards.values().stream()
                .filter(card -> card.owner().equals(owner))
                .toList();
    }
}
