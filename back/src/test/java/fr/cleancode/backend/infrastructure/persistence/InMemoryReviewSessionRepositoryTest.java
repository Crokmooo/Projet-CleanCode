package fr.cleancode.backend.infrastructure.persistence;

import fr.cleancode.backend.domain.session.ReviewSession;
import fr.cleancode.backend.domain.user.OwnerId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Repository des sessions en mémoire")
class InMemoryReviewSessionRepositoryTest {

    private static final OwnerId ALICE = new OwnerId("alice");
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 20);

    private final InMemoryReviewSessionRepository repository = new InMemoryReviewSessionRepository();

    @Test
    @DisplayName("retrouve la session d'un utilisateur à une date")
    void findsSessionByOwnerAndDate() {
        ReviewSession session = ReviewSession.start(ALICE, TODAY, List.of());

        repository.save(session);

        assertThat(repository.findByOwnerAndDate(ALICE, TODAY)).containsSame(session);
    }

    @Test
    @DisplayName("ne trouve rien à une autre date ou pour un autre utilisateur")
    void findsNothingForOtherDateOrOwner() {
        repository.save(ReviewSession.start(ALICE, TODAY, List.of()));

        assertThat(repository.findByOwnerAndDate(ALICE, TODAY.plusDays(1))).isEmpty();
        assertThat(repository.findByOwnerAndDate(new OwnerId("bob"), TODAY)).isEmpty();
    }
}
