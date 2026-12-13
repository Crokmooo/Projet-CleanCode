package fr.cleancode.backend.application.card;

import fr.cleancode.backend.application.port.CurrentUserProvider;
import fr.cleancode.backend.domain.card.ReviewCard;
import fr.cleancode.backend.domain.card.Tag;
import fr.cleancode.backend.domain.port.CardRepository;

import java.util.Collection;
import java.util.List;
import java.util.Set;

public class ListCardsUseCase {

    private final CardRepository cardRepository;
    private final CurrentUserProvider currentUserProvider;

    public ListCardsUseCase(CardRepository cardRepository, CurrentUserProvider currentUserProvider) {
        this.cardRepository = cardRepository;
        this.currentUserProvider = currentUserProvider;
    }

    public List<ReviewCard> listTaggedWithAnyOf(Collection<String> tagNames) {
        List<ReviewCard> cards = cardRepository.findAllByOwner(currentUserProvider.currentUser());
        Set<Tag> wantedTags = TagNames.toTags(tagNames);
        if (wantedTags.isEmpty()) {
            return cards;
        }
        return cards.stream().filter(card -> card.hasAnyTagAmong(wantedTags)).toList();
    }
}
