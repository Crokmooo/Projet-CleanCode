package fr.cleancode.backend.application.card;

import fr.cleancode.backend.application.port.CurrentUserProvider;
import fr.cleancode.backend.domain.card.CardDefinition;
import fr.cleancode.backend.domain.card.CardId;
import fr.cleancode.backend.domain.card.ModulePath;
import fr.cleancode.backend.domain.card.ReviewCard;
import fr.cleancode.backend.domain.metric.Threshold;
import fr.cleancode.backend.domain.port.CardRepository;

public class CreateCardUseCase {

    private final CardRepository cardRepository;
    private final CurrentUserProvider currentUserProvider;

    public CreateCardUseCase(CardRepository cardRepository, CurrentUserProvider currentUserProvider) {
        this.cardRepository = cardRepository;
        this.currentUserProvider = currentUserProvider;
    }

    public ReviewCard create(CreateCardCommand command) {
        ReviewCard card = ReviewCard.create(CardId.generate(), currentUserProvider.currentUser(), definitionFrom(command));
        cardRepository.save(card);
        return card;
    }

    private static CardDefinition definitionFrom(CreateCardCommand command) {
        return new CardDefinition(
                new ModulePath(command.module()),
                command.metric(),
                new Threshold(command.threshold()),
                TagNames.toTags(command.tags()));
    }
}
