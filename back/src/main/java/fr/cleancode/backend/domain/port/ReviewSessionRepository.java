package fr.cleancode.backend.domain.port;

import fr.cleancode.backend.domain.session.ReviewSession;
import fr.cleancode.backend.domain.user.OwnerId;

import java.time.LocalDate;
import java.util.Optional;

public interface ReviewSessionRepository {

    void save(ReviewSession session);

    Optional<ReviewSession> findByOwnerAndDate(OwnerId owner, LocalDate date);
}
