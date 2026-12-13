package fr.cleancode.backend.infrastructure.persistence;

import fr.cleancode.backend.domain.card.CardDefinition;
import fr.cleancode.backend.domain.card.CardId;
import fr.cleancode.backend.domain.card.ModulePath;
import fr.cleancode.backend.domain.card.ReviewCard;
import fr.cleancode.backend.domain.metric.MetricCode;
import fr.cleancode.backend.domain.user.OwnerId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static fr.cleancode.backend.domain.metric.MetricValues.thresholdOf;
import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Repository des fiches en mémoire")
class InMemoryCardRepositoryTest {

    private static final OwnerId ALICE = new OwnerId("alice");
    private static final OwnerId BOB = new OwnerId("bob");

    private final InMemoryCardRepository repository = new InMemoryCardRepository();

    @Test
    @DisplayName("retrouve une fiche enregistrée de son propriétaire")
    void findsSavedCardOfOwner() {
        ReviewCard card = cardOf(ALICE);

        repository.save(card);

        assertThat(repository.findByOwnerAndId(ALICE, card.id())).contains(card);
    }

    @Test
    @DisplayName("ne donne pas la fiche d'un autre utilisateur")
    void hidesCardOfOtherOwner() {
        ReviewCard card = cardOf(BOB);
        repository.save(card);

        assertThat(repository.findByOwnerAndId(ALICE, card.id())).isEmpty();
    }

    @Test
    @DisplayName("liste les fiches du propriétaire dans l'ordre de création")
    void listsOwnerCardsInCreationOrder() {
        ReviewCard first = cardOf(ALICE);
        ReviewCard bobCard = cardOf(BOB);
        ReviewCard second = cardOf(ALICE);
        repository.save(first);
        repository.save(bobCard);
        repository.save(second);

        assertThat(repository.findAllByOwner(ALICE)).containsExactly(first, second);
    }

    @Test
    @DisplayName("remplace une fiche enregistrée à nouveau")
    void replacesCardSavedAgain() {
        ReviewCard card = cardOf(ALICE);
        repository.save(card);

        repository.save(card);

        assertThat(repository.findAllByOwner(ALICE)).containsExactly(card);
    }

    private static ReviewCard cardOf(OwnerId owner) {
        CardDefinition definition = new CardDefinition(
                new ModulePath("src/order/OrderService.ts"), MetricCode.TEST_COVERAGE, thresholdOf("80"), Set.of());
        return ReviewCard.create(CardId.generate(), owner, definition);
    }
}
