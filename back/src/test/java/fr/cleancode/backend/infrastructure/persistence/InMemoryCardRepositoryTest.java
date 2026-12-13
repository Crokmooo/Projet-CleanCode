package fr.cleancode.backend.infrastructure.persistence;

import fr.cleancode.backend.domain.card.ReviewCard;
import fr.cleancode.backend.domain.user.OwnerId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static fr.cleancode.backend.domain.card.CardFixtures.complexityCardOf;
import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Repository des fiches en mémoire")
class InMemoryCardRepositoryTest {

    private static final OwnerId ALICE = new OwnerId("alice");
    private static final OwnerId BOB = new OwnerId("bob");

    private final InMemoryCardRepository repository = new InMemoryCardRepository();

    @Test
    @DisplayName("retrouve une fiche enregistrée de son propriétaire")
    void findsSavedCardOfOwner() {
        ReviewCard card = complexityCardOf(ALICE);

        repository.save(card);

        assertThat(repository.findByOwnerAndId(ALICE, card.id())).contains(card);
    }

    @Test
    @DisplayName("ne donne pas la fiche d'un autre utilisateur")
    void hidesCardOfOtherOwner() {
        ReviewCard card = complexityCardOf(BOB);
        repository.save(card);

        assertThat(repository.findByOwnerAndId(ALICE, card.id())).isEmpty();
    }

    @Test
    @DisplayName("liste les fiches du propriétaire dans l'ordre de création")
    void listsOwnerCardsInCreationOrder() {
        ReviewCard first = complexityCardOf(ALICE);
        ReviewCard bobCard = complexityCardOf(BOB);
        ReviewCard second = complexityCardOf(ALICE);
        repository.save(first);
        repository.save(bobCard);
        repository.save(second);

        assertThat(repository.findAllByOwner(ALICE)).containsExactly(first, second);
    }

    @Test
    @DisplayName("remplace une fiche enregistrée à nouveau")
    void replacesCardSavedAgain() {
        ReviewCard card = complexityCardOf(ALICE);
        repository.save(card);

        repository.save(card);

        assertThat(repository.findAllByOwner(ALICE)).containsExactly(card);
    }
}
